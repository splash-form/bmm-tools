package elModel.expression

import elModel.ElFunctionCall

/**
 * Expression meta-type for unary operator expressions, i.e. operators with
 * a single operand, such as 'not x' or '-y'.
 *
 * Converted from EL_UNARY_OPERATOR class.
 */
class ElUnaryOperator(
    /**
     * The single operand of this unary operator.
     */
    val operand: ElExpression,

    /**
     * The equivalent function call.
     */
    override val call: ElFunctionCall
) : ElOperator()
