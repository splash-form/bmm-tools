package org.splashform.bmmWorkbench

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.io.IOException
import java.util.prefs.Preferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.splashform.bmmCompiler.BmmCompiler
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.model.BmmPackageContainer
import org.splashform.bmmModel.modelAccess.BmmModelAccess
import org.splashform.grammarUtils.Logger
import org.splashform.workbenchUi.CodeEditorPosition
import org.splashform.workbenchUi.ConsoleLog
import org.splashform.workbenchUi.IconBadge
import org.splashform.workbenchUi.Tab
import org.splashform.workbenchUi.TabsState
import org.splashform.workbenchUi.TreeItem
import org.splashform.workbenchUi.TreeState

/**
 * UI state of the BMM workbench: the BMM repository loaded, the tree of its models, the node
 * selected, the tabs open, a status message, and the [console] of the log. It carries out the
 * [ClassActions] on the class names shown in any view, and the [SourceActions] on the sources
 * edited. Work that outlives the views starting it (e.g. saving a file, then reloading) is done in
 * [scope], that of the application. The repositories that can be loaded, and the one loaded
 * last, are kept in [config].
 */
class WorkbenchState(console: ConsoleLog, scope: CoroutineScope, config: WorkbenchConfig) : ClassActions, SourceActions {

    /** Output of the log (see [teeLoggerTo]). */
    val console: ConsoleLog = console

    val config: WorkbenchConfig = config

    var isConsoleExpanded: Boolean by mutableStateOf(false)

    /** Root directory of the BMM repository loaded, if any. */
    var repositoryPath: String? by mutableStateOf(null)
        private set

    /** State of the tree of the models loaded (a [BmmTreeSource]); null if none. */
    var treeState: TreeState? by mutableStateOf(null)
        private set

    var selectedItem: TreeItem? by mutableStateOf(null)

    /** All the classes of the models loaded, sorted by name. */
    var classes: List<BmmClass> by mutableStateOf(emptyList())
        private set

    /**
     * The badges of the icons of the classes with errors or warnings in the last compilation,
     * by class path (see [classBadges]).
     */
    var classBadges: Map<String, IconBadge> by mutableStateOf(emptyMap())
        private set

    /**
     * The badges of the icons of the models and packages containing classes with badges, the
     * worst of theirs (see [containerBadges]).
     */
    var containerBadges: Map<BmmPackageContainer, IconBadge> by mutableStateOf(emptyMap())
        private set

    var isLoading: Boolean by mutableStateOf(false)
        private set

    /** True while a publishing job runs (see [publish]); the repository cannot be loaded meanwhile. */
    var isPublishing: Boolean by mutableStateOf(false)
        private set

    /** True while the BMM compiler is in use, by a load or a publishing job. */
    val isBusy: Boolean
        get() = isLoading || isPublishing

    var status: String by mutableStateOf("No BMM repository loaded")
        private set

    /** The status after the last load, shown again once a passing message is no longer relevant. */
    private var loadStatus: String = status

    val tabs: TabsState = TabsState()

    /** The edited texts of source files not yet saved, by path. */
    private val unsavedSources: MutableMap<String, String> = mutableStateMapOf()

    /** Where the editor of each source file saved was, by path. */
    private val savedPositions: MutableMap<String, CodeEditorPosition> = mutableMapOf()

    /** A question to the user, to be answered before going on; null if none. */
    var confirmation: Confirmation? by mutableStateOf(null)
        private set

    private val scope: CoroutineScope = scope

    // ---- Repository ----

    /**
     * The repository to load at first: the current reference model of the [config]; else that
     * last loaded by earlier versions of the workbench (kept in the user's preferences); null if
     * none, or no longer there.
     */
    val initialRepositoryPath: String?
        get() = (config.currentReferenceModelPath ?: runCatching { preferences.get(LAST_REPOSITORY_KEY, null) }.getOrNull())
            ?.takeIf { it -> File(it).isDirectory }

    /** Load the repository of the reference model [tag] of the [config] (see [loadRepository]). */
    suspend fun loadReferenceModel(tag: String) {
        config.referenceModels[tag]?.let { it -> loadRepository(it) }
    }

    /**
     * Load the BMM repository at [path] (off the UI thread), and show its models. The BMM
     * compiler and model access are process-wide, so this replaces any repository loaded before.
     * If [keepTabs] (e.g. when reloading the same repository), the class tabs open are opened
     * again on the classes of the same paths, and the node selected in the tree is selected
     * again; else edits not saved are dropped. The repository becomes the current reference
     * model of the [config] (added to it if new). Nothing is done while [isBusy].
     */
    suspend fun loadRepository(path: String, keepTabs: Boolean = false) {
        if (isBusy)
            return
        isLoading = true
        status = "Loading $path ..."
        val openTabs = tabs.tabs.map { it -> it.id to (it.payload as? TabsState)?.selectedId }
        val selectedTabId = tabs.selectedId
        val selectedItemId = selectedItem?.id
        tabs.closeAll()
        selectedItem = null
        if (!keepTabs) {
            unsavedSources.clear()
            savedPositions.clear()
        }
        val previousTree = treeState.takeIf { it -> keepTabs }
        val (models, badges) = withContext(Dispatchers.IO) {
            BmmCompiler.loadRepository(path)
            val models = BmmModelAccess.bmmModels.values.toList()
            models to classBadges(allClasses(models))
        }
        repositoryPath = path
        treeState = TreeState(BmmTreeSource(models), previousTree)
        classes = allClasses(models)
        classBadges = badges
        containerBadges = containerBadges(models, badges)
        isLoading = false
        status = when {
            BmmCompiler.phaseFailed -> "Failed to load $path (see the console)"
            else -> "Loaded ${models.size} models from $path"
        }
        loadStatus = status
        if (BmmCompiler.phaseFailed)
            isConsoleExpanded = true
        if (keepTabs)
            reopenTabs(openTabs, selectedTabId, selectedItemId)
        if (config.currentReferenceModelPath?.let { it -> File(it).absolutePath } != File(path).absolutePath) {
            config.useReferenceModel(path)
            saveConfig()
        }
    }

    /**
     * Open the config file in the editor of the platform (creating it first if there is none
     * yet); if it cannot be, say why in the status and the log. The edits saved there are read
     * again when a window of the workbench is next focused (see [reloadConfigIfChanged]).
     */
    fun editConfig() {
        val file = config.file
        if (!file.isFile)
            saveConfig()
        scope.launch {
            val error = withContext(Dispatchers.IO) { openInEditor(file) }
            error?.let { it ->
                status = "Cannot open ${file.path}: $it"
                Logger.warn { "Cannot open ${file.path}: $it" }
            }
        }
    }

    /**
     * Read the config file again if changed by something else (e.g. edited by the user); true if
     * so. If it cannot be read now, say why in the status and the log.
     */
    fun reloadConfigIfChanged(): Boolean {
        if (!config.reloadIfChanged())
            return false
        when (val error = config.loadError) {
            null -> status = "Read the config file ${config.file.path} again"
            else -> {
                status = "Cannot read the config file (see the console)"
                Logger.error { "Cannot read the config file ${config.file.path}: $error" }
            }
        }
        return true
    }

    /** Save the [config]; if it cannot be, say why in the status and the log. */
    fun saveConfig() {
        config.save()?.let { it ->
            status = "Cannot save the config: $it"
            Logger.warn { "Cannot save the config: $it" }
        }
    }

    // ---- Publishing ----

    /**
     * Run the publishing [job] (off the UI thread), unless [isBusy]; then load again the
     * repository loaded, if any, since the job replaced it in the BMM compiler. Returns what
     * [job] does; false if it was not run.
     */
    suspend fun publish(job: () -> Boolean): Boolean {
        if (isBusy)
            return false
        isPublishing = true
        status = "Publishing ..."
        val succeeded = try {
            withContext(Dispatchers.IO) { job() }
        } finally {
            isPublishing = false
        }
        when (repositoryPath) {
            null -> status = loadStatus
            else -> reloadRepository()
        }
        return succeeded
    }

    /** Load the repository loaded again (see [loadRepository]), keeping the tabs open. */
    suspend fun reloadRepository() {
        repositoryPath?.let { it -> loadRepository(it, keepTabs = true) }
    }

    /**
     * Open again the class tabs [openTabs] (class path, and view selected), on the classes of
     * the same paths if still there; select the tab [selectedTabId], and the node of the tree
     * [selectedItemId] if still there.
     */
    private fun reopenTabs(openTabs: List<Pair<String, String?>>, selectedTabId: String?, selectedItemId: String?) {
        val classesByPath = classes.associateBy { it -> it.classPath }
        openTabs.forEach { (classPath, viewId) -> classesByPath[classPath]?.let { it -> tabs.open(classTab(it, viewId)) } }
        if (selectedTabId != null && tabs.tabs.any { it -> it.id == selectedTabId })
            tabs.select(selectedTabId)
        val treeState = treeState
        if (selectedItemId != null && treeState != null)
            treeState.findPath { it -> it.id == selectedItemId }?.let { path ->
                treeState.reveal(path, scroll = false)
                selectedItem = path.last()
            }
    }

    // ---- Sources ----

    /** True if there are edits of sources not yet saved. */
    val hasUnsavedSources: Boolean
        get() = unsavedSources.isNotEmpty()

    override fun unsavedSource(path: String): String? = unsavedSources[path]

    override fun setUnsavedSource(path: String, text: String?) {
        when (text) {
            null -> unsavedSources.remove(path)
            else -> unsavedSources[path] = text
        }
    }

    /**
     * Write [text] to the file [path] (off the UI thread), then reload the repository, keeping
     * the tabs open, so that the classes shown are those compiled from it; its editor opens
     * again at [position]. If the file cannot be
     * written, the edits are kept, and the status says why.
     */
    override fun saveSource(path: String, text: String, position: CodeEditorPosition) {
        if (isBusy)
            return
        savedPositions[path] = position
        scope.launch {
            val error = withContext(Dispatchers.IO) {
                try {
                    File(path).writeText(text)
                    null
                } catch (e: IOException) {
                    e.message ?: e.toString()
                }
            }
            when (error) {
                null -> {
                    unsavedSources.remove(path)
                    reloadRepository()
                    status = "Saved ${File(path).name}; " + status.replaceFirstChar { it -> it.lowercase() }
                    loadStatus = status
                }
                else -> status = "Cannot save $path: $error"
            }
        }
    }

    override fun savedPosition(path: String): CodeEditorPosition? = savedPositions[path]

    /**
     * Do [action] (e.g. exit, or open another repository), which would drop the edits of sources
     * not saved; if there are any, only once the user has confirmed (see [confirmation]).
     */
    fun confirmDiscardingEdits(actionName: String, action: () -> Unit) {
        when {
            unsavedSources.isEmpty() -> action()
            else -> confirmation = Confirmation(
                "${unsavedSources.size} edited source file(s) not saved:\n" +
                    unsavedSources.keys.sorted().joinToString("\n") { it -> File(it).name } +
                    "\n\n$actionName, and drop the edits?",
                actionName,
                action
            )
        }
    }

    /** Close the [confirmation], having confirmed it if [confirmed]. */
    fun answerConfirmation(confirmed: Boolean) {
        val current = confirmation
        confirmation = null
        if (confirmed)
            current?.action?.invoke()
    }

    // ---- Class search ----

    /** The classes whose names contain [text] (ignoring case), those starting with it first. */
    fun searchClasses(text: String): List<BmmClass> = matchingClasses(classes, text)

    /** [select] [bmmClass], found by a search; clears any message of an earlier search. */
    fun selectFound(bmmClass: BmmClass) {
        status = loadStatus
        select(bmmClass)
    }

    /** [selectFound] the class named [text] (ignoring case), if there is one; true if so. */
    fun selectClassNamed(text: String): Boolean =
        when (val bmmClass = classNamed(classes, text)) {
            null -> {
                status = "No class named '${text.trim()}'"
                false
            }
            else -> {
                selectFound(bmmClass)
                true
            }
        }

    // ---- Class actions ----

    /** Open a tab for [item], if it stands for something with a page (a class); true if one was opened. */
    fun openItem(item: TreeItem): Boolean =
        when (val payload = item.payload) {
            is BmmClass -> {
                open(payload)
                true
            }
            else -> false
        }

    /**
     * Open the tab of [bmmClass] as in [ClassActions.open], showing the same view as the class
     * tab selected before, if the class has it (so that the view stays the same while moving
     * from class to class).
     */
    override fun open(bmmClass: BmmClass) {
        val tabId = classTabId(bmmClass)
        val viewId = (tabs.selected?.payload as? TabsState)?.selectedId
        when (val existing = tabs.tabs.firstOrNull { it -> it.id == tabId }) {
            null -> tabs.open(classTab(bmmClass, viewId))
            else -> {
                val views = existing.payload as? TabsState
                if (viewId != null && views != null && views.tabs.any { it -> it.id == viewId })
                    views.select(viewId)
                tabs.select(tabId)
            }
        }
    }

    override fun select(bmmClass: BmmClass) {
        reveal(bmmClass)
        open(bmmClass)
    }

    override fun retarget(bmmClass: BmmClass) {
        reveal(bmmClass)
        val current = tabs.selected
        when {
            current == null -> open(bmmClass)
            current.id == classTabId(bmmClass) -> {}
            else -> tabs.replace(current.id, classTab(bmmClass, (current.payload as? TabsState)?.selectedId))
        }
    }

    /** Select the class of [tab] (a class tab) in the tree, expanding the nodes above it, and scroll it into view. */
    fun revealTab(tab: Tab) {
        classes.firstOrNull { it -> classTabId(it) == tab.id }?.let { it -> reveal(it) }
    }

    /** Tab of [bmmClass], showing its view [subTabId] at first if not null, else its source. */
    private fun classTab(bmmClass: BmmClass, subTabId: String?): Tab {
        val subTabs = classViewTabs(bmmClass, this, this, subTabId)
        return Tab(classTabId(bmmClass), bmmClass.name, subTabs, icon = { BmmIcons.painter(bmmClass) }) { ClassPage(bmmClass, subTabs) }
    }

    private fun classTabId(bmmClass: BmmClass): String = bmmClass.classPath

    // ---- Tree ----

    /**
     * Select the node of [bmmClass] in the tree, expanding the nodes above it, and scroll it
     * into view. If the class is in more than one model, prefer the model of the node selected.
     */
    private fun reveal(bmmClass: BmmClass) {
        val treeState = treeState ?: return
        val selectedModelId = selectedItem?.id?.substringBefore(BmmTreeSource.ID_SEPARATOR)
        val path = treeState.findPath(rootOrder = { roots -> roots.sortedBy { it -> it.id != selectedModelId } }) { it ->
            (it.payload as? BmmClass)?.classPath == bmmClass.classPath
        }
        if (path != null) {
            treeState.reveal(path)
            selectedItem = path.last()
        }
    }

    companion object {
        /** Key of the repository last loaded in the user's preferences, by earlier versions (now in the [config]). */
        private const val LAST_REPOSITORY_KEY: String = "lastRepositoryPath"

        private val preferences: Preferences = Preferences.userNodeForPackage(WorkbenchState::class.java)
    }
}

/** A question to the user: [message], to which [confirmLabel] does [action]; or cancel. */
class Confirmation(message: String, confirmLabel: String, action: () -> Unit) {

    val message: String = message

    val confirmLabel: String = confirmLabel

    val action: () -> Unit = action
}
