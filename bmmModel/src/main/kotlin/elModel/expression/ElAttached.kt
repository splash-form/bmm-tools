package org.splashform.elModel.expression

import org.splashform.bmmModel.type.BmmSimpleType

/**
 * Expression meta-type for the 'attached' predicate, which tests whether
 * a value generator is attached (non-void) at runtime.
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
