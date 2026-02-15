package bmmModel.type

import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmValueSetSpec
import bmmModel.feature.BmmProperty
import bmmModel.feature.BmmConstant
import bmmModel.feature.BmmFeature


/**
 * A type that is defined by a class (or classes) in the model.
 *
 * Converted from Eiffel BMM_MODEL_TYPE class.
 */
abstract class BmmModelType(aClass: BmmClass) : BmmEffectiveType() {

    // ------------ Access ------------

    /**
     * The target type; this converts to the first parameter in generic_parameters in BMM_GENERIC_TYPE
     */
    open val definingClass: BmmClass = aClass

    /**
     * Optional value-set constraint
     */
    var valueConstraint: BmmValueSetSpec? = null
        private set

    /**
     * Signature form of the type, which for generics includes generic parameter constrainer types
     * E.g. "Interval<T:Ordered>"
     */
    override val typeSignature: String
        get() = super.typeSignature + if (valueConstraint != null) " " + valueConstraint!!.typeSignature() else ""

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
        get() = definingClass.toFlat().features

    // ------------ Status Report ------------

    /**
     * True if this entity corresponds to a primitive type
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
