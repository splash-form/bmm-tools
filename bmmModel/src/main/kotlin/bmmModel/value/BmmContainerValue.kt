package bmmModel.value

import bmmModel.type.BmmContainerType

/**
 * Instance value for container types.
 *
 * Converted from Eiffel BMM_CONTAINER_VALUE class.
 */
class BmmContainerValue : BmmLiteralValue<BmmContainerType> {

    constructor()

    constructor(aValueLiteral: String, aBmmType: BmmContainerType) {
        initialize(aValueLiteral, aBmmType)
    }

    companion object {
        fun makeValue(aValue: Any): BmmContainerValue {
            return BmmContainerValue().apply {
                initializeValue(aValue)
            }
        }
    }
}
