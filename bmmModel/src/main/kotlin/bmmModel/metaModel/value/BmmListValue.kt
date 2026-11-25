package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.type.BmmContainerType

/**
 * Meta-type for a literal list value, e.g. `("a", "b")`, of type `List<T>`, T the type of its items.
 */
class BmmListValue(aValueLiteral: String): BmmContainerValue(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmContainerType = BmmBuiltins.listType

    override val leftDelimiter: Char = BmmSyntaxDefinitions.LIST_LEFT_DELIM

    override val rightDelimiter: Char = BmmSyntaxDefinitions.LIST_RIGHT_DELIM
}
