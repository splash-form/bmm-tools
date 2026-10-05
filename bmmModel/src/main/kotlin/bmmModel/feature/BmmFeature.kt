package org.splashform.bmmModel.feature

import org.splashform.bmmModel.model.BmmFormalElement
import org.splashform.bmmModel.type.BmmType
import org.splashform.elModel.expression.ElValueGenerator

/**
 * Ancestor type of formally referenceable model elements, which all have a signature.
 */
abstract class BmmFeature(name: String, documentation: String, aBmmType: BmmType) :
    BmmFormalElement(name, documentation, aBmmType)
{
    // var scope: BmmClass? = null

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
