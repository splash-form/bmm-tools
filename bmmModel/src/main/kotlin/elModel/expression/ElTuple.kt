package elModel.expression

import bmmModel.type.BmmTupleType
import bmmModel.type.BmmType

/**
 * Expression meta-type for tuple instances, i.e. anonymous compound values
 * consisting of named or positional items.
 *
 * Converted from EL_TUPLE class.
 */
class ElTuple(
    /**
     * The items of this tuple.
     */
    val items: List<ElTupleItem>? = null,

    /**
     * The tuple type.
     */
    val type: BmmTupleType
) : ElExpression() {

    // ------------ Access ------------

    /**
     * Effective type of this expression, which is the tuple type.
     */
    override fun evalType(): BmmType = type
}
