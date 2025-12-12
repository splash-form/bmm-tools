package bmmModel.type

import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmEntity
import bmmModel.feature.BmmProperty
import bmmModel.metaType.BmmBuiltinType

/**
 * Parent of type meta-types that correspond to defined types, rather than formal type parameters.
 * Represents a tuple type.
 *
 * Converted from Eiffel BMM_TUPLE_TYPE class.
 */
class BmmTupleType(aTypes: List<BmmType>) : BmmBuiltinType(), Iterable<BmmType> {

    // ------------ Access ------------

    /**
     * Types in the tuple type
     */
    val itemTypes: MutableList<BmmType> = aTypes.toMutableList()

    // ------------ Identification ------------

    /**
     * Output a type of the form 'Tuple[T1, T2, ...]'
     */
    override val typeName: String
        get() = buildString {
            append(typeBaseName)
            append(BmmDefinitions.TUPLE_LEFT_DELIM)
            itemTypes.forEachIndexed { index, itemType ->
                if (index > 0) {
                    append(BmmDefinitions.TUPLE_SEPARATOR)
                    append(" ")
                }
                append(itemType.typeName)
            }
            append(BmmDefinitions.TUPLE_RIGHT_DELIM)
        }

    override val entityMetatype: String
        get() = BmmEntity.Companion.ENTITY_METATYPE_TUPLE

    // ------------ Access ------------

    /**
     * Name of base type
     */
    override val typeBaseName: String
        get() = TUPLE_META_TYPE_NAME

    /**
     * Completely flattened list of type names
     */
    override val flattenedTypeList: List<String>
        get() = itemTypes.map { it.typeName }

    // ------------ Status Report ------------

    override val hasSubtypes: Boolean
        get() = false

    // ------------ Iteration ------------

    override fun iterator(): Iterator<BmmType> = itemTypes.iterator()

    // ------------ Factory ------------

    /**
     * Create a copy of this type object
     */
    override fun createDuplicate(): BmmTupleType {
        return BmmTupleType(itemTypes.map { it.createDuplicate() })
    }

    companion object {
        const val TUPLE_META_TYPE_NAME = "Tuple"
    }
}
