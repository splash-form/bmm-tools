package bmmModel.feature

import bmmModel.model.BmmFormalElement
import bmmModel.type.BmmType

/**
 * Ancestor type of formally referenceable model elements, which all have a signature.
 *
 * Converted from Eiffel BMM_FEATURE class.
 */
abstract class BmmFeature(name: String, documentation: String, aBmmType: BmmType) :
    BmmFormalElement(name, documentation, aBmmType)
{
    // Scope is commented out in the Eiffel source
    // var scope: BmmClass? = null

    // ------------ Modification ------------

    /**
     * Set `isSynthesisedGeneric`
     */
    fun setIsSynthesisedGeneric() {
        isSynthesisedGeneric = true
    }

    /**
     * True if this property was synthesised due to generic substitution
     */
    var isSynthesisedGeneric: Boolean = false
        private set

}
