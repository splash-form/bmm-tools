package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.type.BmmIndexedContainerType

/**
 * Subtype of BmmContainerProperty that represents a container type based on one of the
 * inbuilt types Map<> or any other indexed container.
 */
class BmmIndexedContainerProperty(aName: String, aDoc: String, aType: BmmIndexedContainerType, isNullableFlag: Boolean) :
    BmmContainerProperty (aName, aDoc, aType, isNullableFlag)
{
    // ------------ Initialisation ------------

    constructor(other: BmmIndexedContainerProperty) :
            this(other.name, other.documentation, other.indexedBmmType, other.isNullable) {
                scope = other.scope
            }

    constructor(other: BmmContainerProperty, aBmmType: BmmIndexedContainerType) :
            this(other.name, other.documentation, aBmmType, other.isNullable) {
                scope = other.scope
            }

    // ------------ Identification ------------

    override val displayName: String
        get() = "$name: ${indexedBmmType.containerClass.name}${BmmSyntaxDefinitions.GENERIC_LEFT_DELIM}${indexedBmmType.indexType.typeName}${BmmSyntaxDefinitions.GENERIC_SEPARATOR}${BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM}"

    // ------------ Access ------------

    /**
     * Formal meta-type of this attribute as BmmIndexedContainerType.
     */
    val indexedBmmType: BmmIndexedContainerType
        get() = bmmType as BmmIndexedContainerType
}
