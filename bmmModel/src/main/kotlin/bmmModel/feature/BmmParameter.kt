package bmmModel.feature

/**
 * Parameter referenceable within the scope of a routine.
 *
 * Converted from Eiffel BMM_PARAMETER class.
 */
class BmmParameter(name: String) : BmmVariable(name) {

    // ------------ Access ------------

    /**
     * Direction of the parameter (in, out, inout).
     */
    var direction: BmmParameterDirection = BmmParameterDirection.IN
}
