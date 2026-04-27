package bmmModel.value

import definitions.BmmBuiltins
import bmmModel.type.BmmSimpleType
import java.math.BigDecimal

/**
 * Meta-type for a Decimal value, for which type is fixed to the BMM_TYPE representing Decimal.
 */
class BmmDecimalValue(aValueLiteral: String)  : BmmPrimitiveValue(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmSimpleType = BmmBuiltins.decimalType

    /**
     * The actual value
     */
    override val value: BigDecimal
        get() =  valueLiteral.toBigDecimal()
}
