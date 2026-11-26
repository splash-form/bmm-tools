package org.splashform.elModel

import org.splashform.bmmModel.metaModel.feature.BmmStatic
import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * Expression meta-type for references to static members (constants) within
 * a class.
 */
class ElStaticRef(name: String): ElFeatureRef(name) {

    /**
     * The BMM static member definition this expression refers to.
     */
    lateinit var definition: BmmStatic

    // ------------ Status Report ------------

    override val isWritable: Boolean
        get() = false

    override val isResolved: Boolean
        get() = ::definition.isInitialized

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the static definition.
     */
    override fun evalType(): BmmType = narrowedType ?: definition.bmmType
}
