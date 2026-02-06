package elModel

import bmmModel.feature.BmmProperty
import bmmModel.type.BmmType

/**
 * Expression meta-type for references to properties within a class.
 *
 * Converted from EL_PROPERTY_REF class.
 */
class ElPropertyRef(
    /**
     * The BMM property definition this expression refers to.
     */
    val definition: BmmProperty
) : ElFeatureRef() {

    // ------------ Status Report ------------

    override val isWritable: Boolean
        get() = true

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the property definition.
     */
    override fun evalType(): BmmType = definition.bmmType
}
