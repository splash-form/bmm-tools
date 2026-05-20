package bmmModel.metaType

import bmmModel.feature.BmmFeature
import bmmModel.metaType.BmmProcedureType
import bmmModel.type.BmmSignature
import bmmModel.type.BmmTupleType
import bmmModel.type.BmmType

/**
 * BMM meta-type of a function declaration.
 */
class BmmFunctionType(resultType: BmmType): BmmRoutineType(resultType) {

    /**
     * Make a procedure signature (Unit return type)
     */
    constructor(aArgs: BmmTupleType, resultType: BmmType) : this(resultType) {
        argumentTypes = aArgs
    }

    // ------------ Factory ------------

    /**
     * Create a copy of this type object
     */
    override fun createDuplicate(): BmmFunctionType {
        if (argumentTypes == null)
            return BmmFunctionType(resultType.createDuplicate())
        else
            return BmmFunctionType(argumentTypes!!.createDuplicate(), resultType.createDuplicate())
    }

    companion object {
        const val FUNCTION_META_TYPE_NAME = "Function"
    }

}