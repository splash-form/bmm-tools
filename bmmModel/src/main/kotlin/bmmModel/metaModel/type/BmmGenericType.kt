package org.splashform.bmmModel.metaModel.type

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.feature.BmmConstant
import org.splashform.bmmModel.metaModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaModel.feature.BmmProperty
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.feature.BmmProcedure
import org.splashform.bmmModel.metaModel.feature.BmmSingleton
import org.splashform.bmmModel.metaModel.feature.BmmUnitaryProperty
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import kotlin.collections.component1
import kotlin.collections.component2

/**
 * Meta-type based on a non-container generic class, e.g. `Packet<Header>`.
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
            append(BmmSyntaxDefinitions.GENERIC_LEFT_DELIM)
            append(genericParameters.joinToString(", ") { p -> p.typeName })
            append(BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM)
        }

    /**
     * Signature form of the type, which for generics includes generic parameter constrainer types
     * E.g. "Interval<T:Ordered>"
     */
    override val typeSignature: String
        get() = buildString {
            append(definingClass.name)
            append(BmmSyntaxDefinitions.GENERIC_LEFT_DELIM)
            append(genericParameters.joinToString(", ") { p -> p.typeSignature })
            append(BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM)
            append(valueConstraintSignature)
        }

    override fun typeSignatureAssociatedClass (formatterFunc: (BmmClass) -> String): String {
        return buildString {
            append(formatterFunc(definingClass))
            append(BmmSyntaxDefinitions.GENERIC_LEFT_DELIM)
            append(genericParameters.joinToString(", ") { p -> p.typeSignatureAssociatedClass (formatterFunc) })
            append(BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM)
            append(valueConstraintSignature)
        }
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
     * List of all features defined by this entity, with type substitutions applied
     */
    override val features: Map<String, BmmFeature>
        get() = propertiesSubstituted(definingClass.features)

    /**
     * List of all features of an instance of this entity, with type substitutions applied
     */
    override val flatFeatures: Map<String, BmmFeature>
        get() = propertiesSubstituted(definingClass.asFlat().features)

    // ------------ Status Report ------------

    override val isAbstract: Boolean
        get() = definingClass.isAbstract || genericParameters.any { it.isAbstract }

    override val hasSubtypes: Boolean
        get() = definingClass.hasDescendants() || genericParameters.any { it.hasSubtypes }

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
    private fun propertiesSubstituted(feats: Map<String, BmmFeature>): Map<String, BmmFeature> {
        val result = mutableMapOf<String, BmmFeature>()
        val substitutions = genericSubstitutions

        feats
            .forEach { (key, value) ->
                val featType = value.bmmType

                // Check if the property type is a formal generic parameter (e.g., T, U)
                // and if we have a concrete substitution for it
                if (featType is BmmParameterType) {
                    val substitution = substitutions[featType.name]
                    if (substitution != null) {
                        // Create a new feature with the substituted type
                        var newFeat: BmmFeature? = null
                        when {
                            value is BmmProperty ->
                                newFeat = BmmUnitaryProperty(value, substitution)

                            value is BmmFunction ->
                                newFeat = BmmFunction(value, featType.name,substitution)

                            value is BmmProcedure ->
                                newFeat = BmmProcedure(value, featType.name, substitution)

                            value is BmmConstant ->
                                newFeat = BmmConstant(value, substitution)

                            value is BmmSingleton ->
                                newFeat = BmmSingleton( value, substitution)
                        }
                        newFeat!!.setIsSynthesisedGeneric()
                        result[newFeat.name] = newFeat

                    } else
                        // No substitution available, keep original
                        result[key] = value
                } else
                    // Not a parameter type, keep original
                    result[key] = value
            }
        return result
    }
}
