package elModel

import bmmModel.feature.BmmStatic
import bmmModel.type.BmmType

/**
 * Expression meta-type for references to static members (constants) within
 * a class.
 *
 * Converted from EL_STATIC_REF class.
 */
class ElStaticRef(name: String): ElFeatureRef(name) {

    /**
     * The BMM static member definition this expression refers to.
     */
    lateinit var definition: BmmStatic

    // ------------ Status Report ------------

    override val isWritable: Boolean
        get() = false

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the static definition.
     */
    override fun evalType(): BmmType = definition.bmmType
}
