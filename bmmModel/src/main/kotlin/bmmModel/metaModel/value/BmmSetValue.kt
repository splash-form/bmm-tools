package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.type.BmmContainerType

/**
 * Meta-type for a literal set value, e.g. `{"a", "b"}`, of type `Set<T>`, T the type of its items.
 */
class BmmSetValue(aValueLiteral: String): BmmContainerValue(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmContainerType = BmmBuiltins.setType

    override val leftDelimiter: Char = BmmSyntaxDefinitions.SET_LEFT_DELIM

    override val rightDelimiter: Char = BmmSyntaxDefinitions.SET_RIGHT_DELIM
}
