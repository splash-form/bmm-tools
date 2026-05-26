package org.splashform.bmmModel.type

import org.splashform.definitions.BmmDefinitions
import org.splashform.bmmModel.type.BmmSignature
import org.splashform.bmmModel.type.BmmTupleType
import org.splashform.bmmModel.type.BmmType


/**
 * BMM meta-type parent of a meta-types for routines.
 */
abstract class BmmRoutineType(resultType: BmmType): BmmSignature(resultType) {

    /**
     * secondary constructor
     */
    constructor(argTypes: BmmTupleType, resultType: BmmType): this(resultType) {
        argumentTypes = argTypes
    }

    // ------------ Identification ------------

    /**
     * Output a type of the form '(T1, T2, ...):  R'
     */
    override val typeName: String
        get() = buildString {
            append(BmmDefinitions.FUNCTION_LEFT_DELIM)
            if (argumentTypes != null)
                append(argumentTypes!!.itemTypes.joinToString (", ") { bmmType -> bmmType.typeSignature })

            append(BmmDefinitions.FUNCTION_RIGHT_DELIM)

            // Result part
            append(BmmDefinitions.LAMBDA_ARROW)

            append(resultType.typeName)
        }

    // ------------ Access ------------

    /**
     * Types in the tuple type (argument types)
     */
    var argumentTypes: BmmTupleType? = null

    companion object {
        const val ROUTINE_META_TYPE_NAME = "Routine"
    }

    // ------------ Modification ------------

    fun addArgumentType(bmmType: BmmType) {
        if (argumentTypes == null)
            argumentTypes = BmmTupleType(mutableListOf())

        argumentTypes!!.addType(bmmType)
    }

}