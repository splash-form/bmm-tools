package elModel.expression

import bmmModel.type.BmmSimpleType

/**
 * Abstract expression meta-type for predicates, i.e. expressions that test
 * a property of a value generator and return a Boolean result.
 *
 * Converted from EL_PREDICATE class.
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
    abstract override fun evalType(): BmmSimpleType
}
