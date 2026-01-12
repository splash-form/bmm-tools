package bmmModel.type

import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmGenericClass
import bmmModel.feature.BmmProperty
import bmmModel.feature.BmmConstant
import bmmModel.feature.BmmUnitaryProperty

/**
 * Meta-type based on a non-container generic class, e.g. `Packet<Header>`.
 *
 * Converted from Eiffel BMM_GENERIC_TYPE class.
 */
class BmmGenericType(aClass: BmmGenericClass) : BmmModelType(aClass) {

    // ------------ Access ------------

    override val definingClass: BmmGenericClass = aClass

    /**
     * Generic parameters of the root_type in this type specifier.
     * The order must match the order of the owning class's formal generic parameter declarations.
     */
    val genericParameters: MutableList<BmmUnitaryType> = mutableListOf()

    // ------------ Identification ------------

    /**
     * Full name of the type including generic parameters
     */
    override val typeName: String
        get() = buildString {
            append(definingClass.name)
            append(BmmDefinitions.GENERIC_LEFT_DELIM)
            genericParameters.forEachIndexed { index, param ->
                append(param.typeName)
                if (index < genericParameters.size - 1) {
                    append(BmmDefinitions.GENERIC_SEPARATOR)
                }
            }
            append(BmmDefinitions.GENERIC_RIGHT_DELIM)
        }

    /**
     * Signature form of the type, which for generics includes generic parameter constrainer types
     * E.g. "Interval<T:Ordered>"
     */
    override val typeSignature: String
        get() = buildString {
            append(definingClass.name)
            append(BmmDefinitions.GENERIC_LEFT_DELIM)
            genericParameters.forEachIndexed { index, param ->
                append(param.typeSignature)
                if (index < genericParameters.size - 1) {
                    append(BmmDefinitions.GENERIC_SEPARATOR)
                }
            }
            append(BmmDefinitions.GENERIC_RIGHT_DELIM)
        }

    // ------------ Access ------------

    /**
     * Completely flattened list of type names
     * e.g. "HASH_TABLE <LINKED_LIST <STRING>, STRING>" => <<"HASH_TABLE", "LINKED_LIST", "STRING", "STRING">>
     */
    override val flattenedTypeList: List<String>
        get() {
            val result = mutableListOf(definingClass.name)
            genericParameters.forEach { param ->
                result.addAll(param.flattenedTypeList)
            }
            return result
        }

    /**
     * List of generic parameter substitutions, keyed by formal parameter name, e.g. 'T', 'U'
     */
    val genericSubstitutions: Map<String, BmmEffectiveType>
        get() {
            val result = mutableMapOf<String, BmmEffectiveType>()
            val formalParams = definingClass.genericParameters.values.toList()
            genericParameters.forEachIndexed { index, param ->
                if (param !is BmmParameterType && index < formalParams.size) {
                    if (param is BmmEffectiveType) {
                        result[formalParams[index].name] = param
                    }
                }
            }
            return result
        }

    /**
     * List of all properties defined by this entity, with type substitutions applied
     */
    override val properties: Map<String, BmmProperty>
        get() = propertiesSubstituted(definingClass.properties)

    /**
     * List of all properties of an instance of this entity, with type substitutions applied
     */
    override val flatProperties: Map<String, BmmProperty>
        get() = propertiesSubstituted(definingClass.flatProperties)

    /**
     * List of all properties defined by this entity, with type substitutions applied
     */
    override val constants: Map<String, BmmConstant>
        get() = definingClass.constants

    // ------------ Status Report ------------

    override val isAbstract: Boolean
        get() = definingClass.isAbstract || genericParameters.any { it.isAbstract }

    override val hasSubtypes: Boolean
        get() = definingClass.hasDescendants || genericParameters.any { it.hasSubtypes }

    /**
     * True if there is at least one substituted parameter in this type
     */
    val isPartiallyClosed: Boolean
        get() = genericParameters.any { it !is BmmParameterType }

    /**
     * True if all parameters are substituted in this type
     */
    val isClosed: Boolean
        get() = genericParameters.all { it !is BmmParameterType }

    /**
     * True if there is any occurrence of [aGenTypeName] in the type structure
     */
    override fun hasFormalGenericType(aGenTypeName: String): Boolean {
        return genericParameters.any { param ->
            (param is BmmParameterType && param.name == aGenTypeName) ||
                    param.hasFormalGenericType(aGenTypeName)
        }
    }

    // ------------ Factory ------------

    /**
     * Create a copy of this type object
     */
    override fun createDuplicate(): BmmGenericType {
        val result = BmmGenericType(definingClass)
        genericParameters.forEach { param ->
            result.addGenericParameter(param.createDuplicate() as BmmUnitaryType)
        }
        return result
    }

    // ------------ Modification ------------

    /**
     * Substitute any occurrence of [aGenTypeName] in the type structure with [aSubType]
     */
    override fun substituteFormalGenericType(aGenTypeName: String, aSubType: BmmType) {
        if (aSubType is BmmEffectiveType) {
            genericParameters.forEachIndexed { index, param ->
                if (param is BmmParameterType && param.name == aGenTypeName) {
                    genericParameters[index] = aSubType
                } else {
                    param.substituteFormalGenericType(aGenTypeName, aSubType)
                }
            }
        }
    }

    /**
     * Add a generic parameter
     */
    fun addGenericParameter(aGenParm: BmmUnitaryType) {
        genericParameters.add(aGenParm)
    }

    // ------------ Implementation ------------

    /**
     * Process props by substituting those with open generic property type with any
     * substitution available.
     *
     * For properties whose type is a formal generic parameter (BmmParameterType),
     * if there is a concrete substitution available in genericSubstitutions,
     * create a new BmmUnitaryProperty with the substituted type.
     */
    private fun propertiesSubstituted(props: Map<String, BmmProperty>): Map<String, BmmProperty> {
        val result = mutableMapOf<String, BmmProperty>()
        val substitutions = genericSubstitutions

        for ((key, prop) in props) {
            val propType = prop.bmmType

            // Check if the property type is a formal generic parameter (e.g., T, U)
            // and if we have a concrete substitution for it
            if (propType is BmmParameterType) {
                val substitution = substitutions[propType.name]
                if (substitution != null) {
                    // Create a new property with the substituted type
                    val newProp = BmmUnitaryProperty(prop, substitution)
                    newProp.setIsSynthesisedGeneric()
                    result[newProp.name] = newProp
                } else {
                    // No substitution available, keep original
                    result[key] = prop
                }
            } else {
                // Not a parameter type, keep original
                result[key] = prop
            }
        }

        return result
    }
}
