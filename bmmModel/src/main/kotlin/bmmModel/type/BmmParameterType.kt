package bmmModel.type

import bmmModel.BasicDefinitions
import bmmModel.definitions.BmmBuiltins
import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmEntity
import bmmModel.feature.BmmProperty
import bmmModel.feature.BmmConstant


/**
 * Definition of a generic parameter in a class definition of a generic type.
 *
 * Converted from Eiffel BMM_PARAMETER_TYPE class.
 */
class BmmParameterType(aName: String) : BmmUnitaryType() {

    // ------------ Initialisation ------------

    /**
     * Make an unconstrained parameter type
     */
    constructor(aName: String, anAnyType: BmmEffectiveType) : this(aName) {
        anyTypeDefinition = anAnyType
    }

    /**
     * Make a constrained parameter type
     */
    constructor(aName: String, aTypeConstraint: BmmEffectiveType, anAnyType: BmmEffectiveType) : this(aName) {
        typeConstraint = aTypeConstraint
        anyTypeDefinition = anAnyType
    }

    // ------------ Identification ------------

    /**
     * Name of the parameter, e.g. 'T' etc
     */
    val name: String = aName

    /**
     * Name of the type; if constrained, in the form "T"
     */
    override val typeName: String
        get() = name

    /**
     * Signature form of the type, which for generics includes generic parameter constrainer types
     * E.g. "T:Ordered"
     */
    override val typeSignature: String
        get() {
            val fctt = flattenedConformsToType
            return if (fctt != null) {
                "$name${BmmDefinitions.GENERIC_CONSTRAINT_DELIMITER}${fctt.typeName}"
            } else {
                name
            }
        }

    override val entityMetatype: String
        get() = BmmEntity.Companion.ENTITY_METATYPE_GENERIC_PARAMETER

    // ------------ Access ------------

    /**
     * If set, is the corresponding generic parameter definition in an ancestor class
     */
    var inheritancePrecursor: BmmParameterType? = null
        private set

    /**
     * Optional conformance constraint that must be another valid class name
     */
    var typeConstraint: BmmEffectiveType? = null
        private set

    /**
     * Ultimate type conformance constraint on this generic parameter due to inheritance;
     * null if no constraint type
     */
    val flattenedConformsToType: BmmEffectiveType?
        get() = typeConstraint ?: inheritancePrecursor?.flattenedConformsToType

    /**
     * Effective conformance type: either defined in model, or 'Any' if none from the model
     */
    override val effectiveType: BmmEffectiveType
        get() = flattenedConformsToType ?: anyTypeDefinition

    /**
     * Completely flattened list of type names
     */
    override val flattenedTypeList: List<String>
        get() = flattenedConformsToType?.flattenedTypeList ?: listOf(BasicDefinitions.ANY_TYPE_NAME)

    /**
     * List of all properties defined by this entity
     */
    override val properties: Map<String, BmmProperty>
        get() = effectiveType.properties

    /**
     * List of all properties defined by this entity
     */
    override val constants: Map<String, BmmConstant>
        get() = effectiveType.constants

    /**
     * List of all properties of an instance of this entity
     */
    override val flatProperties: Map<String, BmmProperty>
        get() = effectiveType.flatProperties

    // ------------ Status Report ------------

    override val hasSubtypes: Boolean
        get() = !isConstrained || effectiveType.hasSubtypes

    /**
     * True if this generic parameter has a type constraint
     */
    val isConstrained: Boolean
        get() = flattenedConformsToType != null

    /**
     * Generic parameters are not considered abstract
     */
    override val isAbstract: Boolean
        get() = false

    /**
     * Generic parameters are not considered primitive
     */
    override val isBuiltin: Boolean
        get() = false

    // ------------ Implementation ------------

    private var anyTypeDefinition: BmmEffectiveType = BmmBuiltins.anyType


    // ------------ Factory ------------

    /**
     * Create a copy of this type object
     */
    override fun createDuplicate(): BmmParameterType {
        val result = if (typeConstraint != null) {
            BmmParameterType(name, typeConstraint!!.createDuplicate() as BmmEffectiveType, anyTypeDefinition)
        } else {
            BmmParameterType(name, anyTypeDefinition)
        }
        inheritancePrecursor?.let { result.setInheritancePrecursor(it) }
        return result
    }

    // ------------ Modification ------------

    /**
     * Set inheritance precursor
     */
    fun setInheritancePrecursor(aGenParmDef: BmmParameterType) {
        inheritancePrecursor = aGenParmDef
    }
}
