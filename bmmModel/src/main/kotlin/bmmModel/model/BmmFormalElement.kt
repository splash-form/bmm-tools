package bmmModel.model

import bmmModel.definitions.BmmBuiltins
import bmmModel.metaClass.BmmClass
import bmmModel.type.BmmSignature
import bmmModel.type.BmmType

/**
 * A mutable value-returning entity, i.e. one whose value may change during computation.
 *
 * Converted from Eiffel BMM_FORMAL_ELEMENT class.
 */
abstract class BmmFormalElement(
    name: String,
    documentation: String,
    aBmmType: BmmType
) : BmmModelElement(name, documentation) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity.
     * Defaults to Any_type via BmmBuiltins.
     */
    open val bmmType: BmmType = aBmmType

    /**
     * Signature of this feature. Computed.
     */
    abstract val signature: BmmSignature

    /**
     * Signature of this feature in String form. Computed.
     */
    abstract val signatureString: String

    /**
     *
     * Visit all elements of the type part of signatureString, calling func on associated class.
     */
    abstract fun signatureTypeAssociatedClass (func: (BmmClass) -> String): String

}