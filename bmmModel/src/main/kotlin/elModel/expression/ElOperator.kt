package elModel.expression

import bmmModel.feature.BmmOperator
import bmmModel.type.BmmType
import elModel.ElFunctionCall

/**
 * Abstract expression meta-type for operator expressions. An operator is
 * syntactic sugar for a function call, with a symbol and precedence.
 *
 * Converted from EL_OPERATOR class.
 */
abstract class ElOperator : ElExpression() {

    // ------------ Access ------------

    /**
     * True if the natural precedence of this operator has been overridden
     * by parentheses or other means. Void if not set.
     */
    var precedenceOverridden: Boolean? = null

    /**
     * The operator symbol, e.g. "+", "and", etc.
     */
    var symbol: String? = null

    /**
     * The function call that this operator expression is equivalent to.
     */
    abstract val call: ElFunctionCall

    // ------------ Access ------------

    /**
     * The operator definition from the model.
     */
    fun operatorDefinition(): BmmOperator? = call.agent.functionDefinition?.operatorDefinition

    /**
     * The equivalent function call for this operator expression.
     */
    fun equivalentCall(): ElFunctionCall = call

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the equivalent call.
     */
    override fun evalType(): BmmType = call.evalType()
}
