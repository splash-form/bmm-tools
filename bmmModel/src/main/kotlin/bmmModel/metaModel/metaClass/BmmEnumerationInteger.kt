package org.splashform.bmmModel.metaModel.metaClass

import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.type.BmmSimpleType
import org.splashform.bmmModel.metaModel.value.BmmIntegerValue

/**
 * Integer-based enumeration type.
 *
 * Converted from Eiffel BMM_ENUMERATION_INTEGER class.
 */
class BmmEnumerationInteger(srcDesc: BmmSourceArtifact, name: String, documentation: String) :
    BmmEnumeration (srcDesc, name, documentation)
{

    // ------------ Access ------------

    override var baseType: BmmSimpleType = BmmBuiltins.integerType

    /**
     * The literal values of the [values], in order.
     */
    override val primitiveValues: List<BmmIntegerValue>
        get() = super.primitiveValues.filterIsInstance<BmmIntegerValue>()

    /**
     * The values of the literals of the [values], in order.
     */
    override val valueLiterals: List<Int>
        get() = primitiveValues.map { it -> it.value }

    companion object {
        const val INTEGER_ENUM_TYPE_NAME = "Integer"
    }
}
