package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * Meta-type for a value. In an abstract syntax, represented by a literal value.
 */
abstract class BmmLiteralValue<T : BmmType>(aValueLiteral: String) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    abstract var bmmType: T

    /**
     * String representation of the value
     */
    open var valueLiteral: String = aValueLiteral
        protected set

    /**
     * The actual value
     */
    abstract val value: Any

    override fun toString(): String {
        return valueLiteral
    }

}
