package org.splashform.bmmWorkbench

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import java.awt.Window
import java.io.File
import java.util.prefs.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import bmmCompiler.BmmEnv
import bmmCompiler.BmmRepository
import org.splashform.grammarUtils.Logger

/**
 * The BMM workbench application: its [config], its [windows], each showing a BMM repository
 * (not the same one as another window), and the [publishState] of the window of the publishing
 * jobs. Each reference model of the [config] has a [BmmRepository] in the [BmmEnv] from the
 * start, compiled only once shown. The BMM compiler is used by one window or publishing job at a
 * time (see [useCompiler]). Work that outlives the windows starting it is done in [scope]; the
 * application ends by [onExit].
 */
class WorkbenchApp(config: WorkbenchConfig, scope: CoroutineScope, onExit: () -> Unit) {

    val config: WorkbenchConfig = config

    val scope: CoroutineScope = scope

    private val onExit: () -> Unit = onExit

    /** The windows open, in the order opened. */
    val windows: MutableList<WorkbenchWindow> = mutableStateListOf()

    /** The window focused last, if any. */
    var focusedWindow: WorkbenchWindow? = null

    /** True while the BMM compiler is in use, by a window or a publishing job. */
    var isBusy: Boolean by mutableStateOf(false)
        private set

    /** True while a publishing job runs (see [publish]). */
    var isPublishing: Boolean by mutableStateOf(false)
        private set

    val publishState: PublishState = PublishState(this, scope)

    private val compilerLock: Mutex = Mutex()

    init {
        registerRepositories()
    }

    // ---- Windows ----

    /**
     * Open the windows to show at first: those open when the application last ended (see
     * [WorkbenchConfig.windows]), and one on [initialPath] if given (e.g. on the command line)
     * and not shown by one of those; if none, one on the repository to load at first
     * ([initialRepositoryPath]), or on none.
     */
    fun openInitialWindows(initialPath: String?) {
        val saved = config.windows.filter { it -> it.referenceModel in config.referenceModels }.distinctBy { it -> it.referenceModel }
        saved.forEach { it -> openWindow(config.referenceModels[it.referenceModel], it) }
        val savedDirectories = saved.mapNotNull { it -> config.referenceModels[it.referenceModel] }.map { it -> File(it).absoluteFile }
        when {
            initialPath != null && File(initialPath).absoluteFile !in savedDirectories -> openWindow(initialPath)
            windows.isEmpty() -> openWindow(initialRepositoryPath)
        }
    }

    /**
     * Open a window, loading the repository at [path] once shown, if not null; placed and sized as
     * [placement] if not null, else where the platform puts new windows.
     */
    fun openWindow(path: String?, placement: WindowConfig? = null): WorkbenchWindow {
        val windowState = WindowState(
            position = placement?.let { it -> if (it.x != null && it.y != null) WindowPosition(it.x.dp, it.y.dp) else null } ?: WindowPosition.PlatformDefault,
            size = DpSize((placement?.width ?: DEFAULT_WIDTH).dp, (placement?.height ?: DEFAULT_HEIGHT).dp)
        )
        val window = WorkbenchWindow(WorkbenchState(this), windowState, path, placement?.let { it -> DpSize(it.width.dp, it.height.dp) })
        windows.add(window)
        return window
    }

    /** Close [window] (its edits not saved being dropped); if the last one, end the application. */
    fun closeWindow(window: WorkbenchWindow) {
        when {
            windows.size <= 1 -> exit()
            else -> {
                windows.remove(window)
                if (focusedWindow === window)
                    focusedWindow = null
                saveWindows()
            }
        }
    }

    /**
     * End the application from [window], keeping the windows open in the [config], to be opened
     * again next time; if edits of sources are not saved in some, only once the user has
     * confirmed in [window].
     */
    fun requestExit(window: WorkbenchWindow) {
        val edited = windows.filter { it -> it.state.hasUnsavedSources }
        when {
            edited.isEmpty() -> exit()
            else -> window.state.ask(
                Confirmation(
                    "Edited source files are not saved in the windows of:\n" +
                        edited.joinToString("\n") { it -> it.state.referenceModelTag ?: "?" } +
                        "\n\nExit, and drop the edits?",
                    "Exit"
                ) { exit() }
            )
        }
    }

    private fun exit() {
        saveWindows()
        onExit()
    }

    /** The window showing [repository], other than [except]; null if none. */
    fun windowShowing(repository: BmmRepository, except: WorkbenchState? = null): WorkbenchWindow? =
        windows.firstOrNull { it -> it.state !== except && it.state.repository === repository }

    /**
     * Keep the windows showing a reference model of the [config], their places and sizes, in
     * the [config], and save it.
     */
    fun saveWindows() {
        config.windows = windows.mapNotNull { it -> it.config() }
        saveConfig()
    }

    // ---- Compiler ----

    /**
     * Do [action] with the BMM compiler (off the UI thread meanwhile, if it uses it), once
     * no other window or publishing job is using it.
     */
    suspend fun <T> useCompiler(action: suspend () -> T): T =
        compilerLock.withLock {
            isBusy = true
            try {
                action()
            } finally {
                isBusy = false
            }
        }

    /**
     * Run the publishing [job] (off the UI thread), unless the compiler is in use. Returns what
     * [job] does; false if it was not run.
     */
    suspend fun publish(job: () -> Boolean): Boolean {
        if (isBusy)
            return false
        isPublishing = true
        return try {
            useCompiler { withContext(Dispatchers.IO) { job() } }
        } finally {
            isPublishing = false
        }
    }

    // ---- Repositories ----

    /**
     * The repository to load at first: the current reference model of the [config]; else that
     * last loaded by earlier versions of the workbench (kept in the user's preferences); null if
     * none, or no longer there.
     */
    val initialRepositoryPath: String?
        get() = (config.currentReferenceModelPath ?: runCatching { preferences.get(LAST_REPOSITORY_KEY, null) }.getOrNull())
            ?.takeIf { it -> File(it).isDirectory }

    /**
     * Add a [BmmRepository] (not compiled) to the [BmmEnv] for each reference model of the
     * [config] whose directory has none yet.
     */
    private fun registerRepositories() {
        config.referenceModels.forEach { (tag, path) -> registeredRepository(tag, path) }
    }

    /**
     * The repository of the [BmmEnv] whose root directory is [path]; if none, one added to it
     * as [tag] (replacing any of that tag at another path, e.g. after the config was edited, whose
     * state is then dropped by the windows). Null if [path] is not a directory.
     */
    fun registeredRepository(tag: String, path: String): BmmRepository? {
        val replaced = BmmEnv.bmmRepositories[tag]
        val repository = BmmEnv.registerRepository(tag, path)
        when {
            repository == null -> Logger.warn { "BMM repository $tag: $path is not a directory" }
            replaced != null && replaced !== repository && BmmEnv.bmmRepositories[tag] === repository -> windows.forEach { it -> it.state.forget(replaced) }
        }
        return repository
    }

    // ---- Config ----

    /**
     * Read the config file again if changed by something else (e.g. edited by the user), and
     * tell the windows; true if so. If it cannot be read now, say why in the log.
     */
    fun reloadConfigIfChanged(): Boolean {
        if (!config.reloadIfChanged())
            return false
        val error = config.loadError
        when (error) {
            null -> registerRepositories()
            else -> Logger.error { "Cannot read the config file ${config.file.path}: $error" }
        }
        windows.forEach { it -> it.state.configReloaded(error) }
        publishState.configReloaded()
        return true
    }

    /** Save the [config]; returns why it could not be, also said in the log; null if it was. */
    fun saveConfig(): String? =
        config.save()?.also { it -> Logger.warn { "Cannot save the config: $it" } }

    companion object {
        /** Key of the repository last loaded in the user's preferences, by earlier versions (now in the [config]). */
        private const val LAST_REPOSITORY_KEY: String = "lastRepositoryPath"

        private val preferences: Preferences = Preferences.userNodeForPackage(WorkbenchApp::class.java)

        const val DEFAULT_WIDTH: Int = 1200
        const val DEFAULT_HEIGHT: Int = 800
    }
}

/**
 * A window of the [WorkbenchApp]: its [state], and its [windowState] (place and size); it loads
 * the repository at [initialPath] once shown, if not null, and its content is then sized to
 * [initialContentSize], if not null (see [fitContent]).
 */
class WorkbenchWindow(state: WorkbenchState, windowState: WindowState, initialPath: String?, initialContentSize: DpSize?) {

    val state: WorkbenchState = state

    val windowState: WindowState = windowState

    val initialPath: String? = initialPath

    val initialContentSize: DpSize? = initialContentSize

    /** The window of the platform, once shown. */
    var awtWindow: Window? = null

    /** Incremented to ask the window to come to the front. */
    var frontRequests: Int by mutableIntStateOf(0)
        private set

    fun toFront() {
        frontRequests++
    }

    /**
     * Size the content of the window (inside its frame) to [initialContentSize], if any, once
     * shown. The size of a window includes its frame, which on some platforms (e.g. Linux) is
     * only known once the window manager has framed the window; so the content size, not the
     * window size, is kept (see [config]), and the window sized from it once its frame is known
     * (waiting for it a while).
     */
    suspend fun fitContent() {
        val size = initialContentSize ?: return
        val window = awtWindow ?: return
        var waited = 0
        while (!(window.isShowing && window.insets.top > 0) && waited < FRAME_WAIT_MS) {
            delay(FRAME_POLL_MS)
            waited += FRAME_POLL_MS.toInt()
        }
        val insets = window.insets
        windowState.size = DpSize(size.width + (insets.left + insets.right).dp, size.height + (insets.top + insets.bottom).dp)
    }

    /**
     * The config of this window: the reference model shown, the place of the window, and the size
     * of its content; null if none shown.
     */
    fun config(): WindowConfig? {
        val tag = state.referenceModelTag ?: return null
        val position = windowState.position as? WindowPosition.Absolute
        val window = awtWindow
        val insets = window?.insets
        return WindowConfig(
            tag,
            position?.x?.value?.toInt(),
            position?.y?.value?.toInt(),
            if (window != null && insets != null) window.width - insets.left - insets.right else windowState.size.width.value.toInt(),
            if (window != null && insets != null) window.height - insets.top - insets.bottom else windowState.size.height.value.toInt()
        )
    }

    companion object {
        private const val FRAME_WAIT_MS: Int = 2000
        private const val FRAME_POLL_MS: Long = 50
    }
}
