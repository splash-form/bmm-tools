package bmmModel.type

import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmGenericClass

/**
 * Meta-type of linear container type that indexes the contained items in
 * the manner of a standard Hash table, map or dictionary.
 *
 * Converted from Eiffel BMM_INDEXED_CONTAINER_TYPE class.
 */
class BmmIndexedContainerType(
    anItemType: BmmUnitaryType,
    anIndexType: BmmSimpleType,
    aContainerClass: BmmGenericClass)
    : BmmContainerType(anItemType, aContainerClass)
{

    // ------------ Access ------------

    /**
     * The index type, normally a primitive type such as String or Integer
     */
    val indexType: BmmSimpleType = anIndexType

    // ------------ Identification ------------

    /**
     * Formal name of the type in form "Container<K, V>"
     */
    override val typeName: String
        get() = "${containerClass.name}${BmmDefinitions.GENERIC_LEFT_DELIM}${indexType.typeName}${BmmDefinitions.GENERIC_SEPARATOR}${itemType.typeName}${BmmDefinitions.GENERIC_RIGHT_DELIM}"

    // ------------ Status Report ------------

    /**
     * Abstract status of this class or type
     */
    override val isAbstract: Boolean
        get() = super.isAbstract || indexType.isAbstract

    override val hasSubtypes: Boolean
        get() = super.hasSubtypes || indexType.hasSubtypes

    // ------------ Factory ------------

    /**
     * Create a copy of this type object
     */
    override fun createDuplicate(): BmmType {
        return BmmIndexedContainerType(
            itemType.createDuplicate() as BmmUnitaryType,
            indexType.createDuplicate(),
            containerClass
        )
    }
}
