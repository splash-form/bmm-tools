package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.metaModel.type.BmmContainerType
import org.splashform.bmmModel.metaModel.type.BmmModelType
import org.splashform.bmmModel.metaModel.value.BmmArrayValue
import org.splashform.bmmModel.metaModel.value.BmmContainerValue
import org.splashform.bmmModel.metaModel.value.BmmListValue
import org.splashform.bmmModel.metaModel.value.BmmSetValue
import org.splashform.bmmRepository.BmmRepository
import org.splashform.elModel.ElFunctionCall
import org.splashform.elModel.expression.ElBinaryOperator
import org.splashform.elModel.expression.ElExpression
import org.splashform.elModel.expression.ElLiteral
import org.splashform.elModel.expression.ElUnaryOperator
import org.splashform.grammarUtils.LogLevel
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * Container literals in expressions: of the kind of their syntax (set, list, array), typed by the
 * model's container class of that kind over the type of their items, and the scopers of calls of
 * the features of that class (`{"a", "b"}.has (x)`): the test class `EXPR_LITERALS`.
 */
class BmmContainerLiteralTest {

    @Test
    fun setLiteralIsASetOfItsItemType() {
        val literal = literalScoperOf(invariant("set_has"))
        assertIs<BmmSetValue>(literal.value)
        assertContainerType(literal, "Set", "String")
        assertEquals("{\"=\", \"<\", \">\"}", literal.value.toString())
    }

    @Test
    fun listAndArrayLiterals() {
        val list = literalScoperOf(invariant("list_has"))
        assertIs<BmmListValue>(list.value)
        assertContainerType(list, "List", "String")

        val array = literalScoperOf(invariant("array_has"))
        assertIs<BmmArrayValue>(array.value)
        assertContainerType(array, "Array", "Integer")
    }

    @Test
    fun callsOnLiteralsResolveToTheContainerFeatures() {
        listOf("set_has", "list_has", "array_has").forEach { it ->
            val call = assertIs<ElFunctionCall>(invariant(it), it)
            assertEquals("has", call.agent.functionDefinition?.name, it)
            assertEquals("Boolean", call.evalType().typeName, it)
        }
        val notEmpty = assertIs<ElUnaryOperator>(invariant("set_not_empty"))
        assertEquals("is_empty", assertIs<ElFunctionCall>(notEmpty.operand).agent.functionDefinition?.name)
    }

    @Test
    fun literalInAPostcondition() {
        val function = assertIs<BmmFunction>(exprLiterals.features["valid_value"])
        val equality = assertIs<ElBinaryOperator>(function.postConditions.single().expression)
        assertTrue(equality.isResolved)
        val call = assertIs<ElFunctionCall>(equality.rightOperand)
        assertEquals("has", call.agent.functionDefinition?.name)
        assertEquals(6, (literalScoperOf(call).value as BmmContainerValue).value.size)
    }

    @Test
    fun onlyTheWrongItemTypeIsReported() {
        assertEquals(listOf("argument 1 of 'has' is of type Integer, which does not conform to String"), statuses(LogLevel.WARN))
        assertEquals(emptyList(), statuses(LogLevel.ERROR))
    }

    // ---- Helpers ----

    private fun invariant(name: String): ElExpression = exprLiterals.invariants[name]!!.expression

    /** The literal that scopes the call [expr]. */
    private fun literalScoperOf(expr: ElExpression): ElLiteral = assertIs<ElLiteral>(assertIs<ElFunctionCall>(expr).scoper)

    /** [literal] is of the model's class [className] (not a placeholder), over the model's [itemTypeName]. */
    private fun assertContainerType(literal: ElLiteral, className: String, itemTypeName: String) {
        val type = assertIs<BmmContainerType>(literal.evalType())
        assertSame(classOf(className), type.containerClass)
        assertEquals("$className<$itemTypeName>", type.typeName)
        assertSame(classOf(itemTypeName), assertIs<BmmModelType>(type.itemType).definingClass)
    }

    /** The class [name] of the model of `EXPR_LITERALS`. */
    private fun classOf(name: String): BmmClass = exprLiteralsModel.classDefinitions[name]!!

    companion object {
        private val repository: BmmRepository by lazy {
            val path = File(BmmContainerLiteralTest::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI()).absolutePath
            BmmRepository("exprLiterals", path).also { it -> it.bmmCompiler.loadRepository() }
        }

        private val exprLiteralsModel: BmmModel by lazy {
            repository.bmmModels.values.first { it -> it.classDefinitions.containsKey("EXPR_LITERALS") }
        }

        private val exprLiterals: BmmClass by lazy { exprLiteralsModel.classDefinitions["EXPR_LITERALS"]!! }

        /** The messages of [level] on `EXPR_LITERALS`, once each, in source order. */
        private fun statuses(level: LogLevel): List<String> =
            repository.items.values.flatMap { it -> it.errorReporter.statuses.values.flatten() }
                .filter { it -> it.level == level && it.sourceArtefactPath == "EXPR_LITERALS" }
                .sortedBy { it -> it.sourceLine }
                .map { it -> it.message }
                .distinct()
    }
}
