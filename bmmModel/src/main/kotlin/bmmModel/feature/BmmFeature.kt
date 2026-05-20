package bmmModel.feature

import bmmModel.model.BmmFormalElement
import bmmModel.type.BmmType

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

    // ------------ Modification ------------

    /**
     * Set `isSynthesisedGeneric`
     */
    fun setIsSynthesisedGeneric() {
        isSynthesisedGeneric = true
    }

}
