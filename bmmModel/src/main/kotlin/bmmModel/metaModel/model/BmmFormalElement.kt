package org.splashform.bmmModel.metaModel.model

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.type.BmmSignature
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.grammarUtils.model.MultiplicityInterval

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
     * Return the effective child object multiplicity of the type.
     */
    open val objectMultiplicity: MultiplicityInterval
        get() = bmmType.multiplicity

    /**
     * Signature of this feature. Computed.
     */
    abstract val signature: BmmSignature

    /**
     * Signature of this feature in String form. Computed.
     */
    abstract val signatureString: String

    /**
     * Visit all elements of the type part of signatureString, calling func on associated class.
     */
    abstract fun signatureTypeAssociatedClass (formatterFunc: (BmmClass) -> String): String

}