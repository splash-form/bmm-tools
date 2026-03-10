package elModel

import bmmModel.feature.BmmProperty
import bmmModel.feature.BmmStatic
import bmmModel.type.BmmType

/**
 * Expression meta-type for references to properties within a class.
 *
 * Converted from EL_PROPERTY_REF class.
 */
class ElPropertyRef(name: String): ElFeatureRef(name) {

    /**
     * The BMM property definition this expression refers to.
     */
    lateinit var definition: BmmProperty

    // ------------ Status Report ------------

    override val isWritable: Boolean
        get() = true

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the property definition.
     */
    override fun evalType(): BmmType = definition.bmmType
}
