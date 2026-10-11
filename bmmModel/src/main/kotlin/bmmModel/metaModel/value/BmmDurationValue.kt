package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.type.BmmSimpleType
import java.time.Period

/**
 * Meta-type for a Decimal value, for which type is fixed to the BmmType representing Decimal.
 */
class BmmDurationValue(aValueLiteral: String)  : BmmPrimitiveValue(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmSimpleType = BmmBuiltins.durationType

    /**
     * The actual value
     */
    override val value: Period
        get() =  Period.parse(valueLiteral)
}
