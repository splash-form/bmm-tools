package bmmModel.metaClass

import bmmModel.value.BmmPrimitiveValue

/**
 * Definition of an enumeration type. In the BMM system, an 'enumeration' type is understood
 * as an underlying basic type and a set of named constants of that type. It is designed so
 * that the default type is Integer, and the default constants are numbered 0, 1, ...
 * Optional model elements can be specified to override the values and / or the type.
 *
 * Converted from Eiffel BMM_ENUMERATION class.
 */
open class BmmEnumeration(name: String, documentation: String, abstractFlag: Boolean) :
    BmmSimpleClass(name, documentation, abstractFlag)
{
    // ------------ Identification ------------

    override val entityMetatype: String
        get() = BmmEntity.ENTITY_METATYPE_ENUMERATION

    // ------------ Access ------------

    /**
     * The list of names of the enumeration. If no values are supplied, the
     * integer values 0, 1, 2, ... are assumed
     */
    val itemNames: MutableList<String> = mutableListOf()

    /**
     * OPTIONAL list of item values; must be of same length as [itemNames]
     */
    open val itemValues: MutableList<BmmPrimitiveValue> = mutableListOf()

    /**
     * List of literal form of item values; must be of same length as [itemNames]
     */
    open val itemValueLiterals: List<Any>
        get() = itemValues.map { it.value }

    /**
     * Map of item_values (string form) to item_names
     */
    val nameMap: Map<String, String>
        get() {
            val result = mutableMapOf<String, String>()
            itemNames.forEachIndexed { index, name ->
                if (index < itemValues.size) {
                    result[itemValues[index].valueLiteral] = name
                }
            }
            return result
        }

    /**
     * Name of type on which enumeration is based, i.e. its ancestor
     */
    val underlyingTypeName: String
        get() {
            require(ancestors.size == 1) { "ancestors.count = 1" }
            return ancestors.values.first().typeName
        }

    // ------------ Status Report ------------

    /**
     * True if [itemValues] has an item whose internal value is equal to [v]
     */
    open fun hasValue(v: Any): Boolean {
        return itemValues.any { it.value == v }
    }

    // ------------ Modification ------------

    /**
     * Set the list of names of the enumeration
     */
    open fun setItemNames(aNames: List<String>) {
        itemNames.addAll(aNames)
    }

    /**
     * Set list of item values; must be of same length as [itemNames]
     */
    fun setItemValues(aValues: List<BmmPrimitiveValue>) {
        require(aValues.size == itemNames.size) { "a_values.count = item_names.count" }
        itemValues.clear()
        itemValues.addAll(aValues)
    }

    /**
     * set one item name / value pair
     */
    fun setItem(aName: String, aValue: BmmPrimitiveValue) {
        require(!itemNames.contains(aName)) {"Item_name_not_already_used: $aName"}
        itemNames.add(aName)
        itemValues.add(aValue)
    }

}
