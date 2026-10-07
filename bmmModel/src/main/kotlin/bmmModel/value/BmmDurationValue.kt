package org.splashform.bmmModel.value

import org.splashform.definitions.BmmBuiltins
import org.splashform.bmmModel.type.BmmSimpleType
import java.math.BigDecimal
import java.time.LocalDate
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
