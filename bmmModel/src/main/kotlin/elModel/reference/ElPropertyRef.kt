package org.splashform.elModel

import org.splashform.bmmModel.feature.BmmProperty
import org.splashform.bmmModel.feature.BmmStatic
import org.splashform.bmmModel.type.BmmType

/**
 * Expression meta-type for references to properties within a class.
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
