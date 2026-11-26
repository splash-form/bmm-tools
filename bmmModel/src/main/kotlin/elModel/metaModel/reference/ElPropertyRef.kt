package org.splashform.elModel

import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * Expression meta-type for references to properties within a class.
 */
class ElPropertyRef(name: String): ElFeatureRef(name) {

    /**
     * The BMM property definition this expression refers to: a `BmmProperty`, or a
     * `BmmAbstractProperty` (a property signature, effected in descendants by a property or by a
     * function of no arguments).
     */
    lateinit var definition: BmmFeature

    // ------------ Status Report ------------

    override val isWritable: Boolean
        get() = true

    override val isResolved: Boolean
        get() = ::definition.isInitialized

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the property definition.
     */
    override fun evalType(): BmmType = narrowedType ?: definition.bmmType
}
