package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.type.BmmSimpleType

/**
 * Meta-type for a String value, for which type is fixed to the BmmType representing String.
 */
class BmmCharacterValue(aValueLiteral: String) : BmmPrimitiveValue(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmSimpleType = BmmBuiltins.stringType

    /**
     * The actual value
     */
    override val value: Char = aValueLiteral.first()
}
