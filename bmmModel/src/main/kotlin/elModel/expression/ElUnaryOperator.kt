package org.splashform.elModel.expression

import org.splashform.bmmModel.feature.BmmOperator
import org.splashform.elModel.ElFunctionCall

/**
 * Expression meta-type for unary operator expressions, i.e. operators with
 * a single operand, such as 'not x' or '-y'.
 */
class ElUnaryOperator(operator: BmmOperator, operand: ElExpression): ElOperator(operator) {

    /**
     * The single operand of this unary operator.
     */
    var operand: ElExpression = operand

    override fun toString(): String {
        val expr = "$operator $operand"
        return if (precedenceOverridden) "($expr)" else expr
    }
}
