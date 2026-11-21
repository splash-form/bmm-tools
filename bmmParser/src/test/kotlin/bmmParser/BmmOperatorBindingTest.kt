package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmCompiler.BmmBuiltinOperators
import org.splashform.bmmModel.metaModel.feature.BmmOperatorPosition
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.metaModel.type.BmmModelType
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.bmmRepository.BmmRepository
import org.splashform.elModel.expression.ElBinaryOperator
import org.splashform.elModel.expression.ElExpression
import org.splashform.elModel.expression.ElLiteral
import org.splashform.elModel.expression.ElMatches
import org.splashform.elModel.expression.ElOperator
import org.splashform.elModel.expression.ElUnaryOperator
import org.splashform.grammarUtils.LogLevel
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The binding of operators to the functions they alias, while expressions are built (pass 2 of
 * the builder): the invariants of the test class `EXPR_OPS`, one per rule.
 */
class BmmOperatorBindingTest {

    @Test
    fun infixOperatorOfTheLeftOperandType() {
        val op = binary("infix_integer")
        assertSame(classOf("Integer").features["less_than"], functionOf(op))
        assertEquals("Boolean", op.evalType().typeName)
        assertSame(op.rightOperand, op.call.agent.closedArgs.items.single().item)
    }

    @Test
    fun inheritedAlias() {
        assertEquals("greater_than_or_equal", functionOf(binary("inherited_alias")).name)
    }

    @Test
    fun otherSpellingOfTheAlias() {
        assertSame(functionOf(binary("inherited_alias")), functionOf(binary("other_spelling")))
    }

    @Test
    fun spellingOfTheTokenNotInTheAlias() {
        assertEquals("conjunction", functionOf(binary("token_spelling")).name)
    }

    @Test
    fun prefixOperator() {
        val op = assertIs<ElUnaryOperator>(invariant("prefix_not"))
        assertEquals("negation", functionOf(op).name)
        assertTrue(op.call.agent.closedArgs.items.isEmpty())
        assertEquals(BmmOperatorPosition.PREFIX, op.operatorDefinition()?.position)
    }

    @Test
    fun nestedOperatorsTypedBottomUp() {
        val gt = binary("nested")
        assertEquals("greater_than", functionOf(gt).name)
        val times = assertIs<ElBinaryOperator>(gt.leftOperand)
        assertEquals("multiply", functionOf(times).name)
        assertEquals("add", functionOf(assertIs<ElBinaryOperator>(times.leftOperand)).name)
        assertEquals("Integer", times.evalType().typeName)
    }

    @Test
    fun operatorOfAChain() {
        val op = binary("string_operand")
        assertSame(classOf("String").features["less_than"], functionOf(op))
    }

    @Test
    fun literalsTypedByTheModel() {
        val op = binary("literal_left")
        assertSame(classOf("Integer").features["less_than"], functionOf(op))
        assertSame(classOf("Integer"), definingClass(assertIs<ElLiteral>(op.leftOperand).evalType()))
        assertEquals("Real", assertIs<ElLiteral>(binary("real_literal").rightOperand).evalType().typeName)
    }

    @Test
    fun moduloAliasedMod() {
        assertEquals("modulo", functionOf(assertIs<ElBinaryOperator>(binary("modulo").leftOperand)).name)
    }

    @Test
    fun builtinOperators() {
        assertEquals(BmmBuiltinOperators.EQUAL, functionOf(binary("builtin_equal")).name)
        assertEquals(BmmBuiltinOperators.NOT_EQUAL, functionOf(binary("builtin_not_equal")).name)
        val exists = assertIs<ElUnaryOperator>(invariant("builtin_exists"))
        assertEquals(BmmBuiltinOperators.IS_ATTACHED, functionOf(exists).name)
        assertSame(classOf("Boolean"), definingClass(exists.evalType()))
    }

    @Test
    fun matchesIsABooleanOperand() {
        val op = binary("matches_operand")
        assertEquals("implication", functionOf(op).name)
        assertEquals("count", assertIs<ElMatches>(op.rightOperand).operand.name)
    }

    @Test
    fun unboundOperatorsWarnedIfTheOperandTypeIsKnown() {
        assertFalse(binary("no_operator").isResolved)
        assertFalse(binary("unresolved_operand").isResolved)
        assertEquals(
            listOf(
                "no infix operator '<' in type CAR",
                "no feature 'truck' in class EXPR_OPS"
            ),
            warnings
        )
    }

    @Test
    fun everyOtherOperatorBound() {
        val boundInvariants = exprOps.invariants.keys - setOf("no_operator", "unresolved_operand")
        boundInvariants.forEach { it -> assertTrue(allBound(invariant(it)), it) }
    }

    // ---- Helpers ----

    private fun invariant(name: String): ElExpression = exprOps.invariants[name]!!.expression

    private fun binary(name: String): ElBinaryOperator = assertIs<ElBinaryOperator>(invariant(name))

    private fun functionOf(op: ElOperator) = op.call.agent.functionDefinition

    /** The class [name] of the model of `EXPR_OPS` (each model has its own copy of the classes it imports). */
    private fun classOf(name: String): BmmClass = exprOpsModel.classDefinitions[name]!!

    private fun definingClass(type: BmmType): BmmClass = assertIs<BmmModelType>(type).definingClass

    /** True if every operator in [expr] is bound, down its operands. */
    private fun allBound(expr: ElExpression): Boolean = when (expr) {
        is ElBinaryOperator -> expr.isResolved && allBound(expr.leftOperand) && allBound(expr.rightOperand)
        is ElUnaryOperator -> expr.isResolved && allBound(expr.operand)
        else -> true
    }

    companion object {
        private val repository: BmmRepository by lazy {
            val path = File(BmmOperatorBindingTest::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI()).absolutePath
            BmmRepository("exprOps", path).also { it -> it.bmmCompiler.loadRepository() }
        }

        private val exprOpsModel: BmmModel by lazy {
            repository.bmmModels.values.first { it -> it.classDefinitions.containsKey("EXPR_OPS") }
        }

        private val exprOps: BmmClass by lazy { exprOpsModel.classDefinitions["EXPR_OPS"]!! }

        private val warnings: List<String> by lazy {
            repository.items.values.flatMap { it -> it.errorReporter.statuses.values.flatten() }
                .filter { it -> it.level == LogLevel.WARN && it.sourceArtefactPath == "EXPR_OPS" }
                .sortedBy { it -> it.sourceLine }
                .map { it -> it.message }
        }
    }
}
