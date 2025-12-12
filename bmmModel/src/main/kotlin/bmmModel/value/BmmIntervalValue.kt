package bmmModel.value

import bmmModel.type.BmmGenericType

/**
 * Instance value for interval types.
 *
 * Converted from Eiffel BMM_INTERVAL_VALUE class.
 */
class BmmIntervalValue : BmmLiteralValue<BmmGenericType> {

    constructor()

    constructor(aValueLiteral: String, aBmmType: BmmGenericType) {
        initialize(aValueLiteral, aBmmType)
    }

    companion object {
        fun makeValue(aValue: Any): BmmIntervalValue {
            return BmmIntervalValue().apply {
                initializeValue(aValue)
            }
        }
    }
}
