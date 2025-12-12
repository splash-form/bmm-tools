package bmmModel.feature

import bmmModel.definitions.BmmDefinitions
import bmmModel.type.BmmIndexedContainerType

/**
 * Subtype of BMM_CONTAINER_PROPERTY that represents a container type based on one of the
 * inbuilt types Hash<> or any other indexed container.
 *
 * Converted from Eiffel BMM_INDEXED_CONTAINER_PROPERTY class.
 */
class BmmIndexedContainerProperty : BmmContainerProperty {

    // ------------ Initialisation ------------

    constructor(
        aName: String,
        aDoc: String,
        aType: BmmIndexedContainerType,
        isNullableFlag: Boolean,
        isImInfrastructureFlag: Boolean,
        isImRuntimeFlag: Boolean
    ) : super(aName, aDoc, aType, isNullableFlag, isImInfrastructureFlag, isImRuntimeFlag)

    constructor(other: BmmIndexedContainerProperty) : super(other)

    constructor(other: BmmContainerProperty, aBmmType: BmmIndexedContainerType) : super(other, aBmmType)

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
