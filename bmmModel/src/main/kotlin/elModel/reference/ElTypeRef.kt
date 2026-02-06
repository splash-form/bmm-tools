package elModel.reference

import bmmModel.type.BmmType
import elModel.expression.ElValueGenerator

/**
 * Expression meta-type for references to types, used where a type itself
 * is the value in an expression, e.g. in a type test.
 *
 * Converted from EL_TYPE_REF class.
 */
class ElTypeRef(type: BmmType): ElValueGenerator() {

    /**
     * The type being referenced.
     */
    val type: BmmType = type

    // ------------ Status Report ------------

    /**
     * True if the referenced type is mutable.
     */
    var isMutable: Boolean = false

    override val isWritable: Boolean
        get() = false

    // ------------ Access ------------

    /**
     * Effective type of this expression.
     */
    override fun evalType(): BmmType = type
}
