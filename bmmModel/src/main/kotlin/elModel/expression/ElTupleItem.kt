package elModel.expression

/**
 * A single item within a tuple expression, consisting of an optional name
 * and an optional expression value.
 *
 * Converted from EL_TUPLE_ITEM class.
 */
class ElTupleItem(
    /**
     * The expression value of this tuple item.
     */
    val item: ElExpression? = null,

    /**
     * Optional name of this tuple item, used for named tuple arguments.
     */
    val name: String? = null
)
