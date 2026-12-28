package org.splashform.bmmModel.metaModel.model

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.definitions.BasicDefinitions
import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.definitions.BmmDefinitions
import org.splashform.bmmModel.metaModel.type.BmmTypeName
import org.splashform.bmmModel.metaModel.metaClass.*
import org.splashform.bmmModel.metaModel.feature.BmmAbstractProperty
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmProperty
import org.splashform.bmmModel.metaModel.feature.BmmRoutine
import org.splashform.bmmModel.metaModel.type.*
import org.splashform.bmmModel.modelAccess.AmmProfile
import org.splashform.bmmModel.util.BmmTypeNameParser
import org.splashform.bmmModel.util.BmmFeatureGraph
import org.splashform.grammarUtils.model.MultiplicityInterval
import kotlin.collections.component1
import kotlin.collections.component2

/**
 * Root of a BMM model, containing packages and class definitions.
 *
 * A 'Model' in SPLASH is considered to be the combination of the following two things
 *  * one top-level package, either domain-based (e.g. "healthcare", "finance", etc) or technical / infrastructure model,
 *    like "languages"
 *  * a publisher, e.g. org.openEHR, uk.gov.nhs
 *
 *  Domain based names like "healthcare" appear as "domain-healthcare" on the file-system, but are passed here without
 *  the "domain-" prefix.
 *
 *  Consequently, healthcare/org.openEHR is distinct from healthcare/uk.gov.nhs. Imports of lower
 *  level files from the 'foundation', 'representation', 'infrastructure' and other non-root packages may be from
 *  different publishers, i.e. org.openEHR:representation or org.hl7:representation could be imported into a file
 *  in org.openEHR:healthcare.
 *
 */
class BmmModel(issuer: String, modelName: String, release: String, documentation: String) :
    BmmModelElement(BmmSyntaxDefinitions.modelId(issuer, modelName), documentation), BmmPackageContainer {

    // ------------------- Access --------------------
    val issuer: String = issuer
    val modelName: String = modelName
    val release: String = release

    // derived combination of issuer:modelName
    val modelId: String
        get() = name

    val safeModelId: String = BmmSyntaxDefinitions.modelSafeId(issuer, modelName)

    /**
     * Set of rules, mappings, and other meta-info useful for certain users of a BmmModel.
     */
    var ammProfile: AmmProfile? = null

    /**
     * All classes in this model, including for used generic types,
     * keyed by type name (no spaces). Generate a key from a type name using `typeNameToClassKey`
     */
    val classDefinitions: MutableMap<String, BmmClass> = mutableMapOf()

    /**
     * Child packages, keyed by their names as written
     */
    override val packages: MutableMap<String, BmmPackage> = mutableMapOf()

    /**
     * List of keys in `classDefinitions` of items marked as built-in types
     */
    val builtinTypes: Set<String>
        get() {
            val result = mutableSetOf<String>()
            classDefinitions.forEach { (_, classDef) ->
                if (classDef.isBuiltin)
                    result.add(classDef.name)
            }
            return result
        }

    /**
     * List of keys in `classDefinitions` of items that are enumeration types
     */
    val enumerationTypes: Set<String>
        get() {
            val result = mutableSetOf<String>()
            classDefinitions.forEach { (_, classDef) ->
                if (classDef is BmmEnumeration)
                    result.add(classDef.name)
            }
            return result
        }

    /**
     * Retrieve the class definition corresponding to the top 'Any' class
     */
    val anyClassDefinition: BmmSimpleClass
        get() {
            val classDef = classDefinition(BasicDefinitions.ANY_TYPE_NAME)
            return if (classDef is BmmSimpleClass)
                classDef
            else
                BmmBuiltins.anyClass
        }

    /**
     * Generate a BmmSimpleType instance corresponding to the top 'Any' class
     */
    val anyTypeDefinition: BmmSimpleType
        get() = BmmSimpleType(anyClassDefinition)

    /**
     * Retrieve the class definition corresponding to `aTypeName` (which may contain a generic part)
     */
    fun classDefinition(aTypeName: String): BmmClass {
        require(hasClassDefinition(aTypeName)) { "Type_name_valid: has_class_definition($aTypeName)" }
        return classDefinitions[typeNameToClassKey(aTypeName)]!!
    }

    /**
     * Retrieve the class definition corresponding to `aTypeName`. If it contains a generic part,
     * this will be removed if it is a fully open generic name, otherwise it will remain intact
     */
    fun typeClassDefinition(aTypeName: String): BmmClass {
        require(hasTypeClassDefinition(aTypeName)) { "Type_name_valid: has_type_class_definition($aTypeName)" }

        return classDefinitions[typeNameToClassKey(aTypeName)]!!
    }

    /**
     * Retrieve the enumeration definition corresponding to `aTypeName`
     */
    fun enumerationDefinition(aTypeName: String): BmmEnumeration {
        require(hasEnumerationDefinition(aTypeName)) { "Type_name_valid: has_enumeration_definition($aTypeName)" }

        return classDefinition(aTypeName) as BmmEnumeration
    }


    /**
     * Retrieve the property definition for `aPropName` in flattened class corresponding to `aTypeName`
     */
    fun featureDefinition(aTypeName: String, aFeatName: String): BmmFeature {
        require(hasClassDefinition(aTypeName)) { "Type_name_valid" }
        require(hasFlatFeature(aTypeName, aFeatName)) { "Feature_valid" }

        return classDefinition(typeNameToClassKey(aTypeName)).asFlat().features[aFeatName]!!
    }

    /**
     * Retrieve the feature redefinition graph for `aFeatName` in flattened class corresponding to `aTypeName`:
     * that feature, and its redefinitions in the descendants of the class (see [BmmFeatureGraph]).
     */
    fun featureRedefinitionLineage(aTypeName: String, aFeatName: String): BmmFeatureGraph {
        require(hasClassDefinition(aTypeName)) { "Type_name_valid" }
        require(hasFlatFeature(aTypeName, aFeatName)) { "Feature_valid" }

        return BmmFeatureGraph(classDefinition(typeNameToClassKey(aTypeName)), aFeatName)
    }

    /**
     * Retrieve the property definition for `aPropName` in flattened class corresponding to `aTypeName`
     */
    fun propertyDefinition(aTypeName: String, aPropName: String): BmmProperty {
        require(hasClassDefinition(aTypeName)) { "Type_name_valid" }
        require(hasFlatProperty(aTypeName, aPropName)) { "Property_valid" }

        return classDefinition(typeNameToClassKey(aTypeName)).asFlatProperties().features[aPropName]!! as BmmProperty
    }

    /**
     * Return the effective child object multiplicity of the property definition at `aPropPath`
     * in flattened class corresponding to `aTypeName`.
     * Multiplicity is computed as the possible numeric range of child instances under this property
     * at run time.
     */
    fun propertyObjectMultiplicity(aTypeName: String, aPropPath: String): MultiplicityInterval {
        require(hasClassDefinition(aTypeName)) { "Type_name_valid" }
        require(hasPropertyPath(aTypeName, aPropPath)) { "Property_valid" }

        val propDef = propertyAtPath(aTypeName, aPropPath)
        return propDef.objectMultiplicity
    }

    /**
     * Determine the effective property type for `aPropName` in flattened class corresponding to `aTypeName`
     * Same as propertyDefinition.type, except if aTypeName is generic
     */
    fun effectivePropertyType(aTypeName: String, aPropName: String): String {
        require(hasClassDefinition(aTypeName)) { "Type_name_valid" }
        require(hasFlatProperty(aTypeName, aPropName)) { "Property_valid" }

        return classDefinition(typeNameToClassKey(aTypeName)).effectivePropertyType(aPropName)
    }

    /**
     * Retrieve the property definition for `aPropPath` in flattened class corresponding to `aTypeName`
     */
    fun propertyAtPath(aTypeName: String, aPropPath: String): BmmProperty {
        require(hasClassDefinition(aTypeName)) { "Type_name_valid" }
        require(hasPropertyPath(aTypeName, aPropPath)) { "Property_path_valid" }

        val pathParts = aPropPath.split("/").filter { it.isNotEmpty() }
        return doPropertyAtPath(classDefinition(typeNameToClassKey(aTypeName)), pathParts, 0)
    }

    /**
     * Retrieve the class definition for the class that owns the terminal attribute in `aPropPath`
     * in flattened class corresponding to `aTypeName`
     */
    fun classAtPath(aTypeName: String, aPropPath: String): BmmClass {
        require(hasClassDefinition(aTypeName)) { "Type_name_valid" }
        require(hasPropertyPath(aTypeName, aPropPath)) { "Property_path_valid" }

        val pathParts = aPropPath.split("/").filter { it.isNotEmpty() }
        return doClassAtPath(classDefinition(typeNameToClassKey(aTypeName)), pathParts, 0)
    }

    /**
     * Obtain names of all possible type substitutions of `aType` in the model
     */
    fun typeSubstitutions(aType: BmmType): Set<String> {
        require(hasTypeClassDefinition(aType.typeName)) { "Type_name_valid" }
        return when (aType) {
            is BmmContainerType -> containerTypeSubstitutions(aType)
            is BmmParameterType -> typeSubstitutions(aType.effectiveType)
            is BmmModelType -> entityTypeSubstitutions(aType)
            else -> emptySet()
        }
    }

    /**
     * List of names of immediate supplier classes, including concrete generic parameters,
     * concrete descendants of abstract statically defined types, and inherited suppliers.
     * This list may include primitive types, depending on [ancTypeFilter].
     * [propertiesOnly] generates suppliers only for properties, i.e. the data suppliers.
     * [ancTypeFilter] if set limits all classes in the result to have the specified type as an ancestor.
     *
     * Enumeration subtypes of primitive types are not included in the result.
     */
    fun suppliers(aTypeName: String, propertiesOnly: Boolean = false, ancTypeFilter: String?): Set<String> {
        require(hasClassDefinition(aTypeName)) { "Type_name_valid" }
        val bmmClass = classDefinition(typeNameToClassKey(aTypeName))

        val result = mutableSetOf<String>()

        // Get the types of all the properties (including inherited)
        val flatBmmClass = if (propertiesOnly) bmmClass.asFlatProperties() else bmmClass.asFlat()
        flatBmmClass.features.forEach { (_, prop) ->
            // Get the statically defined type(s) of the feature (could be >1 due to generics)
            val ftl = prop.bmmType.flattenedTypeList.filter{cl -> cl != BasicDefinitions.ANY_TYPE_NAME }.toMutableList()

            // Now get the descendant types, since these could be bound at runtime
            ftl.forEach { featType ->
                if (hasClassDefinition(featType)) {
                    val featClass = classDefinition(featType)
                    if (ancTypeFilter == null || featClass.hasAncestor(ancTypeFilter)) {
                        result.add(featType)
                        featClass.allDescendants.filter{cl -> cl !is BmmEnumeration}.forEach { immDesc ->
                            result.add(immDesc.name)
                        }
                    }
                }
            }
        }

        if (bmmClass is BmmGenericClass) {
            // Get the types defined in formal generics
            val ftl = bmmClass.type.flattenedTypeList.filter{cl -> cl != BasicDefinitions.ANY_TYPE_NAME }.toMutableList()
            if (ftl.size > 1) {
                ftl.removeAt(0) // Remove root class
                ftl.forEach { genType ->
                    if (hasClassDefinition(genType)) {
                        val genClass = classDefinition(genType)
                        if (ancTypeFilter == null || genClass.hasAncestor(ancTypeFilter))
                            result.add(genType)
                    }
                }

            }
        }
        return result
    }

    /**
     * Same as `suppliers` minus built-in types.
     */
    fun suppliersNonBuiltin(aTypeName: String, propertiesOnly: Boolean = false, ancTypeFilter: String?): Set<String> {
        require(hasClassDefinition(aTypeName)) { "Type_name_valid" }

        val result = suppliers(aTypeName, propertiesOnly, ancTypeFilter).toMutableSet()
        result.removeAll(builtinTypes)
        return result
    }

    // ------------------- Clients --------------------

    /**
     * The features of the classes of this model (each class's own features, not those it
     * inherits) whose types refer to the class [aClassName], i.e. its clients: through the type of
     * the feature, its generic parameters (e.g. `List<X>`, `Map<String, X>`), or the constrainer
     * types of the open generic parameters (`T`, in a class `C<T: X>`), and for a routine, the
     * types of its parameters too. Only properties (abstract ones included) if [propertiesOnly]; and only the features of
     * classes that are not built-in, unless [includeBuiltin]. In the order of the classes, then of
     * their features. Unlike [suppliers], the descendants of the types are not counted (a feature
     * of type `Any`, or of an ancestor of [aClassName], does not make a client of it).
     */
    fun clients(aClassName: String, propertiesOnly: Boolean = false, includeBuiltin: Boolean = true): List<BmmClientFeature> =
        (clientIndex[aClassName] ?: emptyList()).filter { it ->
            (!propertiesOnly || it.feature is BmmProperty || it.feature is BmmAbstractProperty) && (includeBuiltin || !it.client.isBuiltin)
        }

    /**
     * The features referring to each class, by its name (see [clients]), found in one pass over
     * the classes when first asked for, then kept until the features of a class change (a
     * refactoring: [renameFeature], [removeFeature]).
     */
    private val clientIndex: Map<String, List<BmmClientFeature>>
        get() = _clientIndex ?: buildClientIndex().also { it -> _clientIndex = it }

    private var _clientIndex: Map<String, List<BmmClientFeature>>? = null

    private fun buildClientIndex(): Map<String, List<BmmClientFeature>> {
        val result = linkedMapOf<String, MutableList<BmmClientFeature>>()
        classDefinitions.values.sortedBy { it -> it.name }.forEach { cl ->
            val classParams = (cl as? BmmGenericClass)?.genericParameters ?: emptyMap()
            cl.features.values.forEach { feature ->
                val types = listOf(feature.bmmType) + ((feature as? BmmRoutine)?.parameters?.values?.map { it -> it.bmmType } ?: emptyList())
                types.flatMap { it -> referencedClassNames(it, classParams) }.toSet().forEach { name ->
                    result.getOrPut(name) { mutableListOf() }.add(BmmClientFeature(cl, feature))
                }
            }
        }
        return result
    }

    /**
     * The names of the classes (other than `Any`) that the declarations of [bmmClass] itself refer
     * to: the types of its ancestors, the constrainer types of its generic parameters, and the
     * types of its own features (not those it inherits), and of the parameters of its routines;
     * not the classes named only in expressions (e.g. invariants, routine bodies).
     */
    fun declaredSupplierNames(bmmClass: BmmClass): Set<String> {
        val classParams = (bmmClass as? BmmGenericClass)?.genericParameters ?: emptyMap()
        val types = bmmClass.inheritanceParents.values.toList() +
            classParams.values.toList() +
            bmmClass.features.values.flatMap { feature ->
                listOf(feature.bmmType) + ((feature as? BmmRoutine)?.parameters?.values?.map { it -> it.bmmType } ?: emptyList())
            }
        return types.flatMap { it -> referencedClassNames(it, classParams) }.toSet() - bmmClass.name
    }

    /**
     * The names of the classes [type] refers to (other than `Any`): its class, those of its
     * generic parameters, item and index types, and for an open generic parameter, those of its
     * constrainer type, the formal parameters being those of [classParams] (the builder makes an
     * unconstrained parameter type for each use of a formal parameter name in a type).
     */
    private fun referencedClassNames(type: BmmType, classParams: Map<String, BmmParameterType>): Set<String> {
        val result = when (type) {
            is BmmParameterType -> (classParams[type.name] ?: type).flattenedConformsToType?.let { it -> referencedClassNames(it, emptyMap()) } ?: emptySet()
            is BmmIndexedContainerType -> setOf(type.containerClass.name) + referencedClassNames(type.indexType, classParams) + referencedClassNames(type.itemType, classParams)
            is BmmContainerType -> setOf(type.containerClass.name) + referencedClassNames(type.itemType, classParams)
            is BmmGenericType -> setOf(type.definingClass.name) + type.genericParameters.flatMap { it -> referencedClassNames(it, classParams) }
            is BmmModelType -> setOf(type.definingClass.name)
            is BmmTupleType -> type.itemTypes.flatMap { it -> referencedClassNames(it, classParams) }.toSet()
            is BmmRoutineType -> (type.argumentTypes?.let { it -> referencedClassNames(it, classParams) } ?: emptySet()) + referencedClassNames(type.resultType, classParams)
            else -> emptySet()
        }
        return result - BasicDefinitions.ANY_TYPE_NAME
    }

    /**
     * List of names of all classes in full supplier closure, including concrete generic parameters.
     * This list may include primitive types, if ancTypeFilter not set.
     */
    fun supplierClosure(aTypeName: String, propertiesOnly: Boolean = false, ancTypeFilter: String?): Set<String> {
        require(hasClassDefinition(aTypeName)) { "Type_name_valid" }
        val bmmClass = classDefinition(typeNameToClassKey(aTypeName))

        val result = mutableSetOf<String>()
        doSupplierClosure(result, bmmClass, propertiesOnly, ancTypeFilter)
        return result
    }

    private fun doSupplierClosure(result: MutableSet<String>, bmmClass: BmmClass, propertiesOnly: Boolean = false, ancTypeFilter: String?) {
        suppliers(bmmClass.name, propertiesOnly, ancTypeFilter).forEach { supplier ->
            if (!result.contains(supplier) && hasClassDefinition(supplier)) {
                result.add(supplier)
                if (supplier != bmmClass.name)
                    doSupplierClosure(result,
                    classDefinition(typeNameToClassKey(supplier)), propertiesOnly, ancTypeFilter)
            }
        }
    }

    // ------------------- Status --------------------

    /**
     * Is `aTypeString` a possible new generic type in the current model? Must be based on
     * classes in the model.
     */
    fun candidateGenericTypeName(aTypeString: String): Boolean {
        require(BmmDefinitions.validGenericTypeName(aTypeString)) { "valid_generic_type_name" }

        if (hasTypeClassDefinition(aTypeString)) {
            val typeName = BmmTypeNameParser.execute(aTypeString)
            if (typeName != null && typeName.isGeneric) {
                val baseClassDef = classDefinition(typeName.name)
                return baseClassDef is BmmGenericClass && baseClassDef.genericParameters.size == typeName.genericParameters.size &&
                       typeName.asStringList().all { typeStr ->
                       BmmDefinitions.formalGenericParameterName(typeStr) || hasTypeClassDefinition(typeStr)}
            }
        }
        return false
    }

    /**
     * True if `aTypeName` is already concretely known in the system, including if it is
     * generic, which may be open, partially open or closed.
     */
    fun hasTypeClassDefinition(aTypeName: String): Boolean {
        require(aTypeName.isNotEmpty()) { "Type_valid" }
        return classDefinitions.containsKey(typeNameToClassKey(aTypeName))
    }

    /**
     * True if `aClassName` has a class definition or primitive type in the model.
     */
    fun hasClassDefinition(aClassName: String): Boolean {
        require(aClassName.isNotEmpty()) { "Type_valid" }
        return classDefinitions.containsKey(typeNameToClassKey(aClassName))
    }

    /**
     * True if `aClassName` has an enumeration class definition in the model.
     */
    fun hasEnumerationDefinition(aClassName: String): Boolean {
        require(aClassName.isNotEmpty()) { "Type_valid" }

        return hasClassDefinition(aClassName) && classDefinition(aClassName) is BmmEnumeration
    }

    /**
     * True if `aTypeName` (which may contain a generic part) has a property named `aPropName`
     */
    fun hasFlatProperty(aTypeName: String, aPropName: String): Boolean {
        require(hasTypeClassDefinition(aTypeName)) { "Type_name_valid" }
        require(aPropName.isNotEmpty()) { "Property_valid" }

        return classDefinition(typeNameToClassKey(aTypeName)).hasFlatProperty(aPropName)
    }

    /**
     * True if `aTypeName` (which may contain a generic part) has a feature named `aFeatName`, its own or inherited
     */
    fun hasFlatFeature(aTypeName: String, aFeatName: String): Boolean {
        require(hasTypeClassDefinition(aTypeName)) { "Type_name_valid" }
        require(aFeatName.isNotEmpty()) { "Feature_name_valid" }

        return classDefinition(typeNameToClassKey(aTypeName)).asFlat().hasFeature(aFeatName)
    }

    /**
     * True if `aClassName` is a builtin type
     */
    fun isBuiltinType(aClassName: String): Boolean {
        require(hasClassDefinition(aClassName)) { "has_class_definition" }

        return classDefinition(typeNameToClassKey(aClassName)).isBuiltin
    }

    /**
     * True if `aClassName` is an enumeration type
     */
    fun isEnumeratedType(aClassName: String): Boolean {
        require(hasClassDefinition(aClassName)) { "has_class_definition" }

        return classDefinition(aClassName) is BmmEnumeration
    }

    /**
     * True if `aClassName` is a descendant in the model of `aParentClassName`
     */
    fun isDescendantOf(aClassName: String, aParentClassName: String): Boolean {
        require(hasClassDefinition(aClassName)) { "Sub_class_valid" }
        require(hasClassDefinition(aParentClassName)) { "Parent_class_valid" }
        return classDefinition(typeNameToClassKey(aClassName)).hasAncestor(aParentClassName)
    }

    /**
     * Is `aPropPath` possible based on this reference model? Path format must be standard
     * forward-slash delimited path, or Xpath. Any predicates (i.e. [] sections) in an Xpath
     * will be ignored.
     */
    fun hasPropertyPath(aTypeName: String, aPropPath: String): Boolean {
        val pathParts = aPropPath.split("/").filter { it.isNotEmpty() }
        if (hasClassDefinition(typeNameToClassKey(aTypeName)))
            return doHasPropertyPath(classDefinition(typeNameToClassKey(aTypeName)), pathParts, 0)

        return false
    }

    // -------------------------- Iteration ---------------------------

    fun doAllClasses (proc: (cl: BmmClass, inhDepth: Int) -> Unit) {
        doAllClassesDo(anyClassDefinition, 0, proc)
    }

    fun doAllClassesDo (cl: BmmClass, inhDepth: Int, proc: (cl: BmmClass, inhDepth: Int) -> Unit) {
        proc (cl, inhDepth)
        cl.immediateDescendants.forEach { doAllClassesDo(it, inhDepth + 1, proc) }
    }

    // -------------------------- Refactoring --------------------------

    /**
     * The original declaration of the feature `aFeatName` of `aTypeName` (its own or inherited):
     * the feature of the class followed up through the features it redefines
     * ([BmmFeature.override]) to the first, declared by an ancestor (or the class) that does not
     * redefine it.
     */
    fun featureOriginalDeclaration(aTypeName: String, aFeatName: String): BmmFeature {
        require(hasTypeClassDefinition(aTypeName)) { "Type_name_valid" }
        require(hasFlatFeature(aTypeName, aFeatName)) { "Feature_valid" }

        var result = classDefinition(typeNameToClassKey(aTypeName)).asFlat().features.getValue(aFeatName)
        val seen = mutableSetOf<BmmFeature>()
        while (seen.add(result))
            result = result.override ?: break
        return result
    }

    /**
     * The classes whose own features a renaming of the feature `aFeatName` of `aTypeName` renames
     * (see [renameFeature]): the class of its original declaration
     * ([featureOriginalDeclaration]) and its descendants that redefine it, in the order of
     * [BmmClass.allDescendants] after the first.
     */
    fun featureRenameClasses(aTypeName: String, aFeatName: String): List<BmmClass> {
        val root = featureOriginalDeclaration(aTypeName, aFeatName).scope
        return (listOf(root) + root.allDescendants).filter { it -> it.hasFeature(aFeatName) }
    }

    /**
     * Why the feature `aOldFeatName` of `aTypeName` cannot be renamed `aNewFeatName` (see
     * [renameFeature]); null if it can be: the new name is empty, or the same; a class of the
     * lineage renamed (the class of the original declaration and its descendants) has a
     * feature of that name already (its own or inherited); or one of them also inherits the
     * feature from an ancestor outside the lineage (multiple inheritance), whose feature would
     * not be renamed.
     */
    fun featureRenameRefusal(aTypeName: String, aOldFeatName: String, aNewFeatName: String): String? {
        require(hasTypeClassDefinition(aTypeName)) { "Type_name_valid" }
        require(hasFlatFeature(aTypeName, aOldFeatName)) { "Feature_valid" }

        if (aNewFeatName.isEmpty())
            return "No name"
        if (aNewFeatName == aOldFeatName)
            return "$aOldFeatName is its name already"
        val root = featureOriginalDeclaration(aTypeName, aOldFeatName).scope
        val lineage = listOf(root) + root.allDescendants
        lineage.firstOrNull { it -> it.asFlat().hasFeature(aNewFeatName) }?.let { it ->
            return "${it.name} has a feature $aNewFeatName already"
        }
        // a parent outside the lineage (not a descendant of the class of the original
        // declaration) has a feature of the name from another declaration
        val lineageNames = lineage.map { it -> it.name }.toSet()
        lineage.forEach { cl ->
            cl.inheritanceParents.values.map { it -> it.definingClass }
                .firstOrNull { it -> it.name !in lineageNames && it.asFlat().hasFeature(aOldFeatName) }
                ?.let { parent -> return "${cl.name} also inherits $aOldFeatName from ${parent.name}, which would not be renamed" }
        }
        return null
    }

    /**
     * Rename the feature `aOldFeatName` of `aTypeName` (its own or inherited) to `aNewFeatName`
     * throughout its redefinition lineage, so that the classes stay consistent: its original
     * declaration ([featureOriginalDeclaration]) and all its redefinitions in the descendants of
     * the class declaring it ([featureRenameClasses]), siblings of `aTypeName` included. The
     * feature objects are renamed in place (references to them, e.g. [BmmFeature.override],
     * stay valid); the caches holding them by name are cleared. Not the texts of expressions
     * using the name. Refused as by [featureRenameRefusal].
     */
    fun renameFeature(aTypeName: String, aOldFeatName: String, aNewFeatName: String) {
        require(hasTypeClassDefinition(aTypeName)) { "Type_name_valid" }
        require(aOldFeatName.isNotEmpty()) { "Feature_valid" }
        require(aNewFeatName.isNotEmpty()) { "Feature_valid" }
        featureRenameRefusal(aTypeName, aOldFeatName, aNewFeatName)?.let { it -> throw IllegalArgumentException("New_feature_valid: $it") }

        featureRenameClasses(aTypeName, aOldFeatName).forEach { it -> it.renameFeature(aOldFeatName, aNewFeatName) }
        _clientIndex = null
    }

    /**
     * The classes whose own features a removal of the feature `aFeatName` of the class
     * `aTypeName` (its own) removes (see [removeFeature]): if it redefines an inherited feature,
     * just the class, which then inherits that feature again; else (its original declaration)
     * the class and its descendants that redefine it, which would otherwise redefine nothing.
     */
    fun featureRemovalClasses(aTypeName: String, aFeatName: String): List<BmmClass> {
        require(hasTypeClassDefinition(aTypeName)) { "Type_name_valid" }
        val cl = classDefinition(typeNameToClassKey(aTypeName))
        require(cl.hasFeature(aFeatName)) { "Feature_valid: not a feature of ${cl.name} itself" }

        return when (cl.feature(aFeatName).override) {
            null -> (listOf(cl) + cl.allDescendants).filter { it -> it.hasFeature(aFeatName) }
            else -> listOf(cl)
        }
    }

    /**
     * Remove the feature `aFeatName` of the class `aTypeName` (its own, not one it inherits),
     * and, if it is the original declaration of the feature, its redefinitions in the
     * descendants (see [featureRemovalClasses]). A redefinition removed: the class inherits the
     * feature it redefined again, and the redefinitions below it redefine that one
     * ([BmmFeature.override]). The caches holding the features by name are cleared. Not the
     * expressions using the feature.
     */
    fun removeFeature(aTypeName: String, aFeatName: String) {
        require(hasTypeClassDefinition(aTypeName)) { "Type_name_valid" }
        require(aFeatName.isNotEmpty()) { "Feature_valid" }

        val cl = classDefinition(typeNameToClassKey(aTypeName))
        val removed = cl.feature(aFeatName)
        val classes = featureRemovalClasses(aTypeName, aFeatName)
        removed.override?.let { redefined ->
            cl.allDescendants.mapNotNull { it -> it.features[aFeatName] }.filter { it -> it.override === removed }.forEach { it -> it.override = redefined }
        }
        classes.forEach { it -> it.removeFeature(aFeatName) }
        _clientIndex = null
    }

    // -------------------------- Conformance --------------------------

    /**
     * True if `aMsPropertyType` is a valid 'MS' dynamic type for `aProperty` in BMM type `aBmmTypeName`.
     * 'MS' conformance means 'model-semantic' conformance, which abstracts away container types
     * like List<>, Set<> etc and compares the dynamic type with the relation target type in the
     * UML sense.
     */
    fun msConformantPropertyType(aBmmTypeName: String, aBmmPropertyName: String, aMsPropertyType: String): Boolean {
        require(hasTypeClassDefinition(aBmmTypeName) && hasFlatProperty(aBmmTypeName, aBmmPropertyName)) { "Property_valid" }

        if (hasTypeClassDefinition(aMsPropertyType)) {
            // Get the type name of the property effective type
            var propConfType = propertyDefinition(aBmmTypeName, aBmmPropertyName).bmmType.effectiveType.typeName

            // Adjust for case where candidate type is not generic, but bmm_property type is
            if (BmmDefinitions.validGenericTypeName(propConfType) && !BmmDefinitions.validGenericTypeName(aMsPropertyType)) {
                val typeName = BmmTypeNameParser.execute(propConfType)
                if (typeName != null)
                    propConfType = typeNameToClassKey(typeName.name)
            }
            return typeConformsTo(aMsPropertyType, propConfType)
        }
        return false
    }

    /**
     * Check conformance of `aDescType` to `anAncType`. The types may be generic, and may
     * contain open generic parameters like 'T' etc. These are replaced with their appropriate
     * constrainer types, or Any during the conformance testing process.
     */
    fun typeConformsTo(aDescType: String, anAncType: String): Boolean {
        val descTypeName = BmmTypeNameParser.execute(aDescType)
        val ancTypeName = BmmTypeNameParser.execute(anAncType)

        if (descTypeName != null && ancTypeName != null) {
            val descBaseClass = descTypeName.name
            val ancBaseClass = ancTypeName.name

            // If the descendant base class = the ancestor, keep going
            if (descBaseClass == ancBaseClass ||
                (hasClassDefinition(descBaseClass) &&
                        classDefinition(descBaseClass).hasAncestor(ancBaseClass))) {

                // If the descendant is generic, and has a generic base class (i.e. same class
                // as the ancestor being checked here), keep going
                if (BmmDefinitions.validGenericTypeName(aDescType) &&
                    hasClassDefinition(descBaseClass) &&
                    classDefinition(descBaseClass) is BmmGenericClass) {

                    val descBmmGenClass = classDefinition(descBaseClass) as BmmGenericClass

                    // In the case of both being generic, we need to compare generics
                    if (BmmDefinitions.validGenericTypeName(anAncType) &&
                        hasClassDefinition(ancBaseClass) &&
                        classDefinition(ancBaseClass) is BmmGenericClass) {

                        val ancBmmGenClass = classDefinition(ancBaseClass) as BmmGenericClass
                        val descTypeGenParams = descTypeName.genericParametersTypeList()
                        val ancTypeGenParams = ancTypeName.genericParametersTypeList()

                        if (descTypeGenParams.size == ancTypeGenParams.size) {
                            for (i in descTypeGenParams.indices) {
                                // Convert any open generic parameters to their conformance types
                                val descGenType = if (BmmDefinitions.formalGenericParameterName(descTypeGenParams[i]))
                                    descBmmGenClass.genericParameterConformanceType(descTypeGenParams[i])
                                else
                                    descTypeGenParams[i]

                                val ancGenType = if (BmmDefinitions.formalGenericParameterName(ancTypeGenParams[i]))
                                    ancBmmGenClass.genericParameterConformanceType(ancTypeGenParams[i])
                                else
                                    ancTypeGenParams[i]

                                if (!typeConformsTo(descGenType, ancGenType))
                                    return false
                            }
                            return true
                        }
                        return false
                    } else {
                        // Conforms - case where anc type is not provided in generic form, but desc is
                        return true
                    }
                } else {
                    // In this case, the descendant type is not generic,
                    // so the ancestor type cannot be either, for conformance
                    return !BmmDefinitions.validGenericTypeName(anAncType)
                }
            } else {
                // Check for well-known exceptions, including mathematical type promotions
                return typeConvertibleTo(aDescType, anAncType)
            }
        }
        return false
    }

    /**
     * Check possibility of `aDescType` to be converted to `anAncType` by native means,
     * primarily mathematical type promotion
     */
    fun typeConvertibleTo(aDescType: String, anAncType: String): Boolean {
        return BmmDefinitions.isIntegerType(aDescType) &&
               (BmmDefinitions.isRealType(anAncType) || BmmDefinitions.isIntegerType(anAncType))
    }

    // ------------ Factory ------------

    /**
     * Create a new BmmType from a valid type name string
     */
    fun createBmmTypeFromName(aTypeString: String): BmmType {
        require(hasTypeClassDefinition(aTypeString)) { "Valid_name" }

        val typeName = BmmTypeNameParser.execute(aTypeString)!!
        return createBmmTypeFromBmmTypeName(typeName)
    }

    /**
     * Create a new BmmGenericType from a valid type name string
     */
    fun createBmmGenericTypeFromName(aTypeString: String): BmmGenericType {
        require(candidateGenericTypeName(aTypeString)) { "Valid_name" }

        val typeName = BmmTypeNameParser.execute(aTypeString)!!
        return createBmmGenericTypeFromBmmTypeName(typeName)
    }

    // ------------ Modification ------------

    /**
     * Add `aClassDef` to this schema, in package `aPackageDef`, which must exist in the schema
     */
    fun addClassDefinition(aClassDef: BmmClass, aPackageDef: BmmPackage) {
        require(!hasClassDefinition(aClassDef.name)) { "Valid_class: ${aClassDef.name} already exists in model $name" }
        require(recursiveHasPackage(aPackageDef)) { "Valid_package: ${aPackageDef.name} not found in model $name" }

        classDefinitions[typeNameToClassKey(aClassDef.name)] = aClassDef
        aPackageDef.addClass(aClassDef)

        check(classDefinition(aClassDef.name) === aClassDef) { "Class_added" }
    }

    /**
     * Add a package
     */
    override fun addPackage(aPkg: BmmPackage) {
        require(!packages.containsValue(aPkg) && !packages.containsKey(aPkg.name)) {"Valid_package"}

        packages[aPkg.name] = aPkg

        check(packages[aPkg.name] === aPkg) { "Package_added" }
    }

    // ------------ Statistics ------------

    /**
     * Generate statistics:
     * - abstract classes
     * - primitive classes
     * - generic classes
     * For any class name in `ancestorClasses`, the count of descendants
     */
    fun generateStatistics(ancestorClasses: List<String>) {
        statisticsTable.clear()

        val packageKey = "Package count"
        packageCount = 0
        doRecursivePackages { packageCount++ }
        statisticsTable[packageKey] = packageCount

        val classCountKey = "Classes"
        statisticsTable[classCountKey] = 0

        val primitiveKey = "Primitive classes"
        statisticsTable[primitiveKey] = 0

        val abstractKey = "Abstract classes"
        statisticsTable[abstractKey] = 0

        val genericKey = "Generic classes"
        statisticsTable[genericKey] = 0

        classDefinitions.forEach { (_, classDef) ->
            statisticsTable[classCountKey] = (statisticsTable[classCountKey] ?: 0) + 1

            if (classDef.isBuiltin)
                statisticsTable[primitiveKey] = (statisticsTable[primitiveKey] ?: 0) + 1

            if (classDef.isAbstract)
                statisticsTable[abstractKey] = (statisticsTable[abstractKey] ?: 0) + 1

            if (classDef is BmmGenericClass)
                statisticsTable[genericKey] = (statisticsTable[genericKey] ?: 0) + 1

            ancestorClasses.forEach { anc ->
                val ancKey = "$anc classes"
                if (classDef.hasAncestor(ancKey))
                    statisticsTable[ancKey] = (statisticsTable[ancKey] ?: 0) + 1
            }
        }
    }

    val statisticsTable: MutableMap<String, Int> = mutableMapOf()

    // ------------ BMM_MODEL_ACCESS Implementation ------------

    /**
     * Post-processing
     */
    fun postProcess() {
        // Post-processing logic if needed
    }

    // ------------ Implementation ------------

    private var packageCount: Int = 0

    /**
     * Convert a type name which might have a generic part to a class name key for the
     * class definitions index; removes any generic part.
     */
    private fun typeNameToClassKey(aTypeName: String): String {
        require(aTypeName.isNotEmpty()) { "Type_valid" }

        var result = if (aTypeName.contains(BmmSyntaxDefinitions.GENERIC_LEFT_DELIM))
            aTypeName.substring(0, aTypeName.indexOf(BmmSyntaxDefinitions.GENERIC_LEFT_DELIM))
        else
            aTypeName

        result = result.replace(" ", "")
        return result
    }

    private fun createBmmTypeFromBmmTypeName(aTypeName: BmmTypeName): BmmEffectiveType {
        require(!aTypeName.isFormalTypeParameter) { "Valid_name" }

        return if (typeClassDefinition(aTypeName.asString()) is BmmGenericClass) {
            createBmmGenericTypeFromBmmTypeName(aTypeName)
        } else {
            val simpleClassDef = classDefinition(aTypeName.name) as BmmSimpleClass
            BmmSimpleType(simpleClassDef)
        }
    }

    private fun createBmmGenericTypeFromBmmTypeName(aTypeName: BmmTypeName): BmmGenericType {
        require(!aTypeName.isFormalTypeParameter) { "Valid_name" }
        require(hasClassDefinition(aTypeName.name)) { "Has_base_class" }

        val genClassDef = typeClassDefinition(aTypeName.name) as BmmGenericClass
        val result = BmmGenericType(genClassDef)

        if (aTypeName.isGeneric)
            aTypeName.genericParameters.forEachIndexed { idx, genType ->
                if (genType.isFormalTypeParameter) {
                    // use the parameter with the corresponding name, or else the one at the same
                    // position. This allows e.g. List<T> to be used as a type, even if it is declared
                    // as List<V> in the class definition
                    val genParmDef = genClassDef.genericParameters[genType.name]
                    if (genParmDef != null) {
                        result.addGenericParameter(genParmDef)
                    } else
                        result.addGenericParameter (genClassDef.genericParameters.values.elementAt(idx))
                } else
                    result.addGenericParameter(createBmmTypeFromBmmTypeName(genType))
            }
        else
            // Got the name of a generic class, but without the generic params part
            genClassDef.genericParameters.forEach { (_, genParm) ->
                result.addGenericParameter(genParm)
            }

        return result
    }

    private fun entityTypeSubstitutions(anEntityType: BmmModelType): Set<String> {
        // Find set of base classes of descendants of `anEntityType`
        val baseClassList = anEntityType.definingClass.allDescendants.map{cl -> cl.name}.toMutableList()
        baseClassList.add(anEntityType.definingClass.name)

        val result = mutableSetOf<String>()

        baseClassList.forEach { baseClassName ->
            if (hasClassDefinition(baseClassName)) {
                val baseClass = classDefinition(baseClassName)

                if (baseClass is BmmGenericClass) {
                    // For generic classes, we need to generate permutations of generic parameters
                    val genParamSubTypes = mutableListOf<Set<String>>()

                    baseClass.genericParameters.forEach { (_, genParm) ->
                        // Check if anEntityType has an open formal type of same name
                        val shouldGenerateSubtypes = when {
                            anEntityType is BmmGenericType && anEntityType.hasFormalGenericType(genParm.name) -> true
                            anEntityType is BmmSimpleType -> true
                            else -> false
                        }

                        if (shouldGenerateSubtypes) {
                            val paramSubs = typeSubstitutions(genParm.effectiveType).toMutableSet()
                            paramSubs.add(genParm.effectiveType.typeName)
                            genParamSubTypes.add(paramSubs)
                        }
                    }

                    // Generate all permutations
                    val permutations = generatePermutations(genParamSubTypes)
                    permutations.forEach { perm ->
                        val typeStr = buildString {
                            append(baseClassName)
                            if (perm.isNotEmpty()) {
                                append(BmmSyntaxDefinitions.GENERIC_LEFT_DELIM)
                                perm.forEachIndexed { idx, type ->
                                    append(type)
                                    if (idx < perm.size - 1) {
                                        append("${BmmSyntaxDefinitions.GENERIC_SEPARATOR} ")
                                    }
                                }
                                append(BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM)
                            }
                        }
                        result.add(typeStr)
                    }
                } else {
                    result.add(baseClassName)
                }
            }
        }
        return result
    }

    private fun containerTypeSubstitutions(aContType: BmmContainerType): Set<String> {
        val contSubTypeList = aContType.containerClass.allDescendants.map{cl -> cl.name}.toMutableList()
        contSubTypeList.add(aContType.containerClass.name)

        val itemSubTypeList = typeSubstitutions(aContType.unitaryType)

        val result = mutableSetOf<String>()

        if (aContType is BmmIndexedContainerType) {
            val indexSubTypeList = aContType.indexType.definingClass.allDescendants.map{cl -> cl.name}.toMutableList()
            indexSubTypeList.add(aContType.indexType.definingClass.name)

            contSubTypeList.forEach { contType ->
                itemSubTypeList.forEach { itemType ->
                    indexSubTypeList.forEach { indexType ->
                        result.add("$contType${BmmSyntaxDefinitions.GENERIC_LEFT_DELIM}$indexType${BmmSyntaxDefinitions.GENERIC_SEPARATOR}$itemType${BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM}")
                    }
                }
            }
        } else {
            contSubTypeList.forEach { contType ->
                itemSubTypeList.forEach { itemType ->
                    result.add("$contType${BmmSyntaxDefinitions.GENERIC_LEFT_DELIM}$itemType${BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM}")
                }
            }
        }

        return result
    }

    private fun generatePermutations(lists: List<Set<String>>): List<List<String>> {
        if (lists.isEmpty()) return listOf(emptyList())

        val result = mutableListOf<List<String>>()
        val first = lists.first().toList()
        val rest = generatePermutations(lists.drop(1))

        first.forEach { item ->
            rest.forEach { restPerm ->
                result.add(listOf(item) + restPerm)
            }
        }
        return result
    }

    private fun doHasPropertyPath(aBmmClass: BmmClass, pathParts: List<String>, index: Int): Boolean {
        if (index >= pathParts.size) return true

        val attrName = pathParts[index].substringBefore("[") // Remove any predicate
        val flatBmmClass = aBmmClass.asFlat()
        if (flatBmmClass.hasFlatProperty(attrName)) {
            val flatProp: BmmProperty = flatBmmClass.features[attrName] as BmmProperty
            val propTypeName = flatProp.bmmType.effectiveType.typeBaseName
            if (hasClassDefinition(propTypeName)) {
                val propClassDef = classDefinition(propTypeName)
                return doHasPropertyPath(propClassDef, pathParts, index + 1)
            }
            return index + 1 >= pathParts.size
        } else {
            // Look in the descendants
            aBmmClass.immediateDescendants.forEach { desc ->
                if (doHasPropertyPath(desc, pathParts, index)) {
                    return true
                }
            }
        }
        return false
    }

    private fun doPropertyAtPath(aBmmClass: BmmClass, pathParts: List<String>, index: Int): BmmProperty {
        val attrName = pathParts[index].substringBefore("[") // Remove any predicate

        if (aBmmClass.hasFlatProperty(attrName)) {
            val flatBmmClass = aBmmClass.asFlat()
            val result = flatBmmClass.features[attrName]!!
            if (index + 1 < pathParts.size) {
                val propTypeName = result.bmmType.effectiveType.typeBaseName
                if (hasClassDefinition(propTypeName)) {
                    val propClassDef = classDefinition(propTypeName)
                    return doPropertyAtPath(propClassDef, pathParts, index + 1)
                }
            }
            return result as BmmProperty
        } else {
            // Look in the descendants
            aBmmClass.immediateDescendants.forEach { desc ->
                if (doHasPropertyPath(desc, pathParts, index)) {
                    return doPropertyAtPath(desc, pathParts, index)
                }
            }
        }
        throw IllegalStateException("Property not found at path")
    }

    private fun doClassAtPath(aBmmClass: BmmClass, pathParts: List<String>, index: Int): BmmClass {
        val attrName = pathParts[index].substringBefore("[") // Remove any predicate

        if (aBmmClass.hasFlatProperty(attrName)) {
            val flatBmmClass = aBmmClass.asFlat()
            val prop = flatBmmClass.features[attrName]!!
            if (index + 1 < pathParts.size) {
                val propTypeName = prop.bmmType.effectiveType.typeName
                if (hasClassDefinition(propTypeName)) {
                    val propClassDef = classDefinition(propTypeName)
                    return doClassAtPath(propClassDef, pathParts, index + 1)
                }
            }
            return aBmmClass
        } else {
            // Look in the descendants
            aBmmClass.immediateDescendants.forEach { desc ->
                if (doHasPropertyPath(desc, pathParts, index)) {
                    return doClassAtPath(desc, pathParts, index)
                }
            }
        }
        throw IllegalStateException("Class not found at path")
    }

    // Here do a finalisation pass on packages, which may do adjust things internally,
    // for example the order of packages.
    fun finalise() {
        doRecursivePackages { pkg ->
            pkg.finalise()
        }

        // Add inheritance to Any to classes with no other ancestors; if the model has no Any (e.g.
        // its source has a syntax error, reported by the parser), the classes are left as they are
        if (hasClassDefinition(BasicDefinitions.ANY_TYPE_NAME)) {
            val bmmAnyType = classDefinition(BasicDefinitions.ANY_TYPE_NAME).type
            classDefinitions.values.forEach { cl ->
                if (cl.inheritanceParents.isEmpty() && cl.name != BasicDefinitions.ANY_TYPE_NAME)
                    cl.addInheritanceParent(bmmAnyType)
            }
        }

        // An open generic parameter given to a generic parent inherits the constraint of the
        // parent's formal parameter, unless it states its own
        classDefinitions.values.filterIsInstance<BmmGenericClass>().forEach { cl -> cl.linkInheritedParameterConstraints() }

        // Mark features that are overrides
        classDefinitions.values.forEach { cl ->
            cl.inheritanceParents.values.forEach { parentType ->
                val parentFeatures = parentType.definingClass.asFlat().features
                cl.features.forEach { (featName, feature) ->
                    val parentFeature = parentFeatures[featName]
                    if (parentFeature != null)
                        feature.override = parentFeature
                }
            }
        }

        classDefinitions.values.forEach { cl -> cl.markIsBuilt()}

        markIsBuilt()
    }
}

/** A [feature] of the class [client] whose type refers to another class (see [BmmModel.clients]). */
data class BmmClientFeature(val client: BmmClass, val feature: BmmFeature)
