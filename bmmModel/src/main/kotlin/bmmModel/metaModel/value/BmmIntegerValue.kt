package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.type.BmmSimpleType

/**
 * Meta-type for an Integer value, for which type is fixed to the BmmType representing Integer.
 */
class BmmIntegerValue(aValueLiteral: String)  : BmmPrimitiveValue(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmSimpleType = BmmBuiltins.integerType

    /**
     * The actual value
     */
    override val value: Int
        get() =  valueLiteral.toInt()
}
