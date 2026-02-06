package bmmModel.statement

import elModel.expression.ElBooleanExpression

/**
 * An item in an action table, consisting of a Boolean condition and a
 * corresponding statement item to execute when the condition holds.
 *
 * Converted from BMM_CONDITIONAL_ACTION class.
 */
class BmmConditionalAction {

    // ------------ Access ------------

    /**
     * The Boolean condition that guards execution of the statement.
     */
    lateinit var condition: ElBooleanExpression

    /**
     * The statement item to execute when the condition is true.
     */
    lateinit var statement: BmmStatementItem
}
