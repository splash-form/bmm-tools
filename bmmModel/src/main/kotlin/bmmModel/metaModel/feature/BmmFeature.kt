package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmEntity.Companion.ENTITY_CATEGORY_AXIS_DELIMITER
import org.splashform.bmmModel.metaModel.model.BmmFormalElement
import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * Ancestor type of formally referenceable model elements, which all have a signature.
 */
abstract class BmmFeature(name: String, documentation: String, aBmmType: BmmType) :
    BmmFormalElement(name, documentation, aBmmType)
{
    lateinit var scope: BmmClass

    // ------------ Access ------------

    /**
     * String name of pixmap for attribute
     */
    abstract val entityCategory: String

    // ------------ Status Report ------------

    /**
     * True if this feature was synthesised due to generic substitution.
     */
    var isSynthesisedGeneric: Boolean = false
        private set

    /**
     * if this feature is an override, reference to what it overrides.
     */
    var override: BmmFeature? = null

    // ------------ Modification ------------

    /**
     * Set `isSynthesisedGeneric`
     */
    fun setIsSynthesisedGeneric() {
        isSynthesisedGeneric = true
    }

}
