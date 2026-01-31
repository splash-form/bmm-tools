package bmmModel.feature

import bmmModel.definitions.BmmDefinitions
import bmmModel.type.BmmIndexedContainerType

/**
 * Subtype of BMM_CONTAINER_PROPERTY that represents a container type based on one of the
 * inbuilt types Hash<> or any other indexed container.
 *
 * Converted from Eiffel BMM_INDEXED_CONTAINER_PROPERTY class.
 */
class BmmIndexedContainerProperty(aName: String, aDoc: String, aType: BmmIndexedContainerType, isNullableFlag: Boolean) :
    BmmContainerProperty (aName, aDoc, aType, isNullableFlag)
{
    // ------------ Initialisation ------------

    constructor(other: BmmIndexedContainerProperty) :
            this(other.name, other.documentation, other.indexedBmmType, other.isNullable)

    constructor(other: BmmContainerProperty, aBmmType: BmmIndexedContainerType) :
            this(other.name, other.documentation, aBmmType, other.isNullable)

    // ------------ Identification ------------

    override val displayName: String
        get() = "$name: ${indexedBmmType.containerClass.name}${BmmDefinitions.GENERIC_LEFT_DELIM}${indexedBmmType.indexType.typeName}${BmmDefinitions.GENERIC_SEPARATOR}${BmmDefinitions.GENERIC_RIGHT_DELIM}"

    // ------------ Access ------------

    /**
     * Formal meta-type of this attribute as BmmIndexedContainerType.
     */
    val indexedBmmType: BmmIndexedContainerType
        get() = bmmType as BmmIndexedContainerType
}
