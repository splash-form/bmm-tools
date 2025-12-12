package bmmModel.value

import bmmModel.definitions.BmmBuiltins
import bmmModel.definitions.BmmDefinitions
import bmmModel.type.BmmType

/**
 * Instance value. In an abstract syntax, represented by a literal value.
 *
 * Converted from Eiffel BMM_LITERAL_VALUE class.
 */
abstract class BmmLiteralValue<T : BmmType>(aValue: Any) {


    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    abstract var bmmType: T

    /**
     * String representation of the value
     */
    open var valueLiteral: String = aValue.toString()
        protected set

    /**
     * The actual value
     */
    open var value: Any = aValue
        protected set


    // ------------ Modification ------------

    /**
     * Set the BMM type
     */
    fun setBmmType(aBmmType: T) {
        bmmType = aBmmType
    }
}
