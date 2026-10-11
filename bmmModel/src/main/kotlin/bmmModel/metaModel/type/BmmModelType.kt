package org.splashform.bmmModel.metaModel.type

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmValueSetSpec
import org.splashform.bmmModel.metaModel.feature.BmmFeature


/**
 * A meta-type for classes defined in the model.
 */
abstract class BmmModelType(aClass: BmmClass) : BmmEffectiveType() {

    // ------------ Access ------------

    /**
     * The target type; this converts to the first parameter in generic_parameters in BmmGenericType
     */
    open val definingClass: BmmClass = aClass

    /**
     * Optional value-set constraint
     */
    var valueConstraint: BmmValueSetSpec? = null
        private set

    val valueConstraintSignature: String
        get() = if (valueConstraint != null) " " + valueConstraint!!.typeSignature() else ""

    /**
     * Signature form of the type, which for generics includes generic parameter constrainer types
     * E.g. "Interval<T:Ordered>"
     */
    override val typeSignature: String
        get() = super.typeSignature + valueConstraintSignature

    // ------------ Identification ------------

    /**
     * Name of base type
     */
    override val typeBaseName: String
        get() = definingClass.name

    // ------------ Access (from BmmEntity) ------------

    /**
     * List of all features defined by this entity
     */
    override val features: Map<String, BmmFeature>
        get() = definingClass.features

    /**
     * List of all features of an instance of this entity
     */
    override val flatFeatures: Map<String, BmmFeature>
        get() = definingClass.asFlat().features

    // ------------ Status Report ------------

    /**
     * True if this entity corresponds to a built-in primitive type
     */
    override val isBuiltin: Boolean
        get() = definingClass.isBuiltin

    // ------------ Modification ------------

    /**
     * Set value constraint
     */
    fun setValueConstraint(aValueConstraint: BmmValueSetSpec?) {
        valueConstraint = aValueConstraint
    }

    /**
     * Set from a String of the form "resource_id::value_set_id". The first part may be empty.
     */
    fun setValueConstraintFromString(aConstraintStr: String) {
        valueConstraint = BmmValueSetSpec(aConstraintStr)
    }
}
