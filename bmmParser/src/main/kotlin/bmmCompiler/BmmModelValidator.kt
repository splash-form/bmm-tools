package org.splashform.bmmCompiler

import org.splashform.bmmModel.definitions.BasicDefinitions
import org.splashform.bmmModel.metaModel.feature.BmmAbstractProperty
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.feature.BmmProperty
import org.splashform.bmmModel.metaModel.feature.BmmRoutine
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.metaModel.statement.BmmAssertion
import org.splashform.bmmModel.metaModel.type.BmmContainerType
import org.splashform.bmmModel.metaModel.type.BmmFunctionType
import org.splashform.bmmModel.metaModel.type.BmmGenericType
import org.splashform.bmmModel.metaModel.type.BmmIndexedContainerType
import org.splashform.bmmModel.metaModel.type.BmmModelType
import org.splashform.bmmModel.metaModel.type.BmmParameterType
import org.splashform.bmmModel.metaModel.type.BmmProcedureType
import org.splashform.bmmModel.metaModel.type.BmmRoutineType
import org.splashform.bmmModel.metaModel.type.BmmSimpleType
import org.splashform.bmmModel.metaModel.type.BmmTupleType
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.bmmModel.metaModel.type.BmmUnitaryType
import org.splashform.bmmModel.metaModel.type.BmmUnitType
import org.splashform.elModel.expression.ElExpression
import org.splashform.grammarUtils.logger.CompileStatusReporter
import org.splashform.util.BmmBuilderException
import kotlin.collections.component1
import kotlin.collections.component2

class BmmModelValidator (bmmModel: BmmModel, errorReporter: CompileStatusReporter) {

    private val bmmModel: BmmModel = bmmModel
    private val errorReporter: CompileStatusReporter = errorReporter

    fun validate() {
        try {
            bmmModel.classDefinitions.forEach { (name, cl) ->
                if (cl is BmmGenericClass)
                    validateGenericClass(cl)

                validateConformance(cl)

                validateAssertions(cl)
            }
        } catch (e: BmmBuilderException) {
            // the statuses reported are logged by the builder of the model, once validated
        }
    }

    fun validateGenericClass(cl: BmmGenericClass) {
        if (cl.genericParameters.isEmpty())
            reportError(cl, cl.sourceLine, "class is generic but has no generic parameters")
    }

    /**
     * Validate each class against its inheritance parents:
     *  - the generic parameters of a generic parent type must match in number, and conform to the
     *    formal generic parameters (i.e. constraints) of the parent class;
     *  - each feature of the class that redefines a feature of the (flattened) parent class must be of
     *    the same kind (property / constant / singleton vs routine), and its type (for a routine, its
     *    signature) must conform covariantly to that of the parent feature, with the parent's formal generic
     *    parameters replaced by the actual parameters of the parent type, e.g. for
     *    `class StringList inherit List<String>`, `List.first: T` is treated as `first: String`.
     */
    fun validateConformance(cl: BmmClass) {
        // The builder creates a new unconstrained BmmParameterType for each use of a formal parameter name
        // in a type; map these back to the class's declared formal parameters, so their constraints are known
        val classParams: Map<String, BmmUnitaryType> = (cl as? BmmGenericClass)?.genericParameters ?: emptyMap()

        cl.inheritanceParents.values.forEach { inhParent ->
            val parentClass = inhParent.definingClass
            val inhParentLine = cl.inheritanceParentLine(inhParent.typeName)

            // map of parent class formal generic parameter names to actual parameters in inheritance parent type
            var substitutions: Map<String, BmmUnitaryType> = emptyMap()

            if (inhParent is BmmGenericType) {
                val formalParams = inhParent.definingClass.genericParameters.values.toList()
                val actualParams = inhParent.genericParameters.map { substituted(it, classParams) as BmmUnitaryType }
                if (formalParams.size != inhParent.genericParameters.size)
                    reportError(cl, inhParentLine, "inheritance parent ${inhParent.typeName} has ${inhParent.genericParameters.size} " +
                            "generic parameter(s); class ${parentClass.name} requires ${formalParams.size}")

                // check against the formal parameter's constraint (or Any) rather than the formal parameter
                // itself, since an open actual parameter may have a different name, e.g. Map<K, V> is_a Container<V>
                formalParams.zip(actualParams).forEach { (formalParam, actualParam) ->
                    if (!typeConforms(actualParam, formalParam.effectiveType))
                        reportError(cl, inhParentLine, "generic parameter ${actualParam.typeName} of inheritance parent " +
                                "${inhParent.typeName} does not conform to ${formalParam.typeSignature}")
                }
                substitutions = formalParams.map { it.name }.zip(actualParams).toMap()
            }

            cl.features.values.forEach { feature ->
                if (feature.override != null)
                    validateFeatureConformance(cl, feature, feature.override!!, classParams, substitutions, inhParent)
            }
        }
    }

    /**
     * Validate that [feature] of [cl] validly redefines [parentFeature] inherited via [inhParent]; formal
     * parameters in [feature] are resolved via [classParams], and those in [parentFeature] via [substitutions].
     */
    private fun validateFeatureConformance(cl: BmmClass, feature: BmmFeature, parentFeature: BmmFeature,
                                           classParams: Map<String, BmmUnitaryType>,
                                           substitutions: Map<String, BmmUnitaryType>, inhParent: BmmModelType) {
        val context = "feature '${feature.name}' redefined from ${inhParent.typeName}"
        val featureLine = if (feature.sourceLine > 0) feature.sourceLine else cl.sourceLine
        when {
            (feature is BmmFunction && feature.parameters.isEmpty() || feature is BmmProperty) && parentFeature is BmmAbstractProperty -> {
                val featureType = substituted(feature.bmmType, classParams)
                val parentType = substituted(parentFeature.bmmType, substitutions)
                if (!typeConforms(featureType, parentType))
                    reportError(cl, featureLine, "$context: type ${featureType.typeName} does not conform to " +
                            "inherited abstract property type ${parentType.typeName}")
            }

            feature is BmmRoutine && parentFeature is BmmRoutine -> {
                val signature = substituted(feature.signature, classParams)
                val parentSignature = substituted(parentFeature.signature, substitutions)
                if (!typeConforms(signature, parentSignature))
                    reportError(cl, featureLine, "$context: signature ${signature.typeName} does not conform to " +
                            "inherited signature ${parentSignature.typeName}")
            }

            feature !is BmmRoutine && parentFeature !is BmmRoutine -> {
                val featureType = substituted(feature.bmmType, classParams)
                val parentType = substituted(parentFeature.bmmType, substitutions)
                if (!typeConforms(featureType, parentType))
                    reportError(cl, featureLine, "$context: type ${featureType.typeName} does not conform to " +
                            "inherited type ${parentType.typeName}")
            }

            else ->
                reportError(cl, featureLine, "$context: cannot redefine ${parentFeature.javaClass.simpleName} " +
                        "as ${feature.javaClass.simpleName}")
        }
    }

    /**
     * True if [aChildType] conforms to [aParentType], i.e. a value of [aChildType] can be used wherever
     * [aParentType] is expected. Rules:
     *  - every type conforms to `Any`;
     *  - container types are treated as the equivalent generic type of their container class,
     *    e.g. `List<Person>`, `Hash<String, Person>` (index type first);
     *  - a formal parameter type conforms to another only if it has the same name (BMML does not allow
     *    formal parameters to be renamed in descendants, only further constrained);
     *  - any other type conforms to a formal parameter type if it conforms to that parameter's
     *    constrainer type (always true if unconstrained);
     *  - a model type conforms to a simple type if its class is, or inherits from, the parent's class;
     *  - a model type conforms to a generic type if it has an ancestor type of the parent's class (obtained
     *    by following inheritance, substituting open generic parameters by name, so that e.g. `Map<String, Integer>`
     *    with `Map<K, V> is_a Container<V>` maps to `Container<Integer>`, and `StringList` inheriting
     *    `List<String>` maps to `List<String>`), whose generic parameters conform to those of the parent
     *    type (covariantly);
     *  - a tuple type conforms to another if it has at least as many item types, and each of its item types
     *    that has a counterpart in the parent conforms to it, i.e. the child may only add trailing items;
     *  - routine types of the same kind conform if they have the same number of arguments, and their
     *    argument types and (for functions) result types conform covariantly, as in Eiffel.
     */
    fun typeConforms(aChildType: BmmType, aParentType: BmmType): Boolean {
        val childType = if (aChildType is BmmContainerType) containerAsGenericType(aChildType) else aChildType
        val parentType = if (aParentType is BmmContainerType) containerAsGenericType(aParentType) else aParentType

        var result: Boolean = false

        when {
            isAnyType(parentType) ->
                result = true

            parentType is BmmParameterType -> {
                result = when (childType) {
                    is BmmParameterType ->
                        childType.name == parentType.name
                    else -> {
                        val constraintType = parentType.flattenedConformsToType
                        constraintType == null || typeConforms(childType, constraintType)
                    }
                }
            }

            childType is BmmParameterType ->
                result = typeConforms(childType.effectiveType, parentType)

            childType is BmmModelType && parentType is BmmSimpleType ->
                result = classConforms(childType.definingClass, parentType.definingClass)

            childType is BmmModelType && parentType is BmmGenericType -> {
                val ancType = ancestorType(childType, parentType.definingClass.name)
                result = ancType is BmmGenericType &&
                        typeListConforms(ancType.genericParameters, parentType.genericParameters)
            }

            childType is BmmTupleType && parentType is BmmTupleType ->
                result = childType.itemTypes.size >= parentType.itemTypes.size &&
                        typeListConforms(childType.itemTypes.take(parentType.itemTypes.size), parentType.itemTypes)

            // argument and result types are covariant (Eiffel semantics)
            childType is BmmFunctionType && parentType is BmmFunctionType ->
                result = typeListConforms(argumentTypes(childType), argumentTypes(parentType)) &&
                        typeConforms(childType.resultType, parentType.resultType)

            childType is BmmProcedureType && parentType is BmmProcedureType ->
                result = typeListConforms(argumentTypes(childType), argumentTypes(parentType))

            childType is BmmUnitType && parentType is BmmUnitType ->
                result = true
        }
        return result
    }

    // ------------ Implementation ------------

    private fun isAnyType(bmmType: BmmType): Boolean =
        bmmType is BmmSimpleType && bmmType.definingClass.name.equals(BasicDefinitions.ANY_TYPE_NAME, ignoreCase = true)

    private fun classConforms(childClass: BmmClass, parentClass: BmmClass): Boolean =
        childClass.name == parentClass.name || childClass.hasAncestor(parentClass.name)

    /**
     * True if the two type lists have the same length, and each type in [childTypes] conforms
     * to the corresponding type in [parentTypes].
     */
    private fun typeListConforms(childTypes: List<BmmType>, parentTypes: List<BmmType>): Boolean =
        childTypes.size == parentTypes.size &&
                childTypes.zip(parentTypes).all { (childType, parentType) -> typeConforms(childType, parentType) }

    private fun argumentTypes(routineType: BmmRoutineType): List<BmmType> =
        routineType.argumentTypes?.itemTypes ?: emptyList()

    /**
     * Express a container type as the equivalent generic type of its container class, e.g. `List<Person>`;
     * for an indexed container, the index type is the first generic parameter, e.g. `Hash<String, Person>`.
     */
    private fun containerAsGenericType(containerType: BmmContainerType): BmmGenericType {
        val result = BmmGenericType(containerType.containerClass)
        if (containerType is BmmIndexedContainerType)
            result.addGenericParameter(containerType.indexType)
        result.addGenericParameter(containerType.itemType)
        return result
    }

    /**
     * Find the type of class [ancClassName] that [bmmType] conforms to via inheritance, with any
     * formal generic parameters in inherited types substituted by name with the actual generic parameters of
     * [bmmType], regardless of position, e.g. for `class Map<K, V> is_a Container<V>`, the ancestor type
     * `Container` of `Map<String, Person>` is `Container<Person>`. Returns [bmmType] itself if it is of class
     * [ancClassName], or null if there is no such ancestor.
     */
    private fun ancestorType(bmmType: BmmModelType, ancClassName: String): BmmModelType? {
        if (bmmType.definingClass.name == ancClassName)
            return bmmType

        val substitutions: Map<String, BmmUnitaryType> =
            if (bmmType is BmmGenericType)
                bmmType.definingClass.genericParameters.keys.zip(bmmType.genericParameters).toMap()
            else
                emptyMap()

        bmmType.definingClass.inheritanceParents.values.forEach { parentType ->
            val result = ancestorType(substituted(parentType, substitutions) as BmmModelType, ancClassName)
            if (result != null)
                return result
        }
        return null
    }

    /**
     * Copy of [bmmType] with formal generic parameters replaced according to [substitutions]
     * (all replaced simultaneously); [bmmType] itself is not modified.
     */
    private fun substituted(bmmType: BmmType, substitutions: Map<String, BmmUnitaryType>): BmmType =
        when {
            substitutions.isEmpty() ->
                bmmType

            bmmType is BmmParameterType ->
                substitutions[bmmType.name] ?: bmmType

            bmmType is BmmGenericType -> {
                val result = BmmGenericType(bmmType.definingClass)
                bmmType.genericParameters.forEach {
                    result.addGenericParameter(substituted(it, substitutions) as BmmUnitaryType)
                }
                result
            }

            bmmType is BmmIndexedContainerType ->
                BmmIndexedContainerType(substituted(bmmType.itemType, substitutions) as BmmUnitaryType,
                    bmmType.indexType, bmmType.containerClass)

            bmmType is BmmContainerType ->
                BmmContainerType(substituted(bmmType.itemType, substitutions) as BmmUnitaryType, bmmType.containerClass)

            bmmType is BmmTupleType ->
                BmmTupleType(bmmType.itemTypes.map { substituted(it, substitutions) })

            bmmType is BmmFunctionType -> {
                val resultType = substituted(bmmType.resultType, substitutions)
                val argTypes = bmmType.argumentTypes
                if (argTypes != null)
                    BmmFunctionType(substituted(argTypes, substitutions) as BmmTupleType, resultType)
                else
                    BmmFunctionType(resultType)
            }

            bmmType is BmmProcedureType -> {
                val argTypes = bmmType.argumentTypes
                if (argTypes != null)
                    BmmProcedureType(substituted(argTypes, substitutions) as BmmTupleType)
                else
                    BmmProcedureType()
            }

            else -> bmmType
        }

    /**
     * Validate the assertions of a class.
     */
    fun validateAssertions(cl: BmmClass) {
        // pre- and post conditions
        cl.features.values.forEach { feature ->
            if (feature is BmmRoutine) {
                feature.preConditions.forEach { cond ->
                    validateExpression (cond.expression)
                }
                feature.postConditions.forEach { cond ->
                    validateExpression (cond.expression)
                }
            }
        }
        cl.invariants.values.forEach { inv ->
            validateExpression (inv.expression)
        }
    }

    /**
     * Validate all feature mentions exist; that operators are correctly used; that typing is consistent.
     */
    fun validateExpression(expr: ElExpression) {
        
    }

    private fun reportError (bmmClass: BmmClass, sourceLine: Int, msg: String) {
        errorReporter.reportError(bmmClass.metaTypeName, bmmClass.name, sourceLine, msg)
    }
}