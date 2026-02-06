package elModel.expression

/**
 * Expression meta-type for Boolean-constrained expressions, i.e. expressions
 * whose base expression must evaluate to a Boolean type.
 *
 * Converted from EL_BOOLEAN_EXPRESSION class.
 */
class ElBooleanExpression(
    baseExpression: ElExpression
) : ElConstrained(baseExpression) {

    init {
        require(baseExpression.isBoolean()) { "Inv_base_expression_is_boolean" }
    }
}
