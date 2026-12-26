package bmmParser

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.model.BmmPackage
import org.splashform.bmmModel.metaModel.model.BmmPackageContainer
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import java.io.File
import java.nio.file.Files
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * The `package.json` files of the packages: only the order of their sub-packages, never a reason not
 * to load a model (`BmmModelBuilder.packageMetadata`, `BmmPackage.finalise`).
 */
class BmmPackageMetadataTest {

    private val directory: File = Files.createTempDirectory("bmm-package-json").toFile()

    @AfterEach
    fun deleteDirectory() {
        directory.deleteRecursively()
    }

    @Test
    fun aPackageJsonNotMatchingItsDirectoryIsWarnedOfAndTheModelLoaded() {
        val root = File(directory, "openEHR")
        File(this::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI()).copyRecursively(root)
        val dataTypes = File(root, "bmm/representation/org.openehr/data_types")
        // a hidden directory (e.g. of a package that is a git repository) is no package
        File(dataTypes, ".git").mkdirs()
        // some packages only, and one that is not there
        File(dataTypes, "package.json").writeText("""{ "packages": ["uri", "Quantity", "none_such"] }""")
        // not JSON
        File(root, "bmm/representation/org.openehr/builtin_types/package.json").writeText("""{ "packages": [ """)

        val repository = BmmRepository("packageJson", root.absolutePath).also { it -> it.bmmCompiler.loadRepository() }
        assertTrue(repository.bmmModels.values.any { it -> it.hasClassDefinition("DV_QUANTITY") })

        // those listed first, in its order, then the others
        val packages = repository.bmmModels.values.firstNotNullOf { it -> find(it, "data_types") }.packages.keys.toList()
        assertEquals(listOf("uri", "quantity"), packages.take(2))
        assertEquals(setOf("text", "encapsulated", "time_specification"), packages.drop(2).toSet())

        val warnings = repository.items.values.flatMap { it -> it.errorReporter.statuses.values.flatten() }
            .filter { it -> it.level == LogLevel.WARN }.map { it -> it.message }.distinct()
        assertNotNull(warnings.singleOrNull { it -> "none_such" in it && "Quantity" !in it }, warnings.joinToString("\n"))
        assertNotNull(warnings.singleOrNull { it -> "builtin_types" in it && "cannot read" in it }, warnings.joinToString("\n"))
    }

    private fun find(container: BmmPackageContainer, name: String): BmmPackage? =
        container.packages[name] ?: container.packages.values.firstNotNullOfOrNull { it -> find(it, name) }
}
