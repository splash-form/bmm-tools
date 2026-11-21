package org.splashform.elModel.expression

import org.splashform.bmmModel.metaModel.feature.BmmOperator
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.elModel.ElFunctionCall

/**
 * Abstract expression meta-type for operator expressions. An operator is
 * syntactic sugar for a function call, with a symbol and precedence.
 */
abstract class ElOperator(operator: BmmOperator) : ElExpression() {

    // ------------ Access ------------

    /**
     * True if the natural precedence of this operator has been overridden
     * by parentheses or other means.
     */
    var precedenceOverridden: Boolean = false

    /**
     * The operator, e.g. "+", "and", etc.
     */
    var operator: BmmOperator = operator

    /**
     * The function call that this operator expression is equivalent to: a call of the function
     * of the type of the left operand (the only one, of a prefix operator) aliased by the
     * operator, with the other operands as its arguments. The left operand, its target, is held
     * by the operator. Not set if the operator is not resolved.
     */
    lateinit var call: ElFunctionCall

    // ------------ Status Report ------------

    /**
     * True if the operator is bound to a function.
     */
    val isResolved: Boolean
        get() = ::call.isInitialized && call.isResolved

    // ------------ Access ------------

    /**
     * The operator definition from the model, if resolved.
     */
    fun operatorDefinition(): BmmOperator? = if (isResolved) call.agent.functionDefinition.operatorDefinition else null

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the equivalent call.
     */
    override fun evalType(): BmmType = call.evalType()
}
