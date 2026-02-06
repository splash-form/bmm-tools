package bmmModel.statement

/**
 * Statement type representing a table of conditional actions, where each
 * item pairs a Boolean condition with a statement to execute.
 *
 * Converted from BMM_ACTION_TABLE class.
 */
class BmmActionTable : BmmStatement() {

    // ------------ Access ------------

    /**
     * The set of conditional action items in this table.
     */
    val items: MutableList<BmmConditionalAction> = mutableListOf()

    /**
     * Else branch if needed
     */
    var elseStatement: BmmStatementItem? = null

}
