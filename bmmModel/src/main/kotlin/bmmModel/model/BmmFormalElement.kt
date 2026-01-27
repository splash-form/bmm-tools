package bmmModel.model

import bmmModel.definitions.BmmBuiltins
import bmmModel.type.BmmSignature
import bmmModel.type.BmmType

/**
 * A mutable value-returning entity, i.e. one whose value may change during computation.
 *
 * Converted from Eiffel BMM_FORMAL_ELEMENT class.
 */
abstract class BmmFormalElement(
    name: String,
    documentation: String
) : BmmModelElement(name, documentation) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity.
     * Defaults to Any_type via BmmBuiltins.
     */
    open var bmmType: BmmType = BmmBuiltins.anyType
        protected set

    /**
     * True if this element can be null at execution time.
     * May be interpreted as optionality in subtypes.
     */
    var isNullable: Boolean = false

    /**
     * Signature of this feature.
     */
    abstract val signature: BmmSignature

    /**
     * Signature of this feature in String form
     */
    abstract val signatureString: String

    // ------------ Modification ------------

    /**
     * Set the BMM type
     */
    fun assignBmmType(aBmmType: BmmType) {
        bmmType = aBmmType
    }
}