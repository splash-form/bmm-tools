package org.splashform.elModel.expression

import org.splashform.bmmModel.metaModel.type.BmmSimpleType
import org.splashform.bmmModel.definitions.BmmBuiltins

/**
 * Abstract expression meta-type for predicates, i.e. expressions that test
 * a property of a value generator and return a Boolean result.
 */
abstract class ElPredicate(operand: ElValueGenerator): ElSimple() {

    /**
     * The value generator being tested.
     */
    val operand: ElValueGenerator = operand

    // ------------ Access ------------

    /**
     * Effective type of this expression, which is always Boolean (a BmmSimpleType).
     */
    override fun evalType(): BmmSimpleType {
        return BmmBuiltins.booleanType
    }
}
