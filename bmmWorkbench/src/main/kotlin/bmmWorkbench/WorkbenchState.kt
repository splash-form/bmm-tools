package org.splashform.bmmWorkbench

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.splashform.bmmCompiler.BmmCompiler
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.modelAccess.BmmModelAccess
import org.splashform.workbenchUi.ConsoleLog
import org.splashform.workbenchUi.Tab
import org.splashform.workbenchUi.TabsState
import org.splashform.workbenchUi.TreeItem
import org.splashform.workbenchUi.TreeState
import java.io.File
import java.util.prefs.Preferences

/**
 * UI state of the BMM workbench: the BMM repository loaded, the tree of its models, the node
 * selected, the tabs open, a status message, and the [console] of the log. It carries out the
 * [ClassActions] on the class names shown in any view.
 */
class WorkbenchState(console: ConsoleLog) : ClassActions {

    /** Output of the log (see [teeLoggerTo]). */
    val console: ConsoleLog = console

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

    var isLoading: Boolean by mutableStateOf(false)
        private set

    var status: String by mutableStateOf("No BMM repository loaded")
        private set

    /** The status after the last load, shown again once a passing message is no longer relevant. */
    private var loadStatus: String = status

    val tabs: TabsState = TabsState()

    // ---- Repository ----

    /** The repository last loaded, from the user's preferences; null if none or no longer there. */
    val lastRepositoryPath: String?
        get() = runCatching { preferences.get(LAST_REPOSITORY_KEY, null) }.getOrNull()?.takeIf { it -> File(it).isDirectory }

    /**
     * Load the BMM repository at [path] (off the UI thread), and show its models. The BMM
     * compiler and model access are process-wide, so this replaces any repository loaded before.
     */
    suspend fun loadRepository(path: String) {
        isLoading = true
        status = "Loading $path ..."
        tabs.closeAll()
        selectedItem = null
        val models = withContext(Dispatchers.IO) {
            BmmCompiler.loadRepository(path)
            BmmModelAccess.bmmModels.values.toList()
        }
        repositoryPath = path
        treeState = TreeState(BmmTreeSource(models))
        classes = allClasses(models)
        isLoading = false
        status = when {
            BmmCompiler.phaseFailed -> "Failed to load $path (see the console)"
            else -> "Loaded ${models.size} models from $path"
        }
        loadStatus = status
        if (BmmCompiler.phaseFailed)
            isConsoleExpanded = true
        runCatching { preferences.put(LAST_REPOSITORY_KEY, path) }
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

    /** Tab of [bmmClass], showing its view [subTabId] at first if not null, else its source. */
    private fun classTab(bmmClass: BmmClass, subTabId: String?): Tab {
        val subTabs = classViewTabs(bmmClass, this, subTabId)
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
        private const val LAST_REPOSITORY_KEY: String = "lastRepositoryPath"

        private val preferences: Preferences = Preferences.userNodeForPackage(WorkbenchState::class.java)
    }
}
