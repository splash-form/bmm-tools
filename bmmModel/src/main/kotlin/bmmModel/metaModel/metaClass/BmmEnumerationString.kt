package org.splashform.bmmModel.metaModel.metaClass

import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.type.BmmSimpleType
import org.splashform.bmmModel.metaModel.value.BmmStringValue

/**
 * String-based enumeration type.
 */
class BmmEnumerationString(srcDesc: BmmSourceArtifact, name: String, documentation: String) :
    BmmEnumeration (srcDesc, name, documentation)
{
    // ------------ Access ------------

    override var baseType: BmmSimpleType = BmmBuiltins.stringType

    /**
     * The literal values of the [values], in order.
     */
    override val primitiveValues: List<BmmStringValue>
        get() = super.primitiveValues.filterIsInstance<BmmStringValue>()

    /**
     * The values of the literals of the [values], in order.
     */
    override val valueLiterals: List<String>
        get() = primitiveValues.map { it -> it.value }

    companion object {
        const val STRING_ENUM_TYPE_NAME = "String"
    }
}
