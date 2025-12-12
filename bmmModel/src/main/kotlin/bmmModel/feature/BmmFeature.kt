package bmmModel.feature

import bmmModel.model.BmmFormalElement

/**
 * Ancestor type of formally referenceable model elements, which all have a signature.
 *
 * Converted from Eiffel BMM_FEATURE class.
 */
abstract class BmmFeature(
    name: String,
    documentation: String
) : BmmFormalElement(name, documentation)
{
    // Scope is commented out in the Eiffel source
    // var scope: BmmClass? = null
}
