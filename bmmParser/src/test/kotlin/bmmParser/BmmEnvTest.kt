package bmmParser

import org.splashform.bmmCompiler.BmmEnv
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import java.nio.file.Files

/** The BMM repositories of the [BmmEnv], from a config file ([BmmEnv.readConfig]). */
class BmmEnvTest {

    private lateinit var directory: File

    private lateinit var openehr: File

    @BeforeEach
    fun createDirectory() {
        directory = Files.createTempDirectory("bmm-env").toFile()
        // a copy, so as not to be the repository at that location registered by other tests
        openehr = File(directory, "openEHR")
        File(this::class.java.classLoader.getResource("bmml/pass/openEHR")?.toURI() ?: error("Resource not found")).copyRecursively(openehr)
    }

    @AfterEach
    fun deleteDirectory() {
        directory.deleteRecursively()
        BmmEnv.bmmRepositories.remove("env-openehr")
        BmmEnv.bmmRepositories.remove("env-missing")
    }

    @Test
    fun theReferenceModelsOfTheConfigAreRegisteredNotCompiled() {
        val file = File(directory, "splash-wb.cfg.json")
        file.writeText(
            """
            {
              "reference_models": { "env-openehr": "${openehr.path}", "env-missing": "${File(directory, "none").path}" },
              "publishing_profiles": {}
            }
            """.trimIndent()
        )
        val error = assertNotNull(BmmEnv.readConfig(file))
        assertTrue(error.contains("env-missing"), error)
        assertNull(BmmEnv.bmmRepositories["env-missing"])

        val repository = assertNotNull(BmmEnv.bmmRepositories["env-openehr"])
        assertTrue(repository.items.isEmpty())
        assertSame(repository, BmmEnv.repositoryAt(openehr.path))
        // the same location is the same repository, whatever the key
        assertSame(repository, BmmEnv.registerRepository("other", openehr.path))

        repository.bmmCompiler.loadRepository()
        assertTrue(repository.bmmModels.isNotEmpty())
        assertTrue(BmmEnv.bmmModels.containsAll(repository.bmmModels.values))
    }

    @Test
    fun noConfigFileIsNoError() {
        assertNull(BmmEnv.readConfig(File(directory, "none.cfg.json")))
    }

    @Test
    fun aConfigFileNotReadIsAnError() {
        val file = File(directory, "splash-wb.cfg.json")
        file.writeText("{ \"reference_models\": ")
        assertNotNull(BmmEnv.readConfig(file))
    }

    @Test
    fun onlyTheRepositoriesCompiledHaveModels() {
        val count = BmmEnv.bmmModels.size
        assertNotNull(BmmEnv.registerRepository("env-openehr", openehr.path))
        assertEquals(count, BmmEnv.bmmModels.size)
    }
}
