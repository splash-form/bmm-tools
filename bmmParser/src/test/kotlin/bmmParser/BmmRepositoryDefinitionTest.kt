package bmmParser

import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.Logger
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The definition of a BMM repository, read from its `_repo.json`; if it has none, an error is
 * logged, and a default definition used.
 */
class BmmRepositoryDefinitionTest {

    // ---- Fixture ----

    private val fixture: File = File(javaClass.getResource("/bmml/pass/openEHR")!!.toURI())

    @Test
    fun theDefinitionIsReadFromTheRepoFile() {
        val repository = BmmRepository("openEHR", fixture.path)
        assertFalse(repository.isDefinitionMissing)
        assertEquals("openEHR", repository.definition.issuer)
        assertEquals("1.1.0", repository.definition.release)
        assertNull(repository.publishingProblem)
    }

    @Test
    fun aMissingRepoFileIsAnErrorAndDefaultsAreUsed() {
        val copy = Files.createTempDirectory("bmm-no-repo-file").toFile()
        try {
            File(fixture, "bmm").copyRecursively(File(copy, "bmm"))
            val errors = mutableListOf<String>()
            val repository = BmmRepository("copy", copy.path)
            repository.logger = Logger { level, message -> if (level == LogLevel.ERROR) errors += message() }

            assertTrue(repository.isDefinitionMissing)
            assertEquals(copy.name, repository.definition.name)
            assertEquals("", repository.definition.release)
            assertTrue(errors.any { it -> it.contains(BmmRepository.DEFINITION_FILE_NAME) }, errors.toString())

            // it cannot be published
            assertTrue(repository.publishingProblem.orEmpty().contains(BmmRepository.DEFINITION_FILE_NAME), repository.publishingProblem)

            // the repository still compiles
            repository.bmmCompiler.loadRepository()
            assertTrue(repository.bmmModels.isNotEmpty())
        } finally {
            copy.deleteRecursively()
        }
    }
}
