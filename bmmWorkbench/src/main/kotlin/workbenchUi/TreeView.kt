package org.splashform.workbenchUi

import androidx.compose.foundation.ContextMenuArea
import androidx.compose.foundation.ContextMenuItem
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * A node of a tree shown by [TreeView]: [id] is unique in the tree; [kind] is a short
 * category shown before the label (e.g. "pkg", "class"), standing in for an icon for now;
 * [payload] is the model object the node stands for.
 */
data class TreeItem(
    val id: String,
    val label: String,
    val kind: String = "",
    val hasChildren: Boolean = false,
    val payload: Any? = null
)

/**
 * Source of the nodes of a tree, fetched lazily: the children of a node are only asked for when
 * it is first expanded, so that large trees (e.g. flattened archetypes) stay cheap.
 */
interface TreeSource {

    fun roots(): List<TreeItem>

    fun children(item: TreeItem): List<TreeItem>
}

/**
 * The state of a [TreeView] of [source]: the nodes expanded (with their children fetched), and
 * the scroll position. Held outside the view so that its owner can expand and reveal nodes.
 * If [previous] (the state of an earlier tree of nodes with the same ids, e.g. before a reload),
 * the nodes expanded in it that are still there are expanded, and the scroll position is kept.
 */
class TreeState(source: TreeSource, previous: TreeState? = null) {

    val source: TreeSource = source

    val roots: List<TreeItem> by lazy { source.roots() }

    /** Children fetched so far, keyed by parent id; a node is expanded if its id is a key. */
    val expanded: MutableMap<String, List<TreeItem>> = mutableStateMapOf()

    val listState: LazyListState = LazyListState(
        previous?.listState?.firstVisibleItemIndex ?: 0,
        previous?.listState?.firstVisibleItemScrollOffset ?: 0
    )

    /** Id of a node to scroll into view, once it is visible; null if none. */
    var scrollRequestId: String? by mutableStateOf(null)

    init {
        previous?.let { it -> expandIds(it.expanded.keys.toSet()) }
    }

    fun isExpanded(item: TreeItem): Boolean = expanded.containsKey(item.id)

    fun toggle(item: TreeItem) {
        when {
            !item.hasChildren -> {}
            isExpanded(item) -> expanded.remove(item.id)
            else -> expanded[item.id] = source.children(item)
        }
    }

    fun expand(item: TreeItem) {
        if (item.hasChildren && !isExpanded(item))
            expanded[item.id] = source.children(item)
    }

    /** Expand all the nodes, fetching the whole tree (which should then be small enough). */
    fun expandAll() {
        fun expandSubtrees(items: List<TreeItem>) {
            items.filter { it -> it.hasChildren }.forEach { it ->
                expand(it)
                expandSubtrees(expanded.getValue(it.id))
            }
        }
        expandSubtrees(roots)
    }

    /**
     * The nodes from a root down to the first node (depth first, roots in the order of
     * [rootOrder]) satisfying [matches]; null if none does. Fetches the children of the nodes
     * searched, without expanding them.
     */
    fun findPath(rootOrder: (List<TreeItem>) -> List<TreeItem> = { it -> it }, matches: (TreeItem) -> Boolean): List<TreeItem>? {
        fun search(item: TreeItem): List<TreeItem>? =
            when {
                matches(item) -> listOf(item)
                !item.hasChildren -> null
                else -> (expanded[item.id] ?: source.children(item))
                    .firstNotNullOfOrNull { it -> search(it) }
                    ?.let { it -> listOf(item) + it }
            }
        return rootOrder(roots).firstNotNullOfOrNull { it -> search(it) }
    }

    /** Expand the nodes of [path] (from a root) above its last one, and, if [scroll], scroll that one into view. */
    fun reveal(path: List<TreeItem>, scroll: Boolean = true) {
        path.dropLast(1).forEach { it -> expand(it) }
        if (scroll)
            scrollRequestId = path.lastOrNull()?.id
    }

    /** Expand the nodes whose ids are in [ids], below expanded nodes (or roots) only. */
    private fun expandIds(ids: Set<String>) {
        fun expandSubtrees(items: List<TreeItem>) {
            items.filter { it -> it.id in ids }.forEach { it ->
                expand(it)
                expanded[it.id]?.let { children -> expandSubtrees(children) }
            }
        }
        expandSubtrees(roots)
    }

    /** The rows visible: the roots, and recursively the children of the expanded nodes. */
    internal fun visibleRows(): List<TreeRow> {
        val result = mutableListOf<TreeRow>()
        fun addRows(items: List<TreeItem>, depth: Int) {
            items.forEach { it ->
                result.add(TreeRow(it, depth))
                expanded[it.id]?.let { children -> addRows(children, depth + 1) }
            }
        }
        addRows(roots, 0)
        return result
    }
}

/** A visible row of a [TreeView]: [item], at [depth] below a root. */
internal data class TreeRow(val item: TreeItem, val depth: Int)

/**
 * A lazily expanded, virtualised tree of the nodes of [state]. A click on a node's arrow
 * expands or collapses it; a click on the node selects it ([onSelect]); a double click selects
 * and opens it ([onOpen], which returns true if it opened something), or else expands or collapses it;
 * a right click shows the [contextMenu] of the node, if not empty. A node is shown with its
 * [icon] if it has one, else with its kind (as text); its label is shown in the parts given by
 * [labelParts], some of which may be links (see [linkedText]), if not null.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TreeView(
    state: TreeState,
    modifier: Modifier = Modifier,
    selectedId: String? = null,
    onSelect: (TreeItem) -> Unit = { _ -> },
    onOpen: (TreeItem) -> Boolean = { _ -> false },
    contextMenu: (TreeItem) -> List<ContextMenuItem> = { _ -> emptyList() },
    icon: @Composable (TreeItem) -> Painter? = { _ -> null },
    labelParts: (TreeItem) -> List<TextPart>? = { _ -> null }
) {
    val rows = state.visibleRows()

    LaunchedEffect(state.scrollRequestId) {
        val index = rows.indexOfFirst { it -> it.item.id == state.scrollRequestId }
        val visible = state.listState.layoutInfo.visibleItemsInfo
        if (index >= 0 && (visible.none { it -> it.index == index } || visible.last().index == index))
            state.listState.scrollToItem(maxOf(0, index - SCROLL_CONTEXT_ROWS))
        state.scrollRequestId = null
    }

    Box(modifier) {
        LazyColumn(Modifier.fillMaxSize().padding(end = 12.dp), state = state.listState) {
            items(rows, key = { it -> it.item.id }) { row ->
                val item = row.item
                val isSelected = item.id == selectedId
                ContextMenuArea(items = { contextMenu(item) }) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                            .combinedClickable(
                                onClick = { onSelect(item) },
                                onDoubleClick = {
                                    onSelect(item)
                                    if (!onOpen(item))
                                        state.toggle(item)
                                }
                            )
                            .padding(start = (row.depth * INDENT_DP).dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when {
                                !item.hasChildren -> ""
                                state.isExpanded(item) -> EXPANDED_ARROW
                                else -> COLLAPSED_ARROW
                            },
                            modifier = Modifier.width(18.dp).combinedClickable(onClick = { state.toggle(item) }),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        val painter = icon(item)
                        when {
                            painter != null -> IconImage(painter, Modifier.padding(end = 6.dp))
                            item.kind.isNotEmpty() -> Text(
                                text = item.kind,
                                modifier = Modifier.padding(end = 6.dp),
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Text(
                            labelParts(item)?.let { it -> linkedText(it) } ?: AnnotatedString(item.label),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
        VerticalScrollbar(
            adapter = rememberScrollbarAdapter(state.listState),
            modifier = Modifier.align(Alignment.CenterEnd)
        )
    }
}

private const val INDENT_DP: Int = 16
private const val SCROLL_CONTEXT_ROWS: Int = 5
private const val COLLAPSED_ARROW: String = "▸"
private const val EXPANDED_ARROW: String = "▾"
