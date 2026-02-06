package bmmModel.statement

import elModel.expression.ElBooleanExpression

/**
 * Statement type representing a Boolean assertion, optionally tagged with
 * a label for identification.
 *
 * Converted from BMM_ASSERTION class.
 */
class BmmAssertion : BmmSimpleStatement() {

    // ------------ Access ------------

    /**
     * The Boolean expression to be asserted.
     */
    lateinit var expression: ElBooleanExpression

    /**
     * Optional tag identifying this assertion.
     */
    var tag: String? = null
}