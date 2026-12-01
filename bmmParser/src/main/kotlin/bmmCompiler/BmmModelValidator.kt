package org.splashform.bmmCompiler

import org.splashform.bmmModel.definitions.BasicDefinitions
import elModel.ElDefinitions
import elModel.metaModel.reference.ElForAll
import elModel.metaModel.reference.ElThereExists
import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.feature.BmmTaggedExpression
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumeration
import org.splashform.elModel.ElFeatureRef
import org.splashform.elModel.ElFunctionCall
import org.splashform.elModel.reference.ElLambdaCall
import org.splashform.elModel.expression.ElBinaryOperator
import org.splashform.elModel.expression.ElPredicate
import org.splashform.elModel.expression.ElTuple
import org.splashform.elModel.expression.ElUnaryOperator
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
import org.splashform.terminology.TerminologyAccess
import org.splashform.terminology.TerminologyEnv
import kotlin.collections.component1
import kotlin.collections.component2

/**
 * Whole-of-model validation of [bmmModel], reporting to [errorReporter]; the value-set
 * constraints of types (`«iso.iso_639-1»`) are checked against [terminology], if any (by default
 * that of [TerminologyEnv], if there is a terminology repository).
 */
class BmmModelValidator (bmmModel: BmmModel, errorReporter: CompileStatusReporter,
                         terminology: TerminologyAccess? = TerminologyEnv.availableAccess) {

    private val bmmModel: BmmModel = bmmModel
    private val errorReporter: CompileStatusReporter = errorReporter
    private val terminology: TerminologyAccess? = terminology

    fun validate() {
        try {
            bmmModel.classDefinitions.forEach { (name, cl) ->
                if (cl is BmmGenericClass)
                    validateGenericClass(cl)

                validateConformance(cl)

                validateAbstractFeatures(cl)

                validateAssertions(cl)

                validateValueConstraints(cl)
            }
        } catch (e: BmmBuilderException) {
            // the statuses reported are logged by the builder of the model, once validated
        }
    }

    fun validateGenericClass(cl: BmmGenericClass) {
        if (cl.genericParameters.isEmpty())
            reportError(cl, cl.sourceLine, "class is generic but has no generic parameters")
    }

    // ---- Abstract features ----

    /**
     * A class not declared abstract may have no abstract features in its flat form: abstract
     * properties, or abstract routines, its own or inherited and not redefined; an error if it has.
     */
    fun validateAbstractFeatures(cl: BmmClass) {
        if (cl.isAbstract)
            return
        val abstractFeatures = cl.asFlat().features.values.filter { it -> isAbstractFeature(it) }
        if (abstractFeatures.isNotEmpty())
            reportError(cl, cl.sourceLine, "class is not abstract but has abstract feature(s): " +
                    abstractFeatures.joinToString { it -> featureDescription(cl, it) })
    }

    private fun isAbstractFeature(feature: BmmFeature): Boolean =
        feature is BmmAbstractProperty || feature is BmmRoutine && feature.isAbstract

    /** The name of [feature], with the class it is inherited from, if not [cl]. */
    private fun featureDescription(cl: BmmClass, feature: BmmFeature): String {
        val owner = feature.scopeOrNull
        return if (owner == null || owner.name == cl.name) "'${feature.name}'" else "'${feature.name}' (from ${owner.name})"
    }

    // ---- Value-set constraints ----

    /**
     * Validate the value-set constraints of the types of the features of [cl] (e.g.
     * `prop language : CODE_PHRASE «iso.iso_639-1»`): each must be a namespace
     * `<issuer>.<code_namespace>` of the SPLASH terminology repository (a code system, code set or
     * value set of the issuer); a warning if not. Not checked if there is no repository.
     */
    fun validateValueConstraints(cl: BmmClass) {
        val terminology = terminology ?: return
        cl.features.values.forEach { feature ->
            constrainedTypes(feature.bmmType).forEach { type ->
                val spec = type.valueConstraint.toString()
                if (!terminology.isKnownNamespace(spec))
                    reportWarning(cl, if (feature.sourceLine > 0) feature.sourceLine else cl.sourceLine,
                        "feature '${feature.name}': «$spec» is not a code system, code set or value set " +
                                "(<issuer>.<code_namespace>) of the terminology repository")
            }
        }
    }

    /** The model types with a value-set constraint in [type], including its item and generic parameter types. */
    private fun constrainedTypes(type: BmmType): List<BmmModelType> =
        when (type) {
            is BmmGenericType -> listOfNotNull(type.takeIf { it -> it.valueConstraint != null }) + type.genericParameters.flatMap { it -> constrainedTypes(it) }
            is BmmModelType -> listOfNotNull(type.takeIf { it -> it.valueConstraint != null })
            is BmmContainerType -> constrainedTypes(type.itemType)
            else -> emptyList()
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

    // ------------ Assertions ------------

    /**
     * Validate the types of the assertions of a class (invariants, pre- and post-conditions),
     * whose names and operators were resolved when built ([BmmExpressionBuilderVisitor]): each
     * is a `Boolean`, and consistently typed ([validateExpression]). Mismatches are warnings.
     */
    fun validateAssertions(cl: BmmClass) {
        cl.features.values.filterIsInstance<BmmRoutine>().forEach { routine ->
            (routine.preConditions + routine.postConditions).forEach { it -> validateAssertion(cl, it) }
        }
        cl.invariants.values.forEach { it -> validateAssertion(cl, it) }
    }

    private fun validateAssertion(cl: BmmClass, assertion: BmmTaggedExpression) {
        val expr = assertion.expression
        val type = expr.knownType()
        if (type != null && !conforms(type, booleanType))
            reportWarning(cl, assertion.sourceLine, "assertion '${assertion.name}' is of type ${type.typeName}, not $BOOLEAN")
        validateExpression(cl, expr, assertion.sourceLine)
    }

    /**
     * Validate that the typing of [expr] (in an assertion of [cl], at [sourceLine]) is consistent,
     * down its operands, scopers and arguments: the arguments of each call conform to its
     * parameters, with the generic parameters of the type of its target substituted (`has (v: V)`
     * on `List<CAR>` takes a `CAR`); the operands of `=` and `≠` conform one way or the other; the
     * body of a `∀`/`∃` is a `Boolean`. Only what is resolved, of known type, is checked.
     */
    fun validateExpression(cl: BmmClass, expr: ElExpression, sourceLine: Int) {
        val validate: (ElExpression) -> Unit = { it -> validateExpression(cl, it, sourceLine) }
        when (expr) {
            is ElBinaryOperator -> {
                validate(expr.leftOperand)
                validate(expr.rightOperand)
                if (expr.isResolved)
                    validateOperator(cl, sourceLine, expr)
            }
            is ElUnaryOperator -> validate(expr.operand)
            is ElForAll, is ElThereExists -> {
                expr.scoper?.let { it -> validate(it) }
                val body = expr.agent.closedArgs.items.singleOrNull()?.item
                body?.let { it -> validate(it) }
                val bodyType = body?.knownType()
                if (bodyType != null && !conforms(bodyType, booleanType))
                    reportWarning(cl, sourceLine, "body of '${expr.name}' over '${expr.scoper?.reference()}' is of type ${bodyType.typeName}, not $BOOLEAN")
            }
            is ElFunctionCall -> {
                expr.scoper?.let { it -> validate(it) }
                expr.agent.closedArgs.items.forEach { it -> validate(it.item) }
                if (expr.isResolved) {
                    val targetType = expr.scoper?.knownType() ?: if (expr.scoper == null) cl.type else null
                    validateArguments(cl, sourceLine, "'${expr.name}'", expr.agent.functionDefinition, targetType,
                        expr.agent.closedArgs.items.map { it -> it.item })
                }
            }
            is ElLambdaCall -> {
                expr.args.items.forEach { it -> validate(it.item) }
                expr.signature?.argumentTypes?.itemTypes?.zip(expr.args.items)?.forEachIndexed { i, (paramType, arg) ->
                    val argType = arg.item.knownType()
                    if (paramType !is BmmFunctionType && argType != null && !conforms(argType, paramType))
                        reportWarning(cl, sourceLine, "argument ${i + 1} of lambda '${expr.name}' is of type ${argType.typeName}, " +
                            "which does not conform to ${paramType.typeName}")
                }
            }
            is ElFeatureRef -> expr.scoper?.let { it -> validate(it) }
            is ElPredicate -> validate(expr.operand)
            is ElTuple -> expr.items.forEach { it -> validate(it.item) }
            else -> { }
        }
    }

    /**
     * An infix operator: the operands of `=`, `≠` conform one way or the other; else the right
     * operand conforms to the parameter of the function bound.
     */
    private fun validateOperator(cl: BmmClass, sourceLine: Int, op: ElBinaryOperator) {
        val symbol = op.operator.symbols.first()
        val leftType = op.leftOperand.knownType()
        val rightType = op.rightOperand.knownType()
        when {
            symbol in EQUALITY_SPELLINGS -> {
                if (leftType != null && rightType != null && !conforms(leftType, rightType) && !conforms(rightType, leftType))
                    reportWarning(cl, sourceLine, "operands of '$symbol' are of types ${leftType.typeName} and ${rightType.typeName}, neither conforming to the other")
            }
            else ->
                validateArguments(cl, sourceLine, "operator '$symbol'", op.call.agent.functionDefinition, leftType, listOf(op.rightOperand))
        }
    }

    /**
     * Each of [args] of known type conforms to its parameter of [function] (called on a target
     * of [targetType], if known), with the generic parameters of [targetType] substituted. An
     * argument of a parameter of function type (an agent, e.g. of `for_all`) is not checked.
     */
    private fun validateArguments(cl: BmmClass, sourceLine: Int, description: String, function: BmmFunction,
                                  targetType: BmmType?, args: List<ElExpression>) {
        val substitutions = targetType?.let { it -> genericSubstitutions(it) } ?: emptyMap()
        function.parameters.values.zip(args).forEachIndexed { i, (param, arg) ->
            val paramType = substituted(param.bmmType, substitutions)
            val argType = arg.knownType()
            if (paramType !is BmmFunctionType && argType != null && !conforms(argType, paramType))
                reportWarning(cl, sourceLine, "argument ${i + 1} of $description is of type ${argType.typeName}, " +
                    "which does not conform to ${paramType.typeName}")
        }
    }

    /**
     * True if [childType] conforms to [parentType] ([typeConforms]), or would in an expression:
     * by numeric promotion (`Integer` to `Real`: they are unrelated in openEHR), or as an
     * enumeration to its underlying type, and back (a literal for an enumeration).
     */
    private fun conforms(childType: BmmType, parentType: BmmType): Boolean {
        val childName = (childType as? BmmModelType)?.definingClass?.name
        val parentName = (parentType as? BmmModelType)?.definingClass?.name
        return typeConforms(childType, parentType) ||
            (childName != null && parentName != null && (
                NUMERIC_PROMOTIONS[childName]?.contains(parentName) == true ||
                underlyingTypeName(childType) == parentName ||
                underlyingTypeName(parentType) == childName))
    }

    private fun underlyingTypeName(type: BmmType): String? =
        ((type as? BmmModelType)?.definingClass as? BmmEnumeration)?.underlyingTypeName

    /**
     * The actual types of the formal generic parameters of the class of [type] and of its
     * ancestors, by name (the nearest first): for `List<CAR>`, `V` (of `List`, and of
     * `Container`, which `List<V>` inherits from as `Container<V>`) is `CAR`.
     */
    private fun genericSubstitutions(type: BmmType): Map<String, BmmUnitaryType> {
        val modelType = (if (type is BmmContainerType) containerAsGenericType(type) else type) as? BmmModelType
        val result = mutableMapOf<String, BmmUnitaryType>()
        modelType?.let { it -> addGenericSubstitutions(it, result) }
        return result
    }

    private fun addGenericSubstitutions(type: BmmModelType, result: MutableMap<String, BmmUnitaryType>) {
        val substitutions: Map<String, BmmUnitaryType> =
            if (type is BmmGenericType) type.definingClass.genericParameters.keys.zip(type.genericParameters).toMap() else emptyMap()
        substitutions.forEach { (name, actual) -> result.putIfAbsent(name, actual) }
        type.definingClass.inheritanceParents.values.forEach { it ->
            (substituted(it, substitutions) as? BmmModelType)?.let { parent -> addGenericSubstitutions(parent, result) }
        }
    }

    /** The model's `Boolean`, or the placeholder if it has none. */
    private val booleanType: BmmType by lazy {
        bmmModel.classDefinitions[BOOLEAN]?.type ?: BmmBuiltins.booleanType
    }

    private fun reportWarning (bmmClass: BmmClass, sourceLine: Int, msg: String) {
        errorReporter.reportWarning(bmmClass.metaTypeName, bmmClass.name, sourceLine, msg)
    }

    companion object {
        private const val BOOLEAN = BmmBuiltins.BOOLEAN_TYPE_NAME

        /** The spellings of `=` and `≠`, whose operands may conform either way. */
        private val EQUALITY_SPELLINGS: Set<String> =
            ElDefinitions.operatorSpellings(ElDefinitions.SYM_EQUAL) + ElDefinitions.operatorSpellings(ElDefinitions.SYM_NOT_EQUAL)

        /** The numeric types each numeric type is promoted to in an expression, by class name. */
        private val NUMERIC_PROMOTIONS: Map<String, Set<String>> = mapOf(
            "Integer" to setOf("Integer64", "Real", "Double", "Decimal"),
            "Integer64" to setOf("Real", "Double", "Decimal"),
            "Real" to setOf("Double")
        )
    }

    private fun reportError (bmmClass: BmmClass, sourceLine: Int, msg: String) {
        errorReporter.reportError(bmmClass.metaTypeName, bmmClass.name, sourceLine, msg)
    }
}