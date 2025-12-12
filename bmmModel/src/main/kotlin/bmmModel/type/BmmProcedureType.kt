package bmmModel.metaType

import bmmModel.definitions.BmmBuiltins
import bmmModel.metaType.BmmRoutineType
import bmmModel.type.BmmSignature
import bmmModel.type.BmmTupleType
import bmmModel.type.BmmType
import bmmModel.type.BmmUnitType

class BmmProcedureType(): BmmRoutineType(BmmBuiltins.unitType) {

    /**
     * Make a procedure signature (Unit return type)
     */
    constructor(aArgs: BmmTupleType) : this() {
        argumentTypes = aArgs
    }

    // ------------ Factory ------------

    /**
     * Create a copy of this type object
     */
    override fun createDuplicate(): BmmProcedureType {
        if (argumentTypes == null)
            return BmmProcedureType()
        else
            return BmmProcedureType(argumentTypes!!.createDuplicate())
    }

    companion object {
        const val PROCEDURE_META_TYPE_NAME = "Procedure"
    }

}