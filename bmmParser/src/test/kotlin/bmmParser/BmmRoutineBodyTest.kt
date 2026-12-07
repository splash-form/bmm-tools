package bmmParser

import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.metaModel.statement.BmmAssignment
import org.splashform.bmmModel.metaModel.statement.BmmRoutineDefinition
import org.splashform.bmmRepository.BmmRepository
import org.splashform.elModel.decision.ElConditionChain
import org.splashform.elModel.expression.ElBinaryOperator
import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.Logger
import org.splashform.grammarUtils.LoggerSink
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Checks the bodies of routines built by the BMM compiler (`do` blocks: their assignments), on the
 * sibling checkouts `~/openEHR/openehr-bmm` and `~/Splash/splashlang/splashlang-bmm` (skipped if
 * absent): an expression (`CODE_PHRASE.as_string`), and a condition table (`when`, as an
 * `ElConditionChain`: `C_temporal.valid_value`), with no errors reported for them.
 */
class BmmRoutineBodyTest {

    private val home: String = System.getProperty("user.home")

    @Test
    fun expressionAssignment() {
        val (models, _) = load("$home/openEHR/openehr-bmm") ?: return
        val source = resultSource(models.first { it -> it.hasClassDefinition("CODE_PHRASE") }, "CODE_PHRASE", "as_string")
        assertTrue(source is ElBinaryOperator, source.toString())
    }

    @Test
    fun conditionTableAssignment() {
        val (models, errors) = load("$home/Splash/splashlang/splashlang-bmm") ?: return
        models.filter { it -> it.hasClassDefinition("C_temporal") }.forEach { it ->
            val source = resultSource(it, "C_temporal", "valid_value")
            assertTrue(source is ElConditionChain<*>, source.toString())
            assertEquals(1, source.items.size)
        }
        assertTrue(errors.none { it -> "C_temporal" in it }, errors.toString())
    }

    /** The models of the BMM repository at [path], and the errors reported compiling it; null if there is no such checkout. */
    private fun load(path: String): Pair<List<BmmModel>, List<String>>? {
        if (!File(path).isDirectory)
            return null
        val errors = mutableListOf<String>()
        val repository = BmmRepository("routine-bodies-${File(path).name}", path)
        repository.logger = Logger(LoggerSink { level, message -> if (level == LogLevel.ERROR) errors.add(message()) }).also { it -> it.level = LogLevel.WARN }
        repository.bmmCompiler.loadRepository()
        return Pair(repository.bmmModels.values.toList(), errors)
    }

    /** The source of the assignment of `Result` in the body of the function [function] of [className] in [model]. */
    private fun resultSource(model: BmmModel, className: String, function: String): Any? {
        val definition = (model.classDefinition(className).asFlat().features[function] as BmmFunction).definition as BmmRoutineDefinition
        return definition.body.filterIsInstance<BmmAssignment>().single { it -> it.target.name == "Result" }.source
    }
}
