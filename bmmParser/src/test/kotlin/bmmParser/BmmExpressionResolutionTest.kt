package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.feature.BmmParameter
import org.splashform.bmmModel.metaModel.feature.BmmResult
import org.splashform.bmmModel.metaModel.feature.BmmSelf
import org.splashform.bmmModel.metaModel.feature.BmmSuper
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmRepository.BmmRepository
import org.splashform.elModel.ElFunctionCall
import org.splashform.elModel.ElPropertyRef
import org.splashform.elModel.ElStaticRef
import org.splashform.elModel.expression.ElBinaryOperator
import org.splashform.elModel.expression.ElExpression
import org.splashform.elModel.expression.ElUnaryOperator
import org.splashform.elModel.expression.ElValueGenerator
import org.splashform.elModel.reference.ElReadonlyVariableRef
import org.splashform.elModel.reference.ElWritableVariableRef
import org.splashform.grammarUtils.LogLevel
import elModel.metaModel.reference.ElForAll
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The resolution of the names in expressions, while they are built (pass 2 of the builder): the
 * invariants and the assertions of the routine of the test class `EXPR_REFS`, one per rule.
 */
class BmmExpressionResolutionTest {

    @Test
    fun unscopedProperty() {
        val ref = assertIs<ElPropertyRef>(unary("unscoped_property").operand)
        assertEquals("car", ref.definition.name)
        assertNull(ref.scoper)
    }

    @Test
    fun functionWithoutBracketsIsACall() {
        val call = assertIs<ElFunctionCall>(left("uniform_access"))
        assertSame(exprRefs.features["car_count"], call.agent.definition)
    }

    @Test
    fun chainResolvedThroughTheTypeOfEachScoper() {
        val model = assertIs<ElPropertyRef>(left("chain"))
        assertEquals("model", model.definition.name)
        val body = assertIs<ElPropertyRef>(model.scoper)
        assertEquals("body", body.definition.name)
        assertEquals("CAR_BODY", body.evalType().typeName)
        val car = assertIs<ElPropertyRef>(body.scoper)
        assertEquals("car", car.definition.name)
        assertNull(car.scoper)
    }

    @Test
    fun functionOfTheContainerClass() {
        val call = assertIs<ElFunctionCall>(unary("container_function").operand)
        assertEquals("is_empty", call.agent.definition.name)
        assertEquals("cars", (call.scoper as ElPropertyRef).definition.name)
    }

    @Test
    fun forAllVariableBoundToTheItemType() {
        val forAll = assertIs<ElForAll>(invariant("for_all_variable"))
        assertEquals("for_all", forAll.agent.definition.name)
        val body = assertIs<ElUnaryOperator>(forAll.agent.closedArgs.items.single().item)
        val ref = assertIs<ElPropertyRef>(body.operand)
        assertEquals("body", ref.definition.name)
        val variable = assertIs<ElReadonlyVariableRef>(ref.scoper)
        assertEquals("c", variable.definition.name)
        assertEquals("CAR", variable.definition.bmmType.typeName)
    }

    @Test
    fun genericParameterSubstitutedInAChain() {
        val units = assertIs<ElPropertyRef>(left("generic_substitution"))
        assertEquals("units", units.definition.name)
        assertEquals("SUPPLIER_A", (units.scoper as ElPropertyRef).evalType().typeName)
    }

    @Test
    fun constant() {
        val ref = assertIs<ElStaticRef>(right("constant_ref"))
        assertEquals("Max_cars", ref.definition.name)
    }

    @Test
    fun lowerCaseSelf() {
        val car = assertIs<ElPropertyRef>(unary("self_ref").operand)
        val self = assertIs<ElReadonlyVariableRef>(car.scoper)
        assertIs<BmmSelf>(self.definition)
    }

    @Test
    fun superHeadingAChainIsTheAncestor() {
        val call = assertIs<ElFunctionCall>(assertIs<ElBinaryOperator>(exprSuper.invariants["super_ref"]!!.expression).leftOperand)
        assertSame(exprRefs.features["car_count"], call.agent.definition)
        val superRef = assertIs<ElReadonlyVariableRef>(call.scoper)
        assertIs<BmmSuper>(superRef.definition)
        assertEquals("EXPR_REFS", superRef.evalType().typeName)
        assertEquals(emptyList(), messages("EXPR_SUPER", LogLevel.ERROR))
    }

    @Test
    fun functionCallWithArguments() {
        val call = assertIs<ElFunctionCall>(invariant("function_args"))
        assertEquals("has_car", call.agent.definition.name)
        assertEquals("car", (call.agent.closedArgs.items.single().item as ElPropertyRef).definition.name)
    }

    @Test
    fun parameterAndResultInRoutineAssertions() {
        val hasCar = exprRefs.features["has_car"] as BmmFunction
        val param = assertIs<ElReadonlyVariableRef>((hasCar.preConditions.single().expression as ElUnaryOperator).operand)
        assertIs<BmmParameter>(param.definition)
        val post = assertIs<ElBinaryOperator>(hasCar.postConditions.single().expression)
        assertIs<BmmResult>(assertIs<ElWritableVariableRef>(post.leftOperand).definition)
        val has = assertIs<ElFunctionCall>(post.rightOperand)
        assertEquals("has", has.agent.definition.name)
        assertIs<BmmParameter>((has.agent.closedArgs.items.single().item as ElReadonlyVariableRef).definition)
    }

    @Test
    fun unresolvedNamesWarnedOnceEach() {
        assertFalse((unary("unknown_name").operand as ElValueGenerator).isResolved)
        val size = assertIs<ElPropertyRef>(left("unknown_in_chain"))
        assertFalse(size.isResolved)
        assertFalse((size.scoper as ElValueGenerator).isResolved)

        assertEquals(
            listOf(
                "'self' is not a feature of class EXPR_REFS; did you mean 'Self'?"
            ),
            warnings
        )
        assertEquals(
            listOf(
                "no feature 'truck' in class EXPR_REFS",
                "no feature 'trunk' in type CAR",
                "function 'has_car' in class EXPR_REFS takes 1 argument(s), not 2"
            ),
            errors
        )
    }

    @Test
    fun everyOtherReferenceResolved() {
        val resolvedInvariants = exprRefs.invariants.keys - setOf("unknown_name", "unknown_in_chain")
        resolvedInvariants.forEach { it -> assertTrue(allResolved(invariant(it)), it) }
    }

    // ---- Helpers ----

    private fun invariant(name: String): ElExpression = exprRefs.invariants[name]!!.expression

    private fun unary(name: String): ElUnaryOperator = assertIs<ElUnaryOperator>(invariant(name))

    private fun left(name: String): ElExpression = assertIs<ElBinaryOperator>(invariant(name)).leftOperand

    private fun right(name: String): ElExpression = assertIs<ElBinaryOperator>(invariant(name)).rightOperand

    /** True if every reference in [expr] is resolved, down its scopers, operands and arguments. */
    private fun allResolved(expr: ElExpression): Boolean = when (expr) {
        is ElBinaryOperator -> allResolved(expr.leftOperand) && allResolved(expr.rightOperand)
        is ElUnaryOperator -> allResolved(expr.operand)
        is ElFunctionCall -> expr.isResolved && (expr.scoper?.let { it -> allResolved(it) } ?: true) &&
            expr.agent.closedArgs.items.all { it -> allResolved(it.item) }
        is ElPropertyRef -> expr.isResolved && (expr.scoper?.let { it -> allResolved(it) } ?: true)
        is ElValueGenerator -> expr.isResolved
        else -> true
    }

    companion object {
        private val repository: BmmRepository by lazy {
            val path = File(BmmExpressionResolutionTest::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI()).absolutePath
            BmmRepository("exprRefs", path).also { it -> it.bmmCompiler.loadRepository() }
        }

        private val exprRefs: BmmClass by lazy {
            repository.bmmModels.values.mapNotNull { it -> it.classDefinitions["EXPR_REFS"] }.first()
        }

        private val exprSuper: BmmClass by lazy {
            repository.bmmModels.values.mapNotNull { it -> it.classDefinitions["EXPR_SUPER"] }.first()
        }

        private val warnings: List<String> by lazy { messages("EXPR_REFS", LogLevel.WARN) }

        private val errors: List<String> by lazy { messages("EXPR_REFS", LogLevel.ERROR) }

        /** The messages of [level] about the class [className], in line order. */
        private fun messages(className: String, level: LogLevel): List<String> =
            repository.items.values.flatMap { it -> it.errorReporter.statuses.values.flatten() }
                .filter { it -> it.level == level && it.sourceArtefactPath == className }
                .sortedBy { it -> it.sourceLine }
                .map { it -> it.message }
    }
}
