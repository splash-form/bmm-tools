package org.splashform.bmmModel.metaClass

import org.splashform.bmmModel.value.BmmIntegerValue
import org.splashform.bmmModel.value.BmmPrimitiveValue

/**
 * Integer-based enumeration type.
 *
 * Converted from Eiffel BMM_ENUMERATION_INTEGER class.
 */
class BmmEnumerationInteger(srcDesc: BmmSourceArtifact, name: String, documentation: String) :
    BmmEnumeration (srcDesc, name, documentation)
{

    // ------------ Access ------------

    /**
     * list of item values; must be of same length as [itemNames]
     */
    override val itemValues: List<BmmIntegerValue>
        get() = _itemValues.toList() as List<BmmIntegerValue>

    /**
     * List of literal form of item values; must be of same length as [itemNames]
     */
    override val itemValueLiterals: List<Int>
        get() = _itemValues.map { it.value as Int }

    // ------------ Modification ------------

    companion object {
        const val INTEGER_ENUM_TYPE_NAME = "Integer"
    }
}
