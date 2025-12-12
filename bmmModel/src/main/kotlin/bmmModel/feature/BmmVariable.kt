package bmmModel.feature

import bmmModel.model.BmmFormalElement
import bmmModel.type.BmmPropertySignature
import bmmModel.type.BmmSignature

/**
 * Abstract form of a variable within the scope of a routine.
 *
 * Converted from Eiffel BMM_VARIABLE class.
 */
abstract class BmmVariable(name: String): BmmFormalElement(name, "") {

    // ------------ Access ------------

    // Scope is commented out in the Eiffel source
    // var scope: BmmRoutine? = null

    override val signature: BmmSignature
        get() = BmmPropertySignature(bmmType)
}
