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
     * The function call that this operator expression is equivalent to.
     */
    lateinit var call: ElFunctionCall

    // ------------ Access ------------

    /**
     * The operator definition from the model.
     */
    fun operatorDefinition(): BmmOperator? = call.agent.functionDefinition?.operatorDefinition

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the equivalent call.
     */
    override fun evalType(): BmmType = call.evalType()
}
