package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.type.BmmGenericType

/**
 * Meta-type for an interval value.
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
