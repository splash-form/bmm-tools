package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmRepository.BmmRepository
import org.splashform.elModel.ElFunctionCall
import org.splashform.elModel.expression.ElBinaryOperator
import org.splashform.grammarUtils.LogLevel
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * `super` in a function: a call of its precursor, with arguments (`super (other)`) or, for a
 * function of none, without brackets (`super`), as any function of no arguments. The test class
 * is `C_TEMPORAL`, whose `any_allowed` (no arguments) and `c_value_conforms_to` (one) call `super`.
 */
class BmmSuperCallTest {

    // ---- Calls ----

    @Test
    fun superWithoutArguments() {
        // result_valid: Result = super ∧ pattern_constraint.is_empty, i.e. (Result = super) ∧ …
        val anyAllowed = function("any_allowed")
        val and = assertIs<ElBinaryOperator>(anyAllowed.postConditions.single().expression)
        val equality = assertIs<ElBinaryOperator>(and.leftOperand)
        val call = assertIs<ElFunctionCall>(equality.rightOperand)
        assertEquals("super", call.agent.name)
        assertSame(anyAllowed, call.agent.functionDefinition)
        assertTrue(equality.isResolved)
    }

    @Test
    fun noErrorsForSuper() {
        // with and without arguments (c_value_conforms_to has `super (other)`)
        val errors = repository.items.values.flatMap { it -> it.errorReporter.statuses.values.flatten() }
            .filter { it -> it.level == LogLevel.ERROR && it.sourceArtefactPath == "C_TEMPORAL" && "super" in it.message }
            .map { it -> it.message }
        assertEquals(emptyList(), errors)
    }

    // ---- Implementation ----

    private fun function(name: String): BmmFunction = assertIs<BmmFunction>(model.classDefinitions["C_TEMPORAL"]!!.features[name])

    companion object {
        private val repository: BmmRepository by lazy {
            val root = File(BmmSuperCallTest::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI()).absolutePath
            BmmRepository("superCall", root).also { it -> it.bmmCompiler.loadRepository() }
        }

        private val model: BmmModel by lazy {
            repository.bmmModels.values.first { it -> it.classDefinitions.containsKey("C_TEMPORAL") }
        }
    }
}
