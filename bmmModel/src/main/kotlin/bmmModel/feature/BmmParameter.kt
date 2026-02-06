package bmmModel.feature

import bmmModel.type.BmmType

/**
 * Parameter referenceable within the scope of a routine.
 *
 * Converted from Eiffel BMM_PARAMETER class.
 */
class BmmParameter(name: String, aBmmType: BmmType) : BmmReadonlyVariable(name, aBmmType) {

    // ------------ Access ------------

    /**
     * Direction of the parameter (in, out, inout).
     */
    var direction: BmmParameterDirection = BmmParameterDirection.IN
}
