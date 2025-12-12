package bmmModel.metaType

import bmmModel.definitions.BmmBuiltins
import bmmModel.definitions.BmmDefinitions
import bmmModel.type.BmmSignature
import bmmModel.type.BmmTupleType
import bmmModel.type.BmmType


abstract class BmmRoutineType(resultType: BmmType): BmmSignature(resultType) {

    /**
     * secondary constructor
     */
    constructor(argTypes: BmmTupleType, resultType: BmmType): this(resultType) {
        argumentTypes = argTypes
    }

    // ------------ Identification ------------

    /**
     * Output a type of the form '<[T1, T2, ...], R>'
     */
    override val typeName: String
        get() = buildString {
            append(typeBaseName)
            append(BmmDefinitions.GENERIC_LEFT_DELIM)

            // Arguments part
            argumentTypes?.let {
                append(BmmDefinitions.TUPLE_SEPARATOR)
                append(" ")
                append(it.typeName)
            }

            // Result part
            append(resultType.typeName)

            append(BmmDefinitions.GENERIC_RIGHT_DELIM)
        }

    // ------------ Access ------------

    /**
     * Types in the tuple type (argument types)
     */
    var argumentTypes: BmmTupleType? = null

    companion object {
        const val ROUTINE_META_TYPE_NAME = "Routine"
    }
}