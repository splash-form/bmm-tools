package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.type.BmmContainerType

/**
 * Meta-type for a literal array value, e.g. `["a", "b"]`, of type `Array<T>`, T the type of its items.
 */
class BmmArrayValue(aValueLiteral: String): BmmContainerValue(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmContainerType = BmmBuiltins.arrayType

    override val leftDelimiter: Char = BmmSyntaxDefinitions.ARRAY_LEFT_DELIM

    override val rightDelimiter: Char = BmmSyntaxDefinitions.ARRAY_RIGHT_DELIM
}
