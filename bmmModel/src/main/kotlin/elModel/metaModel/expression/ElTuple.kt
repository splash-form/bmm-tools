package org.splashform.elModel.expression

import org.splashform.bmmModel.metaModel.type.BmmTupleType
import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * Expression meta-type for tuple instances, i.e. anonymous compound values
 * consisting of named or positional items.
 */
class ElTuple(items: List<ElTupleItem>): ElExpression() {

    /**
     * The items of this tuple.
     */
    val items: List<ElTupleItem> = items

    /**
     * The tuple type.
     */
    lateinit var type: BmmTupleType

    // ------------ Access ------------

    /**
     * Effective type of this expression, which is the tuple type.
     */
    override fun evalType(): BmmType = type

    override fun toString(): String {
        return items.joinToString(separator = ", ") {it -> it.toString()}
    }
}
