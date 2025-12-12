package bmmModel.type

import bmmModel.definitions.BmmBuiltins
import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmEntity
import bmmModel.feature.BmmProperty
import bmmModel.metaType.BmmBuiltinType

/**
 * Meta-type representing a signature. Primary constructor creates a parameterless
 * property or function signature
 *
 * Converted from Eiffel BMM_SIGNATURE class.
 */
abstract class BmmSignature(aResultType: BmmType) : BmmBuiltinType() {

    // ------------ Access ------------


    /**
     * Return type
     */
    open var resultType: BmmType = aResultType

    // ------------ Identification ------------

    /**
     * Output a type of the form 'Type<Result>'
     */
    override val typeName: String
        get() = buildString {
            append(typeBaseName)
            append(BmmDefinitions.GENERIC_LEFT_DELIM)
            append (resultType.typeName)
            append(BmmDefinitions.GENERIC_RIGHT_DELIM)
        }

    override val entityMetatype: String
        get() = BmmEntity.Companion.ENTITY_METATYPE_SIGNATURE

    // ------------ Access ------------

    /**
     * Name of base type
     */
    override val typeBaseName: String
        get() = SIGNATURE_META_TYPE_NAME

    /**
     * Completely flattened list of type names
     */
    override val flattenedTypeList: List<String>
        get() {
            val result = mutableListOf<String>()
            resultType.flattenedTypeList.let { result.addAll(it) }
            return result
        }


    // ------------ Status Report ------------

    override val hasSubtypes: Boolean
        get() = false


    companion object {
        const val SIGNATURE_META_TYPE_NAME = "Signature"
    }
}