package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.type.BmmSimpleType
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * Meta-type for a Decimal value, for which type is fixed to the BmmType representing Decimal.
 */
class BmmDateTimeValue(aValueLiteral: String)  : BmmPrimitiveValue(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmSimpleType = BmmBuiltins.dateTimeType

    /**
     * The actual value
     */
    @OptIn(ExperimentalTime::class)
    override val value: Instant
        get() =  Instant.parse(valueLiteral)
}
