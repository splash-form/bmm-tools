package org.splashform.bmmModel.metaClass

import org.splashform.bmmModel.value.BmmPrimitiveValue
import org.splashform.bmmModel.value.BmmStringValue

/**
 * String-based enumeration type.
 */
class BmmEnumerationString(srcDesc: BmmSourceArtifact, name: String, documentation: String) :
    BmmEnumeration (srcDesc, name, documentation)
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
