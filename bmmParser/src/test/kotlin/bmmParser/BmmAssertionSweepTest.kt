package bmmParser

import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import java.io.File
import kotlin.test.Test

/**
 * A sweep of the warnings of name resolution in the expressions of the BMM models of the sibling
 * checkouts `~/openEHR/openehr-bmm` and `~/Splash/splashlang/splashlang-bmm` (each skipped if
 * absent): prints their counts by kind, and the warnings themselves, as a picture of what is not
 * resolved. Asserts nothing yet.
 */
class BmmAssertionSweepTest {

    @Test
    fun sweepExpressionWarnings() {
        val home = System.getProperty("user.home")
        listOf("$home/openEHR/openehr-bmm", "$home/Splash/splashlang/splashlang-bmm")
            .filter { it -> File(it).isDirectory }
            .forEach { it -> sweep(it) }
    }

    private fun sweep(path: String) {
        val repo = BmmRepository("sweep-${File(path).name}", path)
        repo.bmmCompiler.loadRepository()

        val warnings = repo.items.values.flatMap { item ->
            item.errorReporter.statuses.values.flatten().filter { it -> it.level == LogLevel.WARN && isResolutionWarning(it.message) }
                .map { it -> "${it.sourceArtefactPath}:${it.sourceLine} ${it.message}" }
        }.distinct().sorted()

        println("==== ${File(path).name}: ${warnings.size} name resolution warnings")
        warnings.groupingBy { it -> kindOf(it) }.eachCount().toList().sortedByDescending { it -> it.second }
            .forEach { (kind, count) -> println("%5d  %s".format(count, kind)) }
        warnings.forEach { it -> println("  $it") }
    }

    private fun isResolutionWarning(message: String): Boolean = RESOLUTION_PATTERNS.any { it -> it.containsMatchIn(message) }

    /** The kind of a warning: its message, without names. */
    private fun kindOf(warning: String): String =
        warning.substringAfter(' ')
            .replace(Regex("'[^']*'"), "'…'")
            .replace(Regex("(class|type) \\S+"), "$1 …")
            .replace(Regex("\\d+ argument\\(s\\), not \\d+"), "n argument(s), not m")

    companion object {
        private val RESOLUTION_PATTERNS = listOf(
            Regex("^no (feature|function) '"), Regex("is not a function$"), Regex("is a procedure"),
            Regex("argument\\(s\\), not"), Regex("^'Result'"), Regex("not a container$"), Regex("did you mean")
        )
    }
}
