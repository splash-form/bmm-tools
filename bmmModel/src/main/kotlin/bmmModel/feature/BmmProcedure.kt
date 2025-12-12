package bmmModel.feature

import bmmModel.metaType.BmmProcedureType
import bmmModel.metaType.BmmRoutineType
import bmmModel.type.BmmTupleType

/**
 * Meta-type representing a procedure definition.
 *
 * Converted from Eiffel BMM_PROCEDURE class.
 */
class BmmProcedure(
    name: String,
    documentation: String
) : BmmRoutine(name, documentation) {


    /**
     * Signature of this model element.
     */
    override val signature: BmmRoutineType
        get() {
            if (parameters.isNotEmpty())
                return BmmProcedureType(BmmTupleType(parameters.map { it.bmmType }.toMutableList()))
            else
                return BmmProcedureType()
        }

}
