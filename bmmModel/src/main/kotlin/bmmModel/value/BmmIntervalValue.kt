package bmmModel.value

import bmmModel.definitions.BmmBuiltins
import bmmModel.type.BmmGenericType

/**
 * Instance value for interval types.
 *
 * Converted from Eiffel BMM_INTERVAL_VALUE class.
 */
class BmmIntervalValue(aValueLiteral: String) : BmmLiteralValue<BmmGenericType>(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmGenericType = BmmBuiltins.intervalType

    /**
     * The actual value
     */
    override val value: Any
        get() {
            TODO()
        }
}
