package org.splashform.bmmModel.metaModel.type

import org.splashform.bmmModel.definitions.BmmBuiltins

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

    // ------------ Identification ------------

    override val typeBaseName: String = "Procedure"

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

}