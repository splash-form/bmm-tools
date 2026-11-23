package bmmParser

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A source file with a syntax error (here before its class declaration is complete, as in a
 * function without its closing `;`): the repository still compiles, the file's class is in the
 * model as an empty stub, in its package, with the error, and references to it resolve.
 */
class BmmSyntaxErrorStubTest {

    @Test
    fun fileWithASyntaxErrorIsAStubClass(@TempDir dir: File) {
        val source = File(BmmSyntaxErrorStubTest::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI())
        source.copyRecursively(dir)
        val any = File(dir, "bmm/representation/org.openehr/builtin_types/Any.bmml")
        any.writeText(any.readText().replace("abstract class Any\n", "abstract class Any\n\nfeature_group (\"builtin\")\n\n    func generating_type: String\n"))

        val repository = BmmRepository("syntaxError", dir.absolutePath)
        repository.bmmCompiler.loadRepository()

        val models = repository.bmmModels.values
        assertTrue(models.isNotEmpty())
        models.forEach { model ->
            val stub = assertNotNull(model.classDefinitions["Any"], model.name)
            assertTrue(stub.features.isEmpty())
            assertEquals(any.canonicalPath, stub.sourceDescriptor.filePath)
            assertEquals("builtin_types", stub.bmmPackage.name)
        }

        val errors = repository.items.values.flatMap { it -> it.errorReporter.statuses.values.flatten() }.filter { it -> it.level == LogLevel.ERROR }
        assertTrue(errors.any { it -> it.sourceArtefactPath == "Any" && "syntax error" in it.message })
        assertTrue(errors.none { it -> "no class found for type Any" in it.message })
    }
}
