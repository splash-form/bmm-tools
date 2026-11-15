import bmmCompiler.BmmEnv
import bmmCompiler.BmmRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.splashform.bmmWorkbench.WorkbenchConfig
import org.splashform.bmmWorkbench.WorkbenchState
import org.splashform.workbenchUi.ConsoleLog
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The repositories of the workbench ([WorkbenchState]): one per reference model of the config,
 * compiled only once shown, and shown again as left when chosen again.
 */
class WorkbenchStateTest {

    private lateinit var directory: File

    private lateinit var openehr: File

    private lateinit var copy: File

    private lateinit var state: WorkbenchState

    @BeforeTest
    fun createState() {
        directory = Files.createTempDirectory("bmmwb-state").toFile()
        openehr = File(System.getProperty("user.home"), "openEHR/openehr-bmm").absoluteFile
        copy = File(directory, "openehr-copy")
        File(openehr, "bmm").copyRecursively(File(copy, "bmm"))
        val config = WorkbenchConfig(File(directory, "bmmwb.cfg.json"))
        config.useReferenceModel(copy.path)
        config.useReferenceModel(openehr.path)
        assertTrue(config.save() == null)
        state = WorkbenchState(ConsoleLog(), CoroutineScope(Dispatchers.Default), config)
    }

    @AfterTest
    fun deleteDirectory() {
        directory.deleteRecursively()
    }

    private fun registered(directory: File): BmmRepository =
        assertNotNull(BmmEnv.bmmRepositories.values.firstOrNull { it -> it.absSrcRepoDir.absoluteFile == directory }, "no repository for $directory")

    @Test
    fun eachRepositoryIsRegisteredAtStartButNotCompiled() {
        assertTrue(registered(copy).items.isEmpty())
        assertTrue(File(registered(openehr).absSrcRepoDir.path) == openehr)
    }

    @Test
    fun aRepositoryChosenAgainIsNotCompiledAgain() = runBlocking {
        state.loadRepository(openehr.path)
        val openehrRepository = registered(openehr)
        assertSame(openehrRepository, state.repository)
        assertTrue(openehrRepository.items.isNotEmpty())
        assertTrue(registered(copy).items.isEmpty(), "the other repository was compiled too")

        val composition = state.classes.first { it -> it.name == "COMPOSITION" }
        state.open(composition)
        val models = openehrRepository.items.values.map { it -> it.model }

        state.loadRepository(copy.path)
        assertSame(registered(copy), state.repository)
        assertTrue(registered(copy).items.isNotEmpty())
        assertTrue(state.tabs.tabs.isEmpty())
        assertEquals(copy.path, state.config.currentReferenceModelPath)

        state.loadRepository(openehr.path)
        assertSame(openehrRepository, state.repository)
        // the same models: not compiled again
        assertEquals(models.size, openehrRepository.items.size)
        openehrRepository.items.values.map { it -> it.model }.zip(models).forEach { (now, before) -> assertSame(before, now) }
        assertSame(composition, state.classes.first { it -> it.name == "COMPOSITION" })
        // the tab left open is open again
        assertEquals(listOf(composition.classPath), state.tabs.tabs.map { it -> it.id })
    }

    @Test
    fun reloadingCompilesTheRepositoryShownAgain() = runBlocking {
        state.loadRepository(openehr.path)
        val before = state.classes.first { it -> it.name == "COMPOSITION" }
        state.reloadRepository()
        val after = state.classes.first { it -> it.name == "COMPOSITION" }
        assertTrue(before !== after, "not compiled again")
        assertEquals(before.classPath, after.classPath)
    }
}
