package org.splashform.bmmModel.type

import org.splashform.definitions.BmmDefinitions
import org.splashform.bmmModel.type.BmmBuiltinType

/**
 * Meta-type representing a signature. Primary constructor creates a parameterless
 * property or function signature
 */
abstract class BmmSignature(aResultType: BmmType) : BmmBuiltinType() {

    // ------------ Access ------------

    /**
     * Return type
     */
    open var resultType: BmmType = aResultType

    // ------------ Identification ------------

    /**
     * Output a type name of the form 'Type<ResultType>'
     */
    override val typeName: String
        get() = buildString {
            append("$typeBaseName${BmmDefinitions.GENERIC_LEFT_DELIM}${resultType.typeName}${BmmDefinitions.GENERIC_RIGHT_DELIM}")
        }

    override val typeBaseName = "Signature"

    // ------------ Access ------------

    /**
     * Completely flattened list of type names
     */
    override val flattenedTypeList: List<String>
        get() = resultType.flattenedTypeList


    // ------------ Status Report ------------

    override val hasSubtypes: Boolean
        get() = false

}