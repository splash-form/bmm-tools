package bmmModel.value

import definitions.BmmBuiltins
import bmmModel.type.BmmContainerType

/**
 * Instance value for container types.
 *
 * Converted from Eiffel BMM_CONTAINER_VALUE class.
 */
class BmmContainerValue(aValueLiteral: String): BmmLiteralValue<BmmContainerType>(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmContainerType = BmmBuiltins.listType

    /**
     * The actual value
     */
    override val value: List<Any>
        get() {
            TODO()
        }

}
