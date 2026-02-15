package bmmModel.metaClass

import bmmModel.value.BmmPrimitiveValue
import bmmModel.value.BmmStringValue

/**
 * String-based enumeration type.
 *
 * Converted from Eiffel BMM_ENUMERATION_STRING class.
 */
class BmmEnumerationString(name: String, documentation: String) :
    BmmEnumeration (name, documentation)
{
    // ------------ Access ------------

    /**
     * list of item values; must be of same length as [itemNames]
     */
    override val itemValues: List<BmmStringValue>
        get() = _itemValues.toList() as List<BmmStringValue>

    /**
     * List of literal form of item values; must be of same length as [itemNames]
     */
    override val itemValueLiterals: List<String>
        get() = _itemValues.map { it.value as String }

    // ------------ Modification ------------

    companion object {
        const val STRING_ENUM_TYPE_NAME = "String"
    }
}
