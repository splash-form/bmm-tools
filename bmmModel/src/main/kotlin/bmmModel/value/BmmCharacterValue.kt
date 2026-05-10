package bmmModel.value

import definitions.BmmBuiltins
import bmmModel.type.BmmSimpleType

/**
 * Meta-type for a String value, for which type is fixed to the BMM_TYPE representing String.
 *
 * Converted from Eiffel BMM_STRING_VALUE class.
 */
class BmmCharacterValue(aValueLiteral: String) : BmmPrimitiveValue(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmSimpleType = BmmBuiltins.stringType

    /**
     * The actual value
     */
    override val value: Char = aValueLiteral.first()
}
