package org.splashform.bmmCompiler

import elModel.ElDefinitions
import org.splashform.bmmModel.definitions.BasicDefinitions
import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.feature.BmmOperator
import org.splashform.bmmModel.metaModel.feature.BmmOperatorPosition
import org.splashform.bmmModel.metaModel.feature.BmmParameter
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * The operators valid on objects of any type, for those a model does not define (openEHR's `Any`
 * is empty; splashlang's aliases `=` only): `=` and `≠`, and the prefix `∃` (void test, `∃x`),
 * functions of `Any` returning the model's `Boolean`. An operator is bound to one of these only if
 * the type of its operand has no function of its own aliased by it.
 */
class BmmBuiltinOperators(modelClass: (String) -> BmmClass?) {

    /**
     * The built-in function aliased by the operator spelt [symbol] (any spelling of its token)
     * with [arity] parameters, if any.
     */
    fun function(symbol: String, arity: Int): BmmFunction? =
        ElDefinitions.operatorSpellings(symbol).firstNotNullOfOrNull { it -> index[Pair(it, arity)] }

    /**
     * The model's `Boolean` type (or the [BmmBuiltins] placeholder, if the model has none): the
     * type of the built-in operators, and of predicates (`x matches {…}`).
     */
    val booleanType: BmmType = modelClass(BmmBuiltins.BOOLEAN_TYPE_NAME)?.type ?: BmmBuiltins.booleanType

    // ---- Implementation ----

    val anyClass: BmmClass
    val anyType: BmmType

    /**
     * The built-in functions by alias and number of parameters, of the model's `Boolean` and
     * `Any` types ([modelClass]), or of the [BmmBuiltins] placeholders if the model has none.
     */
    private val index: Map<Pair<String, Int>, BmmFunction>

    init {
        anyClass = modelClass(BasicDefinitions.ANY_TYPE_NAME) ?: BmmBuiltins.anyClass
        anyType = anyClass.type

        index = listOf(
            builtin(EQUAL, ElDefinitions.SYM_EQUAL, booleanType, anyClass, BmmParameter(OTHER, anyType)),
            builtin(NOT_EQUAL, ElDefinitions.SYM_NOT_EQUAL, booleanType, anyClass, BmmParameter(OTHER, anyType)),
            builtin(IS_ATTACHED, ElDefinitions.SYM_THERE_EXISTS_SYMBOL, booleanType, anyClass)
        ).associateBy { it -> Pair(it.operatorDefinition!!.symbols.single(), it.parameters.size) }
    }

    private fun builtin(name: String, symbol: String, resultType: BmmType, scope: BmmClass, vararg params: BmmParameter): BmmFunction {
        val function = BmmFunction(name, "Built-in operator $symbol", resultType, false)
        params.forEach { it -> function.addParameter(it) }
        function.scope = scope
        function.operatorDefinition = BmmOperator(listOf(symbol)).also { it ->
            it.position = if (params.isEmpty()) BmmOperatorPosition.PREFIX else BmmOperatorPosition.INFIX
        }
        return function
    }

    companion object {
        const val EQUAL = "equal"
        const val NOT_EQUAL = "not_equal"
        const val IS_ATTACHED = "is_attached"
        private const val OTHER = "other"
    }
}
