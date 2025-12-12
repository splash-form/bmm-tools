package bmmModel.value

import bmmModel.definitions.BmmBuiltins
import bmmModel.type.BmmSimpleType

/**
 * Meta-type for an Integer value, for which type is fixed to the BMM_TYPE representing Integer.
 *
 * Converted from Eiffel BMM_INTEGER_VALUE class.
 */
class BmmIntegerValue(aValue: Integer)  : BmmPrimitiveValue(aValue) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmSimpleType = BmmBuiltins.integerType
}
