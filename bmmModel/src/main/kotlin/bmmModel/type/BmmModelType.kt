package bmmModel.type

import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmValueSetSpec
import bmmModel.feature.BmmProperty
import bmmModel.feature.BmmConstant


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

    // ------------ Identification ------------

    /**
     * Generate a type category of main target type
     */
    override val entityMetatype: String
        get() = definingClass.entityMetatype

    /**
     * Name of base type
     */
    override val typeBaseName: String
        get() = definingClass.name

    // ------------ Access (from BmmEntity) ------------

    /**
     * List of all properties defined by this entity, keyed by property name
     */
    override val properties: Map<String, BmmProperty>
        get() = definingClass.properties

    /**
     * List of all properties of an instance of this entity, keyed by property name
     */
    override val flatProperties: Map<String, BmmProperty>
        get() = definingClass.flatProperties

    /**
     * List of all properties defined by this entity, keyed by property name
     */
    override val constants: Map<String, BmmConstant>
        get() = definingClass.constants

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
        valueConstraint = BmmValueSetSpec.Companion.makeFromString(aConstraintStr)
    }
}
