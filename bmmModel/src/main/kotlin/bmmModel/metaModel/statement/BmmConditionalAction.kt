package org.splashform.bmmModel.metaModel.statement

import org.splashform.elModel.expression.ElBooleanExpression

/**
 * An item in an action table, consisting of a Boolean condition and a
 * corresponding statement item to execute when the condition holds.
 */
class BmmConditionalAction {

    // ------------ Access ------------

    /**
     * The Boolean condition that guards execution of the statement.
     */
    lateinit var condition: ElBooleanExpression

    /**
     * The statement item to execute when the condition is true.
     * TODO: This could be something more limited, and this class could be made generic
     */
    lateinit var statement: BmmStatementItem

}
