package org.splashform.bmmModel.metaModel.type

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmValueSetSpec
import org.splashform.bmmModel.metaModel.feature.BmmAbstractProperty
import org.splashform.bmmModel.metaModel.feature.BmmConstant
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmRoutine
import org.splashform.bmmModel.metaModel.feature.BmmIndexedContainerProperty
import org.splashform.bmmModel.metaModel.feature.BmmContainerProperty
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
     * [substitutions] ([substitutedType]).
     */
    private fun substitutedType(type: BmmUnitaryType, substitutions: Map<String, BmmUnitaryType>): BmmUnitaryType =
        substitutedType(type as BmmType, substitutions) as BmmUnitaryType

    /**
     * [type] with the formal generic parameters in it, at any depth (`T`, `VERSION<T>`,
     * `List<VERSION<T>>`), replaced according to [substitutions]; [type] itself if nothing in it
     * is replaced.
     */
    private fun substitutedType(type: BmmType, substitutions: Map<String, BmmUnitaryType>): BmmType {
        if (substitutions.isEmpty())
            return type
        return when (type) {
            is BmmParameterType -> substitutions[type.name] ?: type
            is BmmGenericType -> {
                val params = type.genericParameters.map { it -> substitutedType(it, substitutions) }
                when {
                    params.indices.all { it -> params[it] === type.genericParameters[it] } -> type
                    else -> BmmGenericType(type.definingClass).also { it -> params.forEach { param -> it.addGenericParameter(param) } }
                }
            }
            is BmmIndexedContainerType -> {
                // the index type, a simple type, has no parameters
                val itemType = substitutedType(type.itemType, substitutions)
                if (itemType === type.itemType) type else BmmIndexedContainerType(itemType, type.indexType, type.containerClass)
            }
            is BmmContainerType -> {
                val itemType = substitutedType(type.itemType, substitutions)
                if (itemType === type.itemType) type else BmmContainerType(itemType, type.containerClass)
            }
            else -> type
        }
    }

    /**
     * [feats], each whose type (or, for a routine, the type of a parameter) has in it formal
     * generic parameters of the class declaring it (its scope) replaced by a copy of it with the
     * types substituted for those parameters ([ancestrySubstitutions]), if any: e.g. `lower` of
     * `DV_INTERVAL<T>`, declared `lower: T` in `Interval<T: Ordered>`, of the `T` of `DV_INTERVAL`
     * (`T: DV_ORDERED`), whose features are those of `DV_ORDERED`; `all_versions` of
     * `VERSIONED_COMPOSITION`, declared `List<VERSION<T>>` in `VERSIONED_OBJECT<T>`, which it
     * inherits as `VERSIONED_OBJECT<COMPOSITION>`, of `List<VERSION<COMPOSITION>>`.
     */
    private fun substitutedFeatures(feats: Map<String, BmmFeature>): Map<String, BmmFeature> {
        val substitutions = ancestrySubstitutions
        if (substitutions.values.all { it -> it.isEmpty() })
            return feats
        return feats.mapValues { (_, feature) ->
            val classSubstitutions = feature.scopeOrNull?.let { it -> substitutions[it.name] }.orEmpty()
            when {
                classSubstitutions.isEmpty() -> feature
                else -> substitutedFeature(feature) { it -> substitutedType(it, classSubstitutions) } ?: feature
            }
        }
    }

    /**
     * A copy of [feature] with its type, and those of its parameters if a routine, substituted by
     * [substitute]; null if none of them is changed, or for a kind of feature not copied.
     */
    private fun substitutedFeature(feature: BmmFeature, substitute: (BmmType) -> BmmType): BmmFeature? {
        val type = substitute(feature.bmmType)
        val paramsChanged = (feature as? BmmRoutine)?.parameters?.values?.any { it -> substitute(it.bmmType) !== it.bmmType } ?: false
        if (type === feature.bmmType && !paramsChanged)
            return null
        val result: BmmFeature? = when (feature) {
            is BmmProperty -> when (type) {
                is BmmIndexedContainerType -> BmmIndexedContainerProperty(feature.name, feature.documentation, type, feature.isNullable)
                is BmmContainerType -> BmmContainerProperty(feature.name, feature.documentation, type, feature.isNullable)
                is BmmUnitaryType -> BmmUnitaryProperty(feature.name, feature.documentation, type, feature.isNullable)
                else -> null
            }?.also { it -> it.scope = feature.scope }
            is BmmFunction -> BmmFunction(feature, substitute)
            is BmmProcedure -> BmmProcedure(feature, substitute)
            is BmmAbstractProperty -> BmmAbstractProperty(feature.name, feature.documentation, type).also { it -> it.scope = feature.scope }
            is BmmConstant -> BmmConstant(feature, type)
            is BmmSingleton -> BmmSingleton(feature, type)
            else -> null
        }
        result?.setIsSynthesisedGeneric()
        return result
    }
}
