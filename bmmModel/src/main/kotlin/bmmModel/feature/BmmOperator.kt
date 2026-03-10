package bmmModel.feature

/**
 * Meta-type representing an operator.
 *
 * Converted from Eiffel BMM_OPERATOR class.
 */
class BmmOperator(symbols: List<String>) {

    // ------------ Access ------------

    /**
     * Symbol(s) used to represent this operator, e.g. "+" for addition etc.
     */
    var symbols: List<String> = symbols

    /**
     * Position infix or prefix.
     */
    var position: BmmOperatorPosition = BmmOperatorPosition.INFIX

    override fun toString(): String {
        return symbols.joinToString(", ")
    }
}
