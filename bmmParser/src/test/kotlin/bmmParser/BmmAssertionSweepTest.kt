package bmmParser

import org.splashform.bmmModel.metaModel.feature.BmmRoutine
import org.splashform.bmmRepository.BmmRepository
import org.splashform.elModel.ElFeatureRef
import org.splashform.elModel.ElFunctionCall
import org.splashform.elModel.expression.ElBinaryOperator
import org.splashform.elModel.expression.ElExpression
import org.splashform.elModel.expression.ElOperator
import org.splashform.elModel.expression.ElUnaryOperator
import org.splashform.grammarUtils.LogLevel
import java.io.File
import kotlin.test.Test

/**
 * A sweep of the warnings of name resolution, operator binding and typing in the expressions (the
 * assertions) of the BMM models of the sibling checkouts `~/openEHR/openehr-bmm` and
 * `~/Splash/splashlang/splashlang-bmm` (each skipped if absent): prints the counts of the warnings
 * by kind, and the warnings themselves, as a picture of what is not resolved, and the numbers of
 * operators bound and not. Asserts nothing yet.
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

        println("==== ${File(path).name}: ${warnings.size} expression warnings")
        warnings.groupingBy { it -> kindOf(it) }.eachCount().toList().sortedByDescending { it -> it.second }
            .forEach { (kind, count) -> println("%5d  %s".format(count, kind)) }
        warnings.forEach { it -> println("  $it") }

        val classes = repo.bmmModels.values.flatMap { it -> it.classDefinitions.values }.distinctBy { it -> it.name }
        val assertions = classes.flatMap { bmmClass ->
            bmmClass.invariants.values + bmmClass.features.values.filterIsInstance<BmmRoutine>().flatMap { it -> it.preConditions + it.postConditions }
        }
        val operators = assertions.flatMap { it -> operatorsOf(it.expression) }
        println("==== ${File(path).name}: ${operators.size} operators in ${assertions.size} assertions, " +
            "${operators.count { it -> it.isResolved }} bound, ${operators.count { it -> !it.isResolved }} not")
    }

    /** The operators in [expr], down its operands, scopers and arguments. */
    private fun operatorsOf(expr: ElExpression): List<ElOperator> = when (expr) {
        is ElBinaryOperator -> listOf(expr) + operatorsOf(expr.leftOperand) + operatorsOf(expr.rightOperand)
        is ElUnaryOperator -> listOf(expr) + operatorsOf(expr.operand)
        is ElFunctionCall -> (expr.scoper?.let { it -> operatorsOf(it) } ?: emptyList()) +
            expr.agent.closedArgs.items.flatMap { it -> operatorsOf(it.item) }
        is ElFeatureRef -> expr.scoper?.let { it -> operatorsOf(it) } ?: emptyList()
        else -> emptyList()
    }

    private fun isResolutionWarning(message: String): Boolean = RESOLUTION_PATTERNS.any { it -> it.containsMatchIn(message) }

    /** The kind of a warning: its message, without names. */
    private fun kindOf(warning: String): String =
        warning.substringAfter(' ')
            .replace(Regex("'[^']*'"), "'…'")
            .replace(Regex("(class|type) \\S+"), "$1 …")
            .replace(Regex("\\d+ argument\\(s\\), not \\d+"), "n argument(s), not m")
            .replace(Regex("^argument \\d+"), "argument n")
            .replace(Regex("(of types?|conform to|over) \\S+( and \\S+)?"), "$1 …")

    companion object {
        private val RESOLUTION_PATTERNS = listOf(
            Regex("^no (feature|function) '"), Regex("is not a function$"), Regex("is a procedure"),
            Regex("argument\\(s\\), not"), Regex("^'Result'"), Regex("not a container$"), Regex("did you mean"),
            Regex("^no (infix|prefix) operator '"), Regex("^assertion '.*', not Boolean$"), Regex("^argument \\d+ of .* does not conform to"),
            Regex("neither conforming to the other$"), Regex("^body of '.*', not Boolean$")
        )
    }
}
