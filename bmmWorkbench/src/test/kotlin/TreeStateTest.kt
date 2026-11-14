import org.splashform.workbenchUi.TreeItem
import org.splashform.workbenchUi.TreeSource
import org.splashform.workbenchUi.TreeState
import kotlin.test.Test
import kotlin.test.assertEquals

/** A [TreeState] made from an earlier one keeps the nodes expanded that are still there. */
class TreeStateTest {

    @Test
    fun expansionIsKept() {
        val before = TreeState(PathSource(setOf("a", "a/x", "a/x/1", "b", "b/y")))
        before.expand(item("a"))
        before.expand(item("a/x"))
        before.expand(item("b"))
        before.expand(item("b/y"))

        // "b/y" is gone; "a/x" expanded again, below "a"
        val after = TreeState(PathSource(setOf("a", "a/x", "a/x/1", "b", "b/z")), before)
        assertEquals(setOf("a", "a/x", "b"), after.expanded.keys.toSet())
    }

    // ---- Fakes ----

    /** Nodes named by paths ("a/x" is a child of "a"). */
    private class PathSource(paths: Set<String>) : TreeSource {

        private val paths: Set<String> = paths

        override fun roots(): List<TreeItem> = itemsUnder(null)

        override fun children(item: TreeItem): List<TreeItem> = itemsUnder(item.id)

        private fun itemsUnder(parent: String?): List<TreeItem> =
            paths.filter { it -> it.substringBeforeLast('/', "").ifEmpty { null } == parent }.sorted()
                .map { it -> TreeItem(it, it, hasChildren = paths.any { other -> other.startsWith("$it/") }) }
    }

    private fun item(id: String): TreeItem = TreeItem(id, id, hasChildren = true)
}
