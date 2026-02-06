package elModel.expression

import elModel.ElFunctionCall

/**
 * Expression meta-type for binary operator expressions, i.e. operators with
 * two operands, such as 'x + y' or 'a and b'.
 *
 * Converted from EL_BINARY_OPERATOR class.
 */
class ElBinaryOperator(leftOperand: ElExpression, rightOperand: ElExpression, call: ElFunctionCall): ElOperator() {

    /**
     * The left operand of this binary operator.
     */
    val leftOperand: ElExpression = leftOperand

    /**
     * The right operand of this binary operator.
     */
    val rightOperand: ElExpression = rightOperand

    /**
     * The equivalent function call.
     */
    override val call: ElFunctionCall = call
}
