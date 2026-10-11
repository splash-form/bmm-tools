package org.splashform.bmmModel.metaModel.feature

/**
 * Meta-type representing an operator.
 */
class BmmOperator(symbols: List<String>) {

    // ------------ Access ------------

    /**
     * Symbol(s) used to represent this operator, e.g. "+" for addition etc.
     */
    var symbols: List<String> = symbols

    /**
     * Position of operator: infix or prefix.
     */
    var position: BmmOperatorPosition = BmmOperatorPosition.INFIX

    /**
     * Output the symbols as a list.
     */
    override fun toString(): String {
        return symbols.joinToString(", ")
    }
}
