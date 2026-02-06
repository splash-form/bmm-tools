package elModel.expression

import bmmModel.type.BmmSimpleType

/**
 * Expression meta-type for the 'attached' predicate, which tests whether
 * a value generator is attached (non-void) at runtime.
 *
 * Converted from EL_ATTACHED class.
 */
class ElAttached(operand: ElValueGenerator) : ElPredicate(operand) {

    // ------------ Access ------------

    /**
     * Effective type of this expression.
     * Note: requires a Boolean BmmSimpleType from the model context.
     */
    override fun evalType(): BmmSimpleType {
        throw UnsupportedOperationException("Requires Boolean type from model context")
    }
}
