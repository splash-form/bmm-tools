package org.splashform.bmmModel.type

import org.splashform.definitions.BmmBuiltins
import org.splashform.bmmModel.type.BmmTupleType

/**
 * BMM meta-type of a procedure declaration.
 */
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