package elModel.expression

import elModel.ElFunctionCall

/**
 * Expression meta-type for binary operator expressions, i.e. operators with
 * two operands, such as 'x + y' or 'a and b'.
 *
 * Converted from EL_BINARY_OPERATOR class.
 */
class ElBinaryOperator(
    /**
     * The left operand of this binary operator.
     */
    val leftOperand: ElExpression,

    /**
     * The right operand of this binary operator.
     */
    val rightOperand: ElExpression,

    /**
     * The equivalent function call.
     */
    override val call: ElFunctionCall
) : ElOperator()
