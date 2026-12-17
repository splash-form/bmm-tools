import java.io.File
import java.nio.file.Files
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.LoggerConfig
import org.splashform.publisher.plantuml.UmlDiagPackageWriter
import org.splashform.publisher.uml.UmlImageFormat
import org.splashform.publisher.uml.UmlRenderResult
import org.splashform.publisher.uml.UmlRenderer
import org.splashform.publisher.uml.UmlRepositoryUpdater
import org.splashform.publisher.writer.BmmPublisherSettings

/**
 * The UML diagrams of an Antora site ([UmlDiagPackageWriter]), from a copy of the openEHR BMML
 * test library whose `uml` directory is up to date: its images copied with the site's links;
 * those not up to date rendered for the site (the repository unchanged); with no renderer,
 * `[plantuml]` blocks; a diagram taken over by hand published as it is.
 */
class UmlDiagPackageWriterTest {

    /** A renderer counting its renders. */
    private class FakeRenderer : UmlRenderer {
        var count = 0
        override val description: String = "fake"
        override fun render(text: String, format: UmlImageFormat): UmlRenderResult {
            count++
            return UmlRenderResult.Rendered("<svg><a href=\"bmm:infostructure.versioning/VERSION\" title=\"bmm:infostructure.versioning/VERSION\"/>rendered</svg>".toByteArray(), format)
        }
    }

    private val directory: File = Files.createTempDirectory("uml-site").toFile()
    private lateinit var repository: BmmRepository
    private lateinit var updater: UmlRepositoryUpdater
    private val genDir = File(directory, "site/modules/ROOT/examples/bmm")
    private val imagesDir = File(directory, "site/modules/ROOT/images/bmm")

    @BeforeEach
    fun setup() {
        LoggerConfig.autoDetect(LogLevel.WARN)
        val source = File(checkNotNull(UmlDiagPackageWriterTest::class.java.classLoader.getResource("openEHR")).toURI())
        val copy = File(directory, "openEHR")
        source.copyRecursively(copy)
        repository = BmmRepository(copy.name, copy.absolutePath)
        repository.bmmCompiler.loadRepository()
        updater = UmlRepositoryUpdater(File(copy, UmlRepositoryUpdater.UML_DIR_NAME), repository.absBmmSrcDir, FakeRenderer())
        updater.update(updater.diagrams(repository.bmmModels.values))
        BmmPublisherSettings.relDocRoot = "/site"
    }

    @AfterEach
    fun cleanUp() {
        directory.deleteRecursively()
    }

    private fun publish(renderer: UmlRenderer?): UmlDiagPackageWriter =
        UmlDiagPackageWriter(repository, renderer).also { it -> it.publishDiagrams(repository.bmmModels.values, genDir.path, imagesDir.path, "adoc") }

    private val versioningAdoc get() = File(genDir, "infostructure/versioning/versioning-package-uml.adoc")
    private val versioningSvg get() = File(imagesDir, "infostructure/versioning/versioning-package-uml.svg")
    private val versioningPuml get() = File(repository.absSrcRepoDir, "uml/infostructure/org.openehr/versioning/versioning.class.puml")

    @Test
    fun theRepositorysImagesArePublishedWithTheSitesLinks() {
        val renderer = FakeRenderer()
        val writer = publish(renderer)
        val diagrams = updater.diagrams(repository.bmmModels.values).size
        assertEquals(diagrams, writer.images)
        assertEquals(0, writer.blocks)
        assertEquals(0, renderer.count)
        assertEquals(".versioning Package\nimage::ROOT:bmm/infostructure/versioning/versioning-package-uml.svg[versioning Package,opts=interactive]", versioningAdoc.readText().trim())
        val svg = versioningSvg.readText()
        assertEquals("<svg><a href=\"/site/latest/infostructure/versioning.html#_class_version\" title=\"VERSION\"/>rendered</svg>", svg.substringAfter("-->"))
        assertEquals(versioningPuml.readText(), File(imagesDir, "infostructure/versioning/versioning-package-uml.puml").readText())
        // the dependency diagrams too
        assertTrue(genDir.walkTopDown().any { it -> it.name.endsWith("-package-deps-uml.adoc") })
    }

    @Test
    fun imagesNotUpToDateAreRenderedForTheSiteOnly() {
        val image = UmlRepositoryUpdater.imageOf(versioningPuml)
        image.writeText(image.readText().replace("puml-sha256: ", "puml-sha256: 0"))
        val before = image.readText()
        val renderer = FakeRenderer()
        val writer = publish(renderer)
        assertEquals(1, renderer.count)
        assertEquals(1, writer.rendered)
        assertEquals(before, image.readText())
        assertFalse("puml-sha256" in versioningSvg.readText())
    }

    @Test
    fun withNoRendererTheyArePlantUmlBlocks() {
        UmlRepositoryUpdater.imageOf(versioningPuml).delete()
        val writer = publish(null)
        assertEquals(1, writer.blocks)
        val adoc = versioningAdoc.readText()
        assertTrue(adoc.contains("[plantuml,opts=interactive,link=self]"), adoc)
        assertTrue(adoc.contains("[[/site/latest/infostructure/versioning.html#_class_version]]"), adoc)
        assertFalse(adoc.contains("@startuml") || adoc.contains(UmlRepositoryUpdater.MARKER) || adoc.contains("bmm:"), adoc)
    }

    @Test
    fun aDiagramTakenOverByHandIsPublishedAsItIs() {
        val mine = "@startuml\nclass MINE\n@enduml\n"
        versioningPuml.writeText(mine)
        updater.update(updater.diagrams(repository.bmmModels.values))
        val renderer = FakeRenderer()
        publish(renderer)
        assertEquals(0, renderer.count)
        assertEquals(mine, File(imagesDir, "infostructure/versioning/versioning-package-uml.puml").readText())
    }
}
