package org.splashform.bmmModel.metaModel.type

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

    // ------------ Identification ------------

    override val typeBaseName: String = "Function"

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

}