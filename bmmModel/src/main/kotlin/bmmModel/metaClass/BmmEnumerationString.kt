package bmmModel.metaClass

import bmmModel.value.BmmPrimitiveValue
import bmmModel.value.BmmStringValue

/**
 * String-based enumeration type.
 *
 * Converted from Eiffel BMM_ENUMERATION_STRING class.
 */
class BmmEnumerationString(name: String, documentation: String, abstractFlag: Boolean) :
    BmmEnumeration (name, documentation, abstractFlag)
{
    // ------------ Access ------------

    /**
     * OPTIONAL list of item values; must be of same length as [itemNames]
     */
    private val stringItemValues: MutableList<BmmStringValue> = mutableListOf()

    override val itemValues: MutableList<BmmPrimitiveValue>
        get() = stringItemValues.toMutableList() as MutableList<BmmPrimitiveValue>

    /**
     * List of literal form of item values; must be of same length as [itemNames]
     */
    override val itemValueLiterals: List<Any>
        get() = stringItemValues.map { it.value }

    // ------------ Status Report ------------

    /**
     * True if [itemValues] has an item whose internal value is equal to [v].
     * Performs case-insensitive string comparison.
     */
    override fun hasValue(v: Any): Boolean {
        return if (v is String)
            stringItemValues.any { (it.value as String).equals(v, ignoreCase = true) }
        else
            false
    }

    // ------------ Modification ------------

    /**
     * Set the list of names of the enumeration. If no values are supplied,
     * the names are used as values.
     */
    override fun setItemNames(aNames: List<String>) {
        super.setItemNames(aNames)
        itemNames.forEach { name ->
            stringItemValues.add(BmmStringValue(name))
        }
    }

    /**
     * Set list of string values
     */
    fun setStringItemValues(aValues: List<BmmStringValue>) {
        require(aValues.size == itemNames.size) { "a_values.count = item_names.count" }
        stringItemValues.clear()
        stringItemValues.addAll(aValues)
    }

    companion object {
        const val STRING_ENUM_TYPE_NAME = "String"
    }
}
