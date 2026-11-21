package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.type.BmmSimpleType

/**
 * Meta-type for a Character value, for which type is fixed to the BmmType representing Character.
 */
class BmmCharacterValue(aValueLiteral: String) : BmmPrimitiveValue(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmSimpleType = BmmBuiltins.characterType

    /**
     * The actual value
     */
    override val value: Char = aValueLiteral.first()
}
