package bmmModel.statement

/**
 * A block of statement items, representing a compound statement or routine body.
 *
 * Converted from BMM_STATEMENT_BLOCK class.
 */
class BmmStatementBlock : BmmStatementItem() {

    // ------------ Access ------------

    /**
     * The set of statement items in this block.
     */
    val items: MutableList<BmmStatementItem> = mutableListOf()
}