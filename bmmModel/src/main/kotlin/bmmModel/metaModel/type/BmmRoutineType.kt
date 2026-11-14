package org.splashform.bmmModel.metaModel.type

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass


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
     * Output a type of the form '(T1, T2, ...) ->  R'
     */
    override val typeName: String
        get() = buildString {
            append(BmmSyntaxDefinitions.FUNCTION_LEFT_DELIM)
            if (argumentTypes != null)
                append(argumentTypes!!.itemTypes.joinToString (", ") { bmmType -> bmmType.typeSignature })
            append(BmmSyntaxDefinitions.FUNCTION_RIGHT_DELIM)

            // Result part: always output something, because even Procedure has the Unit type
            append(BmmSyntaxDefinitions.LAMBDA_ARROW)
            append(resultType.typeName)
        }

    /**
     * As [typeName], calling [formatterFunc] on the classes of the argument and result types.
     */
    override fun typeSignatureAssociatedClass (formatterFunc: (BmmClass) -> String): String =
        buildString {
            append(BmmSyntaxDefinitions.FUNCTION_LEFT_DELIM)
            argumentTypes?.let { it -> append(it.itemTypes.joinToString(", ") { bmmType -> bmmType.typeSignatureAssociatedClass(formatterFunc) }) }
            append(BmmSyntaxDefinitions.FUNCTION_RIGHT_DELIM)
            append(BmmSyntaxDefinitions.LAMBDA_ARROW)
            append(resultType.typeSignatureAssociatedClass(formatterFunc))
        }

    override val typeBaseName: String = "Routine"

    // ------------ Access ------------

    /**
     * Types in the tuple type (argument types)
     */
    var argumentTypes: BmmTupleType? = null

    // ------------ Modification ------------

    fun addArgumentType(bmmType: BmmType) {
        if (argumentTypes == null)
            argumentTypes = BmmTupleType(mutableListOf())

        argumentTypes!!.addType(bmmType)
    }

}