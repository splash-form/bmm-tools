package elModel.expression

import elModel.ElFunctionCall

/**
 * Expression meta-type for unary operator expressions, i.e. operators with
 * a single operand, such as 'not x' or '-y'.
 *
 * Converted from EL_UNARY_OPERATOR class.
 */
class ElUnaryOperator(operand: ElExpression, call: ElFunctionCall): ElOperator() {

    /**
     * The single operand of this unary operator.
     */
    val operand: ElExpression = operand

    /**
     * The equivalent function call.
     */
    override val call: ElFunctionCall = call
}
