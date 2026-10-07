package org.splashform.bmmModel.value

import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.type.BmmSimpleType

/**
 * Meta-type for an Integer value, for which type is fixed to the BMM_TYPE representing Integer.
 */
class BmmBooleanValue(aValueLiteral: String)  : BmmPrimitiveValue(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmSimpleType = BmmBuiltins.booleanType

    /**
     * The actual value
     */
    override val value: Boolean
        get() =  valueLiteral.toBooleanStrict()
}
