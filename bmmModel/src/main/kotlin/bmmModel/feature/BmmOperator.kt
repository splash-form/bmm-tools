package bmmModel.feature

/**
 * Meta-type representing an operator.
 *
 * Converted from Eiffel BMM_OPERATOR class.
 */
class BmmOperator {

    // ------------ Initialisation ------------

    constructor() {
        name = "unknown"
        symbols = mutableListOf()
    }

    // ------------ Access ------------

    /**
     * Name of the operator, e.g. "addition".
     */
    var name: String

    /**
     * Symbol(s) used to represent this operator, e.g. "+" for addition etc.
     */
    var symbols: MutableList<String>

    /**
     * Position infix or prefix.
     */
    var position: BmmOperatorPosition = BmmOperatorPosition.INFIX
}
