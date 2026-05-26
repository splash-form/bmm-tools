package org.splashform.elModel.expression

/**
 * A single item within a tuple expression, consisting of an optional name
 * and an optional expression value.
 */
class ElTupleItem(item: ElExpression) {

    constructor(item: ElExpression, name: String) : this(item) {
        this.name = name
    }

    /**
     * The expression value of this tuple item.
     */
    val item: ElExpression = item

    /**
     * Optional name of this tuple item, used for named tuple arguments.
     */
    var name: String = ""

    override fun toString(): String {
        val resultSb = StringBuilder()
        resultSb.append(if (!name.isEmpty()) "$name: " else "")
        resultSb.append(item.toString())
        return resultSb.toString()
    }
}
