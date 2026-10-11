package org.splashform.bmmModel.metaModel.statement

/**
 * A block of statement items, representing a compound statement or routine body.
 */
class BmmStatementBlock : BmmStatementItem() {

    // ------------ Access ------------

    /**
     * The set of statement items in this block.
     */
    val items: MutableList<BmmStatementItem> = mutableListOf()
}