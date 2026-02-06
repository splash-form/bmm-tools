package elModel.expression

import bmmModel.type.BmmTupleType
import bmmModel.type.BmmType

/**
 * Expression meta-type for tuple instances, i.e. anonymous compound values
 * consisting of named or positional items.
 *
 * Converted from EL_TUPLE class.
 */
class ElTuple(items: List<ElTupleItem>? = null, type: BmmTupleType): ElExpression() {

    /**
     * The items of this tuple.
     */
    val items: List<ElTupleItem>? = items

    /**
     * The tuple type.
     */
    val type: BmmTupleType = type

    // ------------ Access ------------

    /**
     * Effective type of this expression, which is the tuple type.
     */
    override fun evalType(): BmmType = type
}
