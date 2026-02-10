package bmmModel.metaClass

import bmmModel.value.BmmIntegerValue
import bmmModel.value.BmmPrimitiveValue

/**
 * Integer-based enumeration type.
 *
 * Converted from Eiffel BMM_ENUMERATION_INTEGER class.
 */
class BmmEnumerationInteger(name: String, documentation: String, abstractFlag: Boolean) :
    BmmEnumeration (name, documentation, abstractFlag)
{

    // ------------ Access ------------

    /**
     * OPTIONAL list of item values; must be of same length as [itemNames]
     */
    private val integerItemValues: MutableList<BmmIntegerValue> = mutableListOf()

    override val itemValues: MutableList<BmmPrimitiveValue>
        get() = integerItemValues.toMutableList() as MutableList<BmmPrimitiveValue>

    /**
     * List of literal form of item values; must be of same length as [itemNames]
     */
    override val itemValueLiterals: List<Any>
        get() = integerItemValues.map { it.value }

    // ------------ Modification ------------

    /**
     * Set the list of names of the enumeration. If no values are supplied,
     * default integer values starting from 0 are generated.
     */
    override fun setItemNames(aNames: List<String>) {
        super.setItemNames(aNames)
        var i = 0
        itemNames.forEach { _ ->
            integerItemValues.add(BmmIntegerValue(i.toString()))
            i++
        }
    }

    /**
     * Set list of integer values
     */
    fun setIntegerItemValues(aValues: List<BmmIntegerValue>) {
        require(aValues.size == itemNames.size) { "a_values.count = item_names.count" }
        integerItemValues.clear()
        integerItemValues.addAll(aValues)
    }

    companion object {
        const val INTEGER_ENUM_TYPE_NAME = "Integer"
    }
}
