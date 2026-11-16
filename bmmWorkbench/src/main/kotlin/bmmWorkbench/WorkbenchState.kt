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
import bmmCompiler.BmmEnv
import bmmCompiler.BmmRepository
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.metaModel.model.BmmPackageContainer
import org.splashform.grammarUtils.Logger
import org.splashform.workbenchUi.CodeEditorPosition
import org.splashform.workbenchUi.ConsoleLog
import org.splashform.workbenchUi.IconBadge
import org.splashform.workbenchUi.Tab
import org.splashform.workbenchUi.TabsState
import org.splashform.workbenchUi.TreeItem
import org.splashform.workbenchUi.TreeState

/**
 * UI state of the BMM workbench: the BMM repository shown, the tree of its models, the node
 * selected, the tabs open, a status message, and the [console] of the log. Each repository of
 * the [config] has a [BmmRepository] in the [BmmEnv] from the start, compiled only once shown
 * (see [loadRepository]); what was shown of each one compiled is kept, to be shown again as it
 * was when it is chosen again. It carries out the
 * [ClassActions] on the class names shown in any view, and the [SourceActions] on the sources
 * edited. Work that outlives the views starting it (e.g. saving a file, then reloading) is done in
 * [scope], that of the application. The repositories that can be loaded, and the one loaded
 * last, are kept in [config].
 */
class WorkbenchState(console: ConsoleLog, scope: CoroutineScope, config: WorkbenchConfig) : ClassActions, SourceActions {

    /** Output of the log (see [teeLoggerTo]). */
    val console: ConsoleLog = console

    /** Where the compiler messages of the repositories compiled here go: the [console] only. */
    private val compilerLogger: Logger = consoleLogger(console)

    val config: WorkbenchConfig = config

    var isConsoleExpanded: Boolean by mutableStateOf(false)

    /** The BMM repository shown, if any. */
    var repository: BmmRepository? by mutableStateOf(null)
        private set

    /** Root directory of the [repository] shown, if any. */
    val repositoryPath: String?
        get() = repository?.absSrcRepoDir?.path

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

    /** What is shown of each repository compiled, the [repository] shown included. */
    private val loadedRepositories: MutableMap<BmmRepository, LoadedRepository> = mutableMapOf()

    init {
        registerRepositories()
    }

    // ---- Repository ----

    /**
     * The repository to load at first: the current reference model of the [config]; else that
     * last loaded by earlier versions of the workbench (kept in the user's preferences); null if
     * none, or no longer there.
     */
    val initialRepositoryPath: String?
        get() = (config.currentReferenceModelPath ?: runCatching { preferences.get(LAST_REPOSITORY_KEY, null) }.getOrNull())
            ?.takeIf { it -> File(it).isDirectory }

    /** Show the repository of the reference model [tag] of the [config] (see [loadRepository]). */
    suspend fun loadReferenceModel(tag: String) {
        config.referenceModels[tag]?.let { it -> loadRepository(it) }
    }

    /**
     * Show the BMM repository at [path], which becomes the current reference model of the
     * [config] (added to it if new). If it was compiled before, it is shown as it was left
     * (tabs, selection, and the results of that compilation); else it is compiled first (off
     * the UI thread). Edits of sources not saved are dropped. Nothing is done while [isBusy], or
     * if it is the [repository] shown already.
     */
    suspend fun loadRepository(path: String) {
        if (isBusy)
            return
        val absolutePath = File(path).absolutePath
        if (config.currentReferenceModelPath?.let { it -> File(it).absolutePath } != absolutePath) {
            config.useReferenceModel(absolutePath)
            saveConfig()
        }
        val target = registeredRepository(config.currentReferenceModel ?: File(absolutePath).name, absolutePath)
        when {
            target == null -> status = "Cannot load $path: not a directory"
            target === repository -> {}
            else -> {
                keepView()
                unsavedSources.clear()
                savedPositions.clear()
                // as shown last, unless compiled again since (e.g. by a publishing job)
                when (val loaded = loadedRepositories[target]?.takeIf { it -> it.models == target.bmmModels.values.toList() }) {
                    null -> compile(target, keepView = false, fromScratch = false)
                    else -> show(loaded)
                }
            }
        }
    }

    /**
     * Compile the [repository] shown again (off the UI thread), and show the result, keeping the
     * tabs open (on the classes of the same paths) and the node selected.
     */
    suspend fun reloadRepository() {
        if (isBusy)
            return
        repository?.let { it -> compile(it, keepView = true) }
    }

    /**
     * Compile [target] (off the UI thread), from scratch, and show it; if not [fromScratch], only
     * if not compiled yet (e.g. by a publishing job). If [keepView] ([target] being the
     * [repository] shown), the class tabs open are opened again on the classes of the same paths,
     * and the node selected in the tree is selected again.
     */
    private suspend fun compile(target: BmmRepository, keepView: Boolean, fromScratch: Boolean = true) {
        isLoading = true
        val path = target.absSrcRepoDir.path
        status = "Loading $path ..."
        val view = currentView().takeIf { it -> keepView }
        val previousTree = treeState.takeIf { it -> keepView }
        tabs.closeAll()
        selectedItem = null
        val (models, classes, badges) = try {
            withContext(Dispatchers.IO) {
                if (fromScratch || target.items.isEmpty()) {
                    target.logger = compilerLogger
                    target.clear()
                    target.bmmCompiler.loadRepository()
                }
                val models = target.bmmModels.values.toList()
                val classes = allClasses(models)
                Triple(models, classes, classBadges(classes))
            }
        } finally {
            isLoading = false
        }
        val failed = target.bmmCompiler.phaseFailed
        val loaded = LoadedRepository(
            target,
            models,
            classes,
            badges,
            containerBadges(models, badges),
            when {
                failed -> "Failed to load $path (see the console)"
                else -> "Loaded ${models.size} models from $path"
            },
            TreeState(BmmTreeSource(models), previousTree)
        )
        view?.let { it -> loaded.view = it }
        loadedRepositories[target] = loaded
        show(loaded)
        if (failed)
            isConsoleExpanded = true
    }

    /** Show the repository [loaded], as it was left. */
    private fun show(loaded: LoadedRepository) {
        tabs.closeAll()
        selectedItem = null
        repository = loaded.repository
        treeState = loaded.treeState
        classes = loaded.classes
        classBadges = loaded.classBadges
        containerBadges = loaded.containerBadges
        status = loaded.status
        loadStatus = status
        val view = loaded.view
        reopenTabs(view.openTabs, view.selectedTabId, view.selectedItemId)
    }

    /** Keep what is shown of the [repository] shown, to show it again so later. */
    private fun keepView() {
        repository?.let { it -> loadedRepositories[it] }?.let { it ->
            it.treeState = treeState ?: it.treeState
            it.view = currentView()
        }
    }

    /** The tabs open, the tab selected, and the node of the tree selected. */
    private fun currentView(): RepositoryView =
        RepositoryView(tabs.tabs.map { it -> it.id to (it.payload as? TabsState)?.selectedId }, tabs.selectedId, selectedItem?.id)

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
     * state is then dropped). Null if [path] is not a directory.
     */
    private fun registeredRepository(tag: String, path: String): BmmRepository? {
        val replaced = BmmEnv.bmmRepositories[tag]
        val repository = BmmEnv.registerRepository(tag, path)
        when {
            repository == null -> Logger.warn { "BMM repository $tag: $path is not a directory" }
            replaced != null && replaced !== repository && BmmEnv.bmmRepositories[tag] === repository -> loadedRepositories.remove(replaced)
        }
        return repository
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
            null -> {
                status = "Read the config file ${config.file.path} again"
                registerRepositories()
            }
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
     * Run the publishing [job] (off the UI thread), unless [isBusy]. Returns what [job] does;
     * false if it was not run.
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
        status = loadStatus
        return succeeded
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

/**
 * What the workbench shows of the compiled [repository]: its [models], their [classes], their
 * badges, the status of the compilation, the tree of the models, and the [view] left.
 */
private class LoadedRepository(
    repository: BmmRepository,
    models: List<BmmModel>,
    classes: List<BmmClass>,
    classBadges: Map<String, IconBadge>,
    containerBadges: Map<BmmPackageContainer, IconBadge>,
    status: String,
    treeState: TreeState
) {
    val repository: BmmRepository = repository

    val models: List<BmmModel> = models

    val classes: List<BmmClass> = classes

    val classBadges: Map<String, IconBadge> = classBadges

    val containerBadges: Map<BmmPackageContainer, IconBadge> = containerBadges

    val status: String = status

    var treeState: TreeState = treeState

    var view: RepositoryView = RepositoryView(emptyList(), null, null)
}

/** The tabs open (class path, and view selected), the tab selected, and the node of the tree selected. */
private class RepositoryView(openTabs: List<Pair<String, String?>>, selectedTabId: String?, selectedItemId: String?) {

    val openTabs: List<Pair<String, String?>> = openTabs

    val selectedTabId: String? = selectedTabId

    val selectedItemId: String? = selectedItemId
}

/** A question to the user: [message], to which [confirmLabel] does [action]; or cancel. */
class Confirmation(message: String, confirmLabel: String, action: () -> Unit) {

    val message: String = message

    val confirmLabel: String = confirmLabel

    val action: () -> Unit = action
}
