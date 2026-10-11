package org.splashform.bmmModel.metaModel.type

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmGenericClass

/**
 * Meta-type of linear container type that indexes the contained items in
 * the manner of a standard Hash table, map or dictionary.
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
        get() = buildString {
            append (containerClass.name)
            append ("${BmmSyntaxDefinitions.GENERIC_LEFT_DELIM}${indexType.typeName}${BmmSyntaxDefinitions.GENERIC_SEPARATOR}")
            append ("${itemType.typeName}${BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM}")
        }

    override fun typeSignatureAssociatedClass (formatterFunc: (BmmClass) -> String): String {
        return buildString {
            append(formatterFunc(containerClass))
            append("${BmmSyntaxDefinitions.GENERIC_LEFT_DELIM}")
            append("${formatterFunc(indexType.definingClass)}${BmmSyntaxDefinitions.GENERIC_SEPARATOR}")
            append(itemType.typeSignatureAssociatedClass(formatterFunc))
            append("${BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM}")
        }
    }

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
