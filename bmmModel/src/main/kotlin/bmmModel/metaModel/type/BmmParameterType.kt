package org.splashform.bmmModel.metaModel.type

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.definitions.BasicDefinitions
import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.metaClass.BmmClass


/**
 * Definition of a generic parameter in a class definition of a generic type.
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
     * Name of base generator class, i.e. excluding any generic parts if present
     */
    override val typeBaseName: String
        get() = typeName

    /**
     * Signature form of the type, which for generics includes generic parameter constrainer types
     * E.g. "T:Ordered"; only the constraint stated, not one inherited ([flattenedConformsToType]),
     * as in the source of the class.
     */
    override val typeSignature: String
        get() {
            val constraint = typeConstraint
            return if (constraint != null)
                "$name${BmmSyntaxDefinitions.GENERIC_CONSTRAINT_DELIMITER}${constraint.typeName}"
            else
                name
        }

    override fun typeSignatureAssociatedClass (formatterFunc: (BmmClass) -> String): String {
        return name
    }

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
    override val features: Map<String, BmmFeature>
        get() = effectiveType.features

    /**
     * List of all features of an instance of this entity
     */
    override val flatFeatures: Map<String, BmmFeature>
        get() = effectiveType.flatFeatures

    // ------------ Status Report ------------

    override val hasSubtypes: Boolean
        get() = !isConstrained || effectiveType.hasSubtypes

    /**
     * True if this generic parameter has a type constraint
     */
    val isConstrained: Boolean = flattenedConformsToType != null

    /**
     * Generic parameters are not considered abstract
     */
    override val isAbstract: Boolean = false

    /**
     * Generic parameters are not considered primitive
     */
    override val isBuiltin: Boolean = false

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
