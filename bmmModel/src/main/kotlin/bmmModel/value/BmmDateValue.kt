package org.splashform.bmmModel.value

import org.splashform.definitions.BmmBuiltins
import org.splashform.bmmModel.type.BmmSimpleType
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Meta-type for a Decimal value, for which type is fixed to the BmmType representing Decimal.
 */
class BmmDateValue(aValueLiteral: String)  : BmmPrimitiveValue(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmSimpleType = BmmBuiltins.dateType

    /**
     * The actual value
     */
    override val value: LocalDate
        get() =  LocalDate.parse(valueLiteral)
}
