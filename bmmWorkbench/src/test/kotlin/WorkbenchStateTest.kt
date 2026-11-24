import org.splashform.bmmCompiler.BmmEnv
import org.splashform.bmmRepository.BmmRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.splashform.bmmWorkbench.WorkbenchApp
import org.splashform.bmmWorkbench.WorkbenchConfig
import org.splashform.bmmWorkbench.WorkbenchState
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
 * The repositories of the workbench ([WorkbenchApp], and the [WorkbenchState] of its windows):
 * one per reference model of the config, compiled only once shown, and shown again as left when
 * chosen again; each shown by one window at most.
 */
class WorkbenchStateTest {

    private lateinit var directory: File

    private lateinit var openehr: File

    private lateinit var copy: File

    private lateinit var config: WorkbenchConfig

    private lateinit var app: WorkbenchApp

    private lateinit var state: WorkbenchState

    @BeforeTest
    fun createState() {
        directory = Files.createTempDirectory("bmmwb-state").toFile()
        openehr = File(System.getProperty("user.home"), "openEHR/openehr-bmm").absoluteFile
        copy = File(directory, "openehr-copy")
        File(openehr, "bmm").copyRecursively(File(copy, "bmm"))
        File(openehr, "_repo.json").copyTo(File(copy, "_repo.json"))
        config = WorkbenchConfig(File(directory, "bmmwb.cfg.json"))
        config.useReferenceModel(copy.path)
        config.useReferenceModel(openehr.path)
        assertTrue(config.save() == null)
        app = WorkbenchApp(config, CoroutineScope(Dispatchers.Default), onExit = {})
        state = app.openWindow(null).state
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

    @Test
    fun aRepositoryShownInAnotherWindowIsBroughtToTheFrontNotLoaded() = runBlocking {
        state.loadRepository(openehr.path)
        val other = app.openWindow(null)
        other.state.loadRepository(openehr.path)
        assertEquals(null, other.state.repository)
        assertEquals(1, app.windows.first().frontRequests)

        // another repository can be shown in it
        other.state.loadRepository(copy.path)
        assertSame(registered(copy), other.state.repository)
        assertSame(registered(openehr), state.repository)
    }

    @Test
    fun windowsLoadingAtOnceTakeTurnsWithTheCompiler() = runBlocking {
        val other = app.openWindow(null)
        listOf(async { state.loadRepository(openehr.path) }, async { other.state.loadRepository(copy.path) }).awaitAll()
        assertTrue(registered(openehr).items.isNotEmpty())
        assertTrue(registered(copy).items.isNotEmpty())
        assertTrue(!app.isBusy)
    }

    @Test
    fun classesAndPackagesOfTheTreeCanBeOpenedInTheFileSystem() = runBlocking {
        state.loadRepository(copy.path)
        val model = state.repository!!.bmmModels.values.first { it -> it.classDefinitions.containsKey("DV_TEXT") }
        val dvText = model.classDefinitions["DV_TEXT"]!!
        assertEquals(listOf("Select", "Retarget", "Open in file system"), state.treeContextMenu(dvText).map { it -> it.label })
        val text = dvText.bmmPackage
        assertEquals(File(copy, "bmm/representation/org.openehr/data_types/text"), File(text.sourceDescriptor.filePath).canonicalFile)
        assertEquals(listOf("Open in file system"), state.treeContextMenu(text).map { it -> it.label })
        assertTrue(state.treeContextMenu(model).isEmpty())
    }

    @Test
    fun theWindowsOpenAreOpenedAgainNextTime() = runBlocking {
        state.loadRepository(openehr.path)
        app.openWindow(null).state.loadRepository(copy.path)
        // a window showing nothing is not kept
        app.openWindow(null)
        app.saveWindows()

        val again = WorkbenchApp(WorkbenchConfig(config.file), CoroutineScope(Dispatchers.Default), onExit = {})
        again.openInitialWindows(null)
        assertEquals(listOf(openehr.path, copy.path), again.windows.map { it -> it.initialPath })

        // a repository given (e.g. on the command line) is not shown if windows are opened again
        File(directory, "other").let { it -> File(copy, "bmm").copyRecursively(File(it, "bmm")); File(copy, "_repo.json").copyTo(File(it, "_repo.json")) }
        val given = WorkbenchApp(WorkbenchConfig(config.file), CoroutineScope(Dispatchers.Default), onExit = {})
        given.openInitialWindows(File(directory, "other").path)
        assertEquals(listOf(openehr.path, copy.path), given.windows.map { it -> it.initialPath })

        // only if there are none
        config.windows = emptyList()
        config.save()
        val none = WorkbenchApp(WorkbenchConfig(config.file), CoroutineScope(Dispatchers.Default), onExit = {})
        none.openInitialWindows(File(directory, "x/../other").path)
        assertEquals(listOf(File(directory, "other").canonicalPath), none.windows.map { it -> it.initialPath })
    }
}
