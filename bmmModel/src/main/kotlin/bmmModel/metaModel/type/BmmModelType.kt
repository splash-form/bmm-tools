package org.splashform.bmmModel.metaModel.type

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmValueSetSpec
import org.splashform.bmmModel.metaModel.feature.BmmConstant
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.feature.BmmProcedure
import org.splashform.bmmModel.metaModel.feature.BmmProperty
import org.splashform.bmmModel.metaModel.feature.BmmSingleton
import org.splashform.bmmModel.metaModel.feature.BmmUnitaryProperty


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
     * List of all features defined by this entity, with generic substitutions applied
     * ([substitutedFeatures]).
     */
    override val features: Map<String, BmmFeature>
        get() = substitutedFeatures(definingClass.features)

    /**
     * List of all features of an instance of this entity, with generic substitutions applied
     * ([substitutedFeatures]).
     */
    override val flatFeatures: Map<String, BmmFeature>
        get() = substitutedFeatures(definingClass.asFlat().features)

    // ------------ Generic substitution ------------

    /**
     * The substitutions of the formal generic parameters of [definingClass], keyed by their names;
     * none for a non-generic type.
     */
    open val genericSubstitutions: Map<String, BmmUnitaryType>
        get() = emptyMap()

    /**
     * The substitutions of the formal generic parameters of [definingClass] and of each of its
     * ancestors, keyed by class name, then by parameter name: those of this type, then, for each
     * generic inheritance parent, its actual parameters with those substitutions applied. E.g. for
     * `DV_INTERVAL<T>` in `REFERENCE_RANGE<T: DV_ORDERED>`, the `T` of both `DV_INTERVAL` and
     * (through `DV_INTERVAL<T: DV_ORDERED>` inheriting `Interval<T>`) `Interval` is the `T` of
     * `REFERENCE_RANGE`. A class reached twice keeps its first substitutions.
     */
    val ancestrySubstitutions: Map<String, Map<String, BmmUnitaryType>>
        get() = mutableMapOf<String, Map<String, BmmUnitaryType>>().also { it ->
            addAncestrySubstitutions(definingClass, genericSubstitutions, it)
        }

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

    // ------------ Implementation ------------

    private fun addAncestrySubstitutions(bmmClass: BmmClass, substitutions: Map<String, BmmUnitaryType>,
                                         result: MutableMap<String, Map<String, BmmUnitaryType>>) {
        if (bmmClass.name in result)
            return
        result[bmmClass.name] = substitutions
        bmmClass.inheritanceParents.values.forEach { it ->
            val parentSubstitutions = when (it) {
                is BmmGenericType -> it.definingClass.genericParameters.entries.zip(it.genericParameters)
                    .map { (formal, actual) -> formal to substitutedType(actual, substitutions) }
                    .filter { (formal, actual) -> actual !== formal.value }
                    .associate { (formal, actual) -> formal.key to actual }
                else -> emptyMap()
            }
            addAncestrySubstitutions(it.definingClass, parentSubstitutions, result)
        }
    }

    /**
     * [type], an actual generic parameter, with the formal parameters in it replaced according to
     * [substitutions]; [type] itself if nothing in it is replaced.
     */
    private fun substitutedType(type: BmmUnitaryType, substitutions: Map<String, BmmUnitaryType>): BmmUnitaryType = when {
        substitutions.isEmpty() -> type
        type is BmmParameterType -> substitutions[type.name] ?: type
        type is BmmGenericType -> BmmGenericType(type.definingClass).also { it ->
            type.genericParameters.forEach { param -> it.addGenericParameter(substitutedType(param, substitutions)) }
        }
        else -> type
    }

    /**
     * [feats], each of a formal generic parameter type of the class declaring it (its scope)
     * replaced by a copy of it of the type substituted for that parameter ([ancestrySubstitutions]),
     * if any: e.g. `lower` of `DV_INTERVAL<T>`, declared `lower: T` in `Interval<T: Ordered>`, of
     * the `T` of `DV_INTERVAL` (`T: DV_ORDERED`), whose features are those of `DV_ORDERED`.
     */
    private fun substitutedFeatures(feats: Map<String, BmmFeature>): Map<String, BmmFeature> {
        val substitutions = ancestrySubstitutions
        if (substitutions.values.all { it -> it.isEmpty() })
            return feats
        return feats.mapValues { (_, feature) ->
            val featType = feature.bmmType
            val substitution = if (featType is BmmParameterType) feature.scopeOrNull?.let { it -> substitutions[it.name]?.get(featType.name) } else null
            when {
                featType !is BmmParameterType || substitution == null -> feature
                else -> substitutedFeature(feature, featType.name, substitution) ?: feature
            }
        }
    }

    /**
     * A copy of [feature], of the formal generic parameter type [paramName], of type [substitution];
     * null for a kind of feature not copied.
     */
    private fun substitutedFeature(feature: BmmFeature, paramName: String, substitution: BmmUnitaryType): BmmFeature? {
        val result = when (feature) {
            is BmmProperty -> BmmUnitaryProperty(feature, substitution)
            is BmmFunction -> BmmFunction(feature, paramName, substitution)
            is BmmProcedure -> BmmProcedure(feature, paramName, substitution)
            is BmmConstant -> BmmConstant(feature, substitution)
            is BmmSingleton -> BmmSingleton(feature, substitution)
            else -> null
        }
        result?.setIsSynthesisedGeneric()
        return result
    }
}
