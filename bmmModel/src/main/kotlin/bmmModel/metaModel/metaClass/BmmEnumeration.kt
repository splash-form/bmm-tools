package org.splashform.bmmModel.metaModel.metaClass

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.value.BmmPrimitiveValue

/**
 * Definition of an enumeration type. In the BMM system, an 'enumeration' type is understood
 * as an underlying basic type and a set of named constants of that type. It is designed so
 * that the default type is Integer, and the default constants are numbered 0, 1, ...
 * Optional model elements can be specified to override the values and / or the type.
 */
open class BmmEnumeration(srcDesc: BmmSourceArtifact, name: String, documentation: String) :
    BmmSimpleClass(srcDesc, name, documentation, false)
{

    // ------------ Meta-model ------------
    override val metaTypeName: String
        get() = BmmSyntaxDefinitions.SYM_ENUMERATION

    // ------------ Access ------------

    /**
     * The list of names of the enumeration. If no values are supplied, the
     * integer values 0, 1, 2, ... are assumed
     */
    val itemNames: MutableList<String> = mutableListOf()

    /**
     * list of item values; must be of same length as [itemNames]
     */
    protected val _itemValues: MutableList<BmmPrimitiveValue> = mutableListOf()

    open val itemValues: List<BmmPrimitiveValue>
        get() = _itemValues

    /**
     * List of literal form of item values; must be of same length as [itemNames]
     */
    open val itemValueLiterals: List<Any>
        get() = _itemValues.map { it.value }


    /**
     * The list of documentation of the enumeration items.
     */
    val itemDocs: MutableList<String> = mutableListOf()

    /**
     * Map of item_values (string form) to item_names
     */
    val nameMap: Map<String, String>
        get() {
            val result = mutableMapOf<String, String>()
            itemNames.forEachIndexed { index, name ->
                result[itemValues[index].valueLiteral] = name
            }
            return result
        }

    /**
     * Name of type on which enumeration is based, i.e. its ancestor
     */
    val underlyingTypeName: String
        get() {
            require(inheritanceParents.size == 1) { "ancestors.count = 1" }
            return inheritanceParents.values.first().typeName
        }

    // ------------ Modification ------------

    /**
     * Set the list of names of the enumeration
     */
    open fun setItemNames(aNames: List<String>) {
        itemNames.clear()
        itemNames.addAll(aNames)
    }

    /**
     * Set list of item values; must be of same length as [itemNames]
     */
    fun setItemValues(aValues: List<BmmPrimitiveValue>) {
        require(aValues.size == itemNames.size) { "a_values.count = item_names.count" }
        _itemValues.clear()
        _itemValues.addAll(aValues)
    }

    /**
     * set one item name / value pair
     */
    fun addItem(aName: String, aValue: BmmPrimitiveValue, aDoc: String) {
        require(!itemNames.contains(aName)) {"Item_name_not_already_used: $aName"}
        itemNames.add(aName)
        _itemValues.add(aValue)
        itemDocs.add(aDoc)
    }

}
