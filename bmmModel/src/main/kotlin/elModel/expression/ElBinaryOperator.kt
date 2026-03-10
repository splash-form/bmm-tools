package elModel.expression

import bmmModel.feature.BmmOperator
import elModel.ElFunctionCall

/**
 * Expression meta-type for binary operator expressions, i.e. operators with
 * two operands, such as 'x + y' or 'a and b'.
 */
class ElBinaryOperator(operator: BmmOperator, leftOperand: ElExpression, rightOperand: ElExpression): ElOperator(operator) {

    /**
     * The left operand of this binary operator.
     */
    var leftOperand: ElExpression = leftOperand

    /**
     * The right operand of this binary operator.
     */
    var rightOperand: ElExpression = rightOperand

    override fun toString(): String {
        val expr = "$leftOperand $operator $rightOperand"
        return if (precedenceOverridden) "($expr)" else expr
    }
}
