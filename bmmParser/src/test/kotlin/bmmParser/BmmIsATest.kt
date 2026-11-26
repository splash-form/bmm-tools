package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmRepository.BmmRepository
import org.splashform.elModel.ElFeatureRef
import org.splashform.elModel.ElPropertyRef
import org.splashform.elModel.expression.ElBinaryOperator
import org.splashform.elModel.expression.ElExpression
import org.splashform.elModel.expression.ElIsA
import org.splashform.elModel.expression.ElUnaryOperator
import org.splashform.grammarUtils.LogLevel
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The type test `x is_a T`: an [ElIsA]; references to `x` in the operands evaluated only if it passes
 * are of `T` (`text is_a DV_CODED_TEXT ⇒ ∃text.defining_code`), and only there. The test class is
 * `EXPR_IS_A`.
 */
class BmmIsATest {

    // ---- The test ----

    @Test
    fun isAIsATypeTest() {
        // coded_code: ∃text ∧ text is_a DV_CODED_TEXT ⇒ ∃text.defining_code
        val implies = assertIs<ElBinaryOperator>(invariant("coded_code"))
        val isA = assertIs<ElIsA>(assertIs<ElBinaryOperator>(implies.leftOperand).rightOperand)
        assertEquals("text", isA.operand.reference())
        assertSame(model.classDefinitions["DV_CODED_TEXT"], (isA.testedType as org.splashform.bmmModel.metaModel.type.BmmModelType).definingClass)
        assertNull(isA.operand.narrowedType)
        assertEquals("text is_a DV_CODED_TEXT", isA.toString())
    }

    // ---- The type assumed ----

    @Test
    fun referencesWhereTheTestPassedAreOfTheTypeTested() {
        // coded_code: ∃text ∧ text is_a DV_CODED_TEXT ⇒ ∃text.defining_code
        val exists = assertIs<ElUnaryOperator>(assertIs<ElBinaryOperator>(invariant("coded_code")).rightOperand)
        val definingCode = assertIs<ElPropertyRef>(exists.operand)
        assertTrue(definingCode.isResolved)
        val text = assertIs<ElPropertyRef>(definingCode.scoper)
        assertEquals("DV_CODED_TEXT", text.evalType().typeName)
        assertEquals("DV_TEXT", text.definition.bmmType.typeName)

        // the features of the declared type too; after the test in a chain of ∧; after ∨, if
        // the test passed when the left side is false
        listOf("coded_code", "and_value", "and_chain", "or_not").forEach { it ->
            assertEquals(emptyList(), unresolved(invariant(it)), it)
        }
    }

    @Test
    fun referencesWhereTheTestMayHaveFailedAreNot() {
        // in another expression, before the test, after ∨, ¬, ⊻, or a test in an antecedent
        listOf("other_expression", "ref_before", "after_or", "after_not", "after_xor", "in_antecedent").forEach { it ->
            assertEquals(listOf("defining_code"), unresolved(invariant(it)), it)
        }
    }

    @Test
    fun statuses() {
        val statuses = repository.items.values.flatMap { it -> it.errorReporter.statuses.values.flatten() }
            .filter { it -> it.level in setOf(LogLevel.ERROR, LogLevel.WARN) && it.sourceArtefactPath == "EXPR_IS_A" }
            .map { it -> it.message }.distinct()
        assertEquals(setOf(
            "no feature 'defining_code' in type DV_TEXT",
            "'count' is of type Integer, unrelated to DV_TEXT; the test is always false",
            "no class found for type NO_SUCH_TYPE - missing import?"
        ), statuses.toSet(), statuses.toString())
    }

    // ---- Implementation ----

    private fun invariant(tag: String): ElExpression = model.classDefinitions["EXPR_IS_A"]!!.invariants[tag]!!.expression

    /** The names of the references in [expr] not resolved. */
    private fun unresolved(expr: ElExpression): List<String> = when (expr) {
        is ElBinaryOperator -> unresolved(expr.leftOperand) + unresolved(expr.rightOperand)
        is ElUnaryOperator -> unresolved(expr.operand)
        is ElIsA -> unresolved(expr.operand)
        is ElFeatureRef -> (expr.scoper as? ElExpression)?.let { it -> unresolved(it) }.orEmpty() + (if (expr.isResolved) emptyList() else listOf(expr.name))
        else -> emptyList()
    }

    companion object {
        private val repository: BmmRepository by lazy {
            val root = File(BmmIsATest::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI()).absolutePath
            BmmRepository("isA", root).also { it -> it.bmmCompiler.loadRepository() }
        }

        private val model: BmmModel by lazy {
            repository.bmmModels.values.first { it -> it.classDefinitions.containsKey("EXPR_IS_A") }
        }
    }
}
