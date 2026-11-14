@file:JvmName("BmmWorkbench")

package org.splashform.bmmWorkbench

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyShortcut
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.MenuBar
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import javax.swing.JFileChooser
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.skia.Image as SkiaImage
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.model.BmmPackageContainer
import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.LoggerConfig
import org.splashform.workbenchUi.ConsoleLog
import org.splashform.workbenchUi.ConsolePane
import org.splashform.workbenchUi.HorizontalSplitPane
import org.splashform.workbenchUi.SearchField
import org.splashform.workbenchUi.TabbedPane
import org.splashform.workbenchUi.TreeView
import org.splashform.workbenchUi.badged

/**
 * BMM workbench: a desktop (Compose Multiplatform) browser of a BMM repository. Usage:
 * `BmmWorkbench [<BMM repository root>]`; without an argument, the repository last loaded is
 * loaded again, if there is one.
 */
fun main(args: Array<String>) {
    LoggerConfig.autoDetect(LogLevel.WARN)
    // the log also goes to the console of the window, as well as where it is routed above
    val console = ConsoleLog()
    teeLoggerTo(console)
    val initialPath = args.firstOrNull()
    application {
        val appScope = rememberCoroutineScope()
        val state = remember { WorkbenchState(console, appScope) }
        val icon = remember { appIcon() }
        Window(
            onCloseRequest = { state.confirmDiscardingEdits("Exit") { exitApplication() } },
            title = WINDOW_TITLE,
            icon = icon,
            state = rememberWindowState(width = 1200.dp, height = 800.dp)
        ) {
            val scope = rememberCoroutineScope()
            LaunchedEffect(Unit) {
                (initialPath ?: state.lastRepositoryPath)?.let { it -> state.loadRepository(it) }
            }
            WorkbenchMenuBar(state, scope, onExit = { state.confirmDiscardingEdits("Exit") { exitApplication() } })
            WorkbenchTheme {
                WorkbenchContent(state)
                state.confirmation?.let { it -> ConfirmationDialog(it, onAnswer = { answer -> state.answerConfirmation(answer) }) }
            }
        }
    }
}

/** The icon of the application (the SPLASH logo), shown by the window manager. */
private fun appIcon(): Painter =
    BitmapPainter(SkiaImage.makeFromEncoded(WorkbenchState::class.java.getResourceAsStream(APP_ICON)!!.use { it -> it.readBytes() }).toComposeImageBitmap())

// ---- Menus ----

@Composable
private fun FrameWindowScope.WorkbenchMenuBar(state: WorkbenchState, scope: CoroutineScope, onExit: () -> Unit) {
    MenuBar {
        Menu("File", mnemonic = 'F') {
            Item("Open BMM repository...", shortcut = KeyShortcut(Key.O, ctrl = true)) {
                state.confirmDiscardingEdits("Open another repository") {
                    chooseDirectory(state.repositoryPath)?.let { it -> scope.launch { state.loadRepository(it) } }
                }
            }
            // edits not saved are kept, as are the tabs open
            Item("Reload", shortcut = KeyShortcut(Key.R, ctrl = true), enabled = state.repositoryPath != null && !state.isLoading) {
                scope.launch { state.reloadRepository() }
            }
            Separator()
            Item("Close all tabs", enabled = state.tabs.tabs.isNotEmpty()) { state.tabs.closeAll() }
            Separator()
            Item("Exit") { onExit() }
        }
        Menu("View", mnemonic = 'V') {
            CheckboxItem("Console", checked = state.isConsoleExpanded) { it -> state.isConsoleExpanded = it }
        }
    }
}

/** Directory chosen by the user, starting in [startPath]; null if cancelled. */
private fun chooseDirectory(startPath: String?): String? {
    val chooser = JFileChooser(startPath).apply {
        dialogTitle = "Open BMM repository"
        fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
    }
    return when (chooser.showOpenDialog(null)) {
        JFileChooser.APPROVE_OPTION -> chooser.selectedFile.absolutePath
        else -> null
    }
}

// ---- Content ----

@Composable
private fun WorkbenchContent(state: WorkbenchState) {
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            ToolBar(state)
            HorizontalDivider()
            HorizontalSplitPane(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                first = {
                    when (val treeState = state.treeState) {
                        null -> CentredText(if (state.isLoading) "" else "File > Open BMM repository...")
                        else -> TreeView(
                            state = treeState,
                            modifier = Modifier.fillMaxSize().padding(4.dp),
                            selectedId = state.selectedItem?.id,
                            onSelect = { it ->
                                state.selectedItem = it
                                state.openItem(it)
                            },
                            contextMenu = { it -> (it.payload as? BmmClass)?.let { cls -> state.classContextMenu(cls) } ?: emptyList() },
                            icon = { it -> it.payload?.let { element -> treeIcon(element, state) } }
                        )
                    }
                },
                second = {
                    TabbedPane(state.tabs, Modifier.fillMaxSize(), onTabClick = { it -> state.revealTab(it) }) {
                        CentredText("Click a class to open it")
                    }
                }
            )
            ConsolePane(state.console, state.isConsoleExpanded, onToggle = { state.isConsoleExpanded = !state.isConsoleExpanded })
            HorizontalDivider()
            StatusBar(state)
        }
    }
}

/** The icon of [element] in the tree of the models: that of a class is marked if it has errors or warnings. */
@Composable
private fun treeIcon(element: Any, state: WorkbenchState): Painter? {
    val painter = BmmIcons.painter(element) ?: return null
    return when (element) {
        is BmmClass -> badged(painter, state.classBadges[element.classPath])
        is BmmPackageContainer -> badged(painter, state.containerBadges[element])
        else -> painter
    }
}

/** The tool bar: for now, a search of the classes by name. */
@Composable
private fun ToolBar(state: WorkbenchState) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        SearchField(
            suggestions = { it -> state.searchClasses(it) },
            label = { it -> it.name },
            detail = { it -> it.packagePath },
            onChoose = { it -> state.selectFound(it) },
            onSubmit = { it -> state.selectClassNamed(it) },
            modifier = Modifier.width(SEARCH_FIELD_WIDTH.dp),
            placeholder = "Find class",
            icon = { it -> BmmIcons.painter(it) }
        )
    }
}

@Composable
private fun StatusBar(state: WorkbenchState) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (state.isLoading)
            CircularProgressIndicator(Modifier.size(14.dp).padding(end = 4.dp), strokeWidth = 2.dp)
        Text(state.status, style = MaterialTheme.typography.bodySmall)
    }
}

/** [confirmation] asked in a dialog: [onAnswer] is called with true if confirmed, false if cancelled. */
@Composable
private fun ConfirmationDialog(confirmation: Confirmation, onAnswer: (Boolean) -> Unit) {
    AlertDialog(
        onDismissRequest = { onAnswer(false) },
        confirmButton = { TextButton(onClick = { onAnswer(true) }) { Text(confirmation.confirmLabel) } },
        dismissButton = { TextButton(onClick = { onAnswer(false) }) { Text("Cancel") } },
        text = { Text(confirmation.message) }
    )
}

@Composable
private fun CentredText(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun WorkbenchTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme(), content = content)
}

private const val WINDOW_TITLE: String = "BMM Workbench"
private const val APP_ICON: String = "/icons/app/splash-logo.png"
private const val SEARCH_FIELD_WIDTH: Int = 320
