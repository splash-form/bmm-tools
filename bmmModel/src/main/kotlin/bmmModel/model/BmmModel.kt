package bmmModel.model

import bmmModel.definitions.BmmBuiltins
import bmmModel.definitions.BmmDefinitions
import bmmModel.definitions.BmmTypeName
import bmmModel.metaClass.*
import bmmModel.feature.BmmProperty
import bmmModel.type.BmmContainerType
import bmmModel.type.BmmEffectiveType
import bmmModel.type.BmmGenericType
import bmmModel.type.BmmIndexedContainerType
import bmmModel.type.BmmModelType
import bmmModel.type.BmmParameterType
import bmmModel.type.BmmSimpleType
import bmmModel.type.BmmType
import util.MultiplicityInterval

/**
 * Root of a BMM model, containing packages and class definitions.
 *
 * Converted from Eiffel BMM_MODEL class.
 */
class BmmModel : BmmModelElement, BmmPackageContainer, BmmModelMetadata {

    // ------------ Definitions ------------

    companion object {
        const val DEFAULT_MODEL_NAME: String = "Unknown"
        const val DEFAULT_PUBLISHER: String = "Unknown"
        const val DEFAULT_MODEL_RELEASE: String = "Unknown"
    }

    // ------------ Initialisation ------------

    /**
     * Default creation
     */
    constructor() : super(DEFAULT_MODEL_NAME, "") {
        publisher = DEFAULT_PUBLISHER
        release = DEFAULT_MODEL_RELEASE
        _modelName = DEFAULT_MODEL_NAME
    }

    /**
     * Make with publisher, release, model name and source schema
     */
    constructor(aRmPublisher: String, aRmRelease: String, aModelName: String, aSourceSchema: BmmSchema)
            : super(aModelName, "") {
        require(aRmPublisher.isNotEmpty()) { "valid_rm_publisher" }
        require(aRmRelease.isNotEmpty()) { "valid_rm_release" }
        require(aModelName.isNotEmpty()) { "valid_model_name" }
        publisher = aRmPublisher
        release = aRmRelease
        _modelName = aModelName
        sourceSchema = aSourceSchema
    }

    // ------------ Identification ------------

    private var _modelName: String = DEFAULT_MODEL_NAME

    // ------------ Identification (BmmModelMetadata) ------------

    override var publisher: String = DEFAULT_PUBLISHER

    override var release: String = DEFAULT_MODEL_RELEASE

    /**
     * Name of this model
     */
    var modelName: String
        get() = _modelName
        set(value) { _modelName = value }

    /**
     * Derived name of model, based on model publisher, model name, model release
     */
    val modelId: String
        get() = BmmDefinitions.createSchemaId(publisher, modelName, release)

    // ------------ Access ------------

    /**
     * Source serialised form of model, usually a file(s)
     */
    var sourceSchema: BmmSchema? = null

    /**
     * All classes in this model, including for used generic types,
     * keyed by type name (no spaces). Generate a key from a type name using `typeNameToClassKey`
     */
    val classDefinitions: MutableMap<String, BmmClass> = mutableMapOf()

    /**
     * Child packages; keys all in upper case for guaranteed matching
     */
    override val packages: MutableMap<String, BmmPackage> = mutableMapOf()

    /**
     * List of keys in `classDefinitions` of items marked as primitive types
     */
    val primitiveTypes: Set<String>
        get() {
            val result = mutableSetOf<String>()
            for ((_, classDef) in classDefinitions) {
                if (classDef.isPrimitive) {
                    result.add(classDef.name)
                }
            }
            return result
        }

    /**
     * List of keys in `classDefinitions` of items that are enumeration types
     */
    val enumerationTypes: Set<String>
        get() {
            val result = mutableSetOf<String>()
            for ((_, classDef) in classDefinitions) {
                if (classDef is BmmEnumeration) {
                    result.add(classDef.name)
                }
            }
            return result
        }

    /**
     * Retrieve the class definition corresponding to the top 'Any' class
     */
    val anyClassDefinition: BmmSimpleClass
        get() {
            val classDef = classDefinition(BmmDefinitions.ANY_TYPE_NAME)
            return if (classDef is BmmSimpleClass) {
                classDef
            } else {
                BmmBuiltins.anyClass
            }
        }

    /**
     * Generate a BMM_SIMPLE_TYPE instance corresponding to the top 'Any' class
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
    fun propertyDefinition(aTypeName: String, aPropName: String): BmmProperty {
        require(hasClassDefinition(aTypeName)) { "Type_name_valid" }
        require(hasProperty(aTypeName, aPropName)) { "Property_valid" }
        return classDefinition(typeNameToClassKey(aTypeName)).flatProperties[aPropName]!!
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
        require(hasProperty(aTypeName, aPropName)) { "Property_valid" }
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
     * This list includes primitive types.
     */
    fun suppliers(aTypeName: String): Set<String> {
        require(hasClassDefinition(aTypeName)) { "Type_name_valid" }
        val bmmClass = classDefinition(typeNameToClassKey(aTypeName))

        bmmClass.suppliersCache?.let { return it }

        val result = mutableSetOf<String>()

        // Get the types of all the properties (including inherited)
        for ((_, prop) in bmmClass.flatProperties) {
            // Get the statically defined type(s) of the property (could be >1 due to generics)
            val ftl = prop.bmmType.flattenedTypeList
            result.addAll(ftl)
            // Now get the descendant types, since these could be bound at runtime
            for (genType in ftl) {
                if (hasClassDefinition(genType)) {
                    for (immDesc in classDefinition(genType).immediateDescendants) {
                        result.add(immDesc.name)
                    }
                }
            }
        }

        if (bmmClass is BmmGenericClass) {
            // Get the types defined in formal generics
            val ftl = bmmClass.type.flattenedTypeList.toMutableList()
            if (ftl.isNotEmpty()) {
                ftl.removeAt(0) // Remove root class
                result.addAll(ftl)
            }
        }

        bmmClass.suppliersCache = result
        return result
    }

    /**
     * Same as `suppliers` minus primitive types
     */
    fun suppliersNonPrimitive(aTypeName: String): Set<String> {
        require(hasClassDefinition(aTypeName)) { "Type_name_valid" }
        val bmmClass = classDefinition(typeNameToClassKey(aTypeName))

        bmmClass.suppliersNonPrimitiveCache?.let { return it }

        val result = suppliers(aTypeName).toMutableSet()
        result.removeAll(primitiveTypes)
        bmmClass.suppliersNonPrimitiveCache = result
        return result
    }

    /**
     * List of names of all classes in full supplier closure, including concrete generic parameters.
     * This list includes primitive types.
     */
    fun supplierClosure(aTypeName: String): Set<String> {
        require(hasClassDefinition(aTypeName)) { "Type_name_valid" }
        val bmmClass = classDefinition(typeNameToClassKey(aTypeName))

        bmmClass.supplierClosureCache?.let { return it }

        closureTypesDone.clear()
        closureTypesDone.add(bmmClass.name)

        val result = mutableSetOf<String>()
        bmmClass.supplierClosureCache = result

        val immSuppliers = suppliers(aTypeName)
        result.addAll(immSuppliers)

        for (supplier in immSuppliers) {
            if (!closureTypesDone.contains(supplier) && hasClassDefinition(supplier)) {
                result.addAll(supplierClosure(supplier))
                closureTypesDone.add(supplier)
            }
        }

        return result
    }

    // ------------ Status Report ------------

    /**
     * Is `aTypeString` a possible new generic type in the current model, but not yet known?
     */
    fun candidateGenericTypeName(aTypeString: String): Boolean {
        require(BmmDefinitions.validGenericTypeName(aTypeString)) { "valid_generic_type_name" }
        if (!hasTypeClassDefinition(aTypeString)) {
            val typeName = BmmDefinitions.createTypeNameFromString(aTypeString)
            if (typeName != null && typeName.isGeneric) {
                return typeName.asStringList().all { typeStr ->
                    BmmDefinitions.formalGenericParameterName(typeStr) || hasTypeClassDefinition(typeStr)
                }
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
    fun hasProperty(aTypeName: String, aPropName: String): Boolean {
        require(hasTypeClassDefinition(aTypeName)) { "Type_name_valid" }
        require(aPropName.isNotEmpty()) { "Property_valid" }
        return classDefinition(typeNameToClassKey(aTypeName)).hasProperty(aPropName)
    }

    /**
     * True if `aClassName` is a primitive type
     */
    fun isPrimitiveType(aClassName: String): Boolean {
        require(hasClassDefinition(aClassName)) { "has_class_definition" }
        return classDefinition(typeNameToClassKey(aClassName)).isPrimitive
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
        return classDefinition(typeNameToClassKey(aClassName)).allAncestorClasses.any {
            it.equals(aParentClassName, ignoreCase = true)
        }
    }

    /**
     * Is `aPropPath` possible based on this reference model? Path format must be standard
     * forward-slash delimited path, or Xpath. Any predicates (i.e. [] sections) in an Xpath
     * will be ignored.
     */
    fun hasPropertyPath(aTypeName: String, aPropPath: String): Boolean {
        val pathParts = aPropPath.split("/").filter { it.isNotEmpty() }
        if (hasClassDefinition(typeNameToClassKey(aTypeName))) {
            return doHasPropertyPath(classDefinition(typeNameToClassKey(aTypeName)), pathParts, 0)
        }
        return false
    }

    // ------------ Conformance ------------

    /**
     * True if `aMsPropertyType` is a valid 'MS' dynamic type for `aProperty` in BMM type `aBmmTypeName`.
     * 'MS' conformance means 'model-semantic' conformance, which abstracts away container types
     * like List<>, Set<> etc and compares the dynamic type with the relation target type in the
     * UML sense.
     */
    fun msConformantPropertyType(aBmmTypeName: String, aBmmPropertyName: String, aMsPropertyType: String): Boolean {
        require(hasTypeClassDefinition(aBmmTypeName) && hasProperty(aBmmTypeName, aBmmPropertyName)) { "Property_valid" }

        if (hasTypeClassDefinition(aMsPropertyType)) {
            // Get the type name of the property effective type
            var propConfType = propertyDefinition(aBmmTypeName, aBmmPropertyName).bmmType.effectiveType.typeName

            // Adjust for case where candidate type is not generic, but bmm_property type is
            if (BmmDefinitions.validGenericTypeName(propConfType) && !BmmDefinitions.validGenericTypeName(aMsPropertyType)) {
                val typeName = BmmDefinitions.createTypeNameFromString(propConfType)
                if (typeName != null) {
                    propConfType = typeNameToClassKey(typeName.name)
                }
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
        val descTypeName = BmmDefinitions.createTypeNameFromString(aDescType)
        val ancTypeName = BmmDefinitions.createTypeNameFromString(anAncType)

        if (descTypeName != null && ancTypeName != null) {
            val descBaseClass = descTypeName.name
            val ancBaseClass = ancTypeName.name

            if (descBaseClass.equals(ancBaseClass, ignoreCase = true) ||
                (hasClassDefinition(descBaseClass) && classDefinition(descBaseClass).hasAncestorClass(ancBaseClass))) {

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
                                val descGenType = if (BmmDefinitions.formalGenericParameterName(descTypeGenParams[i])) {
                                    descBmmGenClass.genericParameterConformanceType(descTypeGenParams[i])
                                } else {
                                    descTypeGenParams[i]
                                }

                                val ancGenType = if (BmmDefinitions.formalGenericParameterName(ancTypeGenParams[i])) {
                                    ancBmmGenClass.genericParameterConformanceType(ancTypeGenParams[i])
                                } else {
                                    ancTypeGenParams[i]
                                }

                                if (!typeConformsTo(descGenType, ancGenType)) {
                                    return false
                                }
                            }
                            return true
                        }
                        return false
                    } else {
                        // Conforms - case where anc type is not provided in generic form, but desc is
                        return true
                    }
                } else {
                    // In the following case, the descendant type is not generic,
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
     * Create a new BMM_TYPE from a valid type name string
     */
    fun createBmmTypeFromName(aTypeString: String): BmmType {
        require(hasTypeClassDefinition(aTypeString)) { "Valid_name" }
        val typeName = BmmDefinitions.createTypeNameFromString(aTypeString)!!
        return createBmmTypeFromBmmTypeName(typeName)
    }

    /**
     * Create a new BMM_GENERIC_TYPE from a valid type name string
     */
    fun createBmmGenericTypeFromName(aTypeString: String): BmmGenericType {
        require(candidateGenericTypeName(aTypeString)) { "Valid_name" }
        val typeName = BmmDefinitions.createTypeNameFromString(aTypeString)!!
        return createBmmGenericTypeFromBmmTypeName(typeName)
    }

    // ------------ Modification ------------

    /**
     * Add `aClassDef` to this schema, in package `aPackageDef`, which must exist in the schema
     */
    fun addClassDefinition(aClassDef: BmmClass, aPackageDef: BmmPackage) {
        require(!hasClassDefinition(aClassDef.name)) { "Valid_class" }
        require(recursiveHasPackage(aPackageDef)) { "Valid_package" }

        classDefinitions[typeNameToClassKey(aClassDef.name)] = aClassDef
        aPackageDef.addClass(aClassDef)
        aClassDef.setBmmModel(this)

        check(classDefinition(aClassDef.name) === aClassDef) { "Class_added" }
        check(aClassDef.bmmModel === this) { "Schema_set_in_class" }
    }

    /**
     * Add a package
     */
    override fun addPackage(aPkg: BmmPackage) {
        require(!packages.containsValue(aPkg) && !packages.containsKey(aPkg.name.uppercase())) {
            "Valid_package"
        }
        packages[aPkg.name.uppercase()] = aPkg
        aPkg.setBmmSchema(this)
        aPkg.doRecursivePackages { pkg -> pkg.setBmmSchema(this) }

        check(packages[aPkg.name.uppercase()] === aPkg) { "Package_added" }
        check(aPkg.bmmModel === this) { "Schema_set_in_package" }
    }

    // ------------ Statistics ------------

    /**
     * Generate statistics:
     * - abstract classes
     * - primitive classes
     * - generic classes
     * For any class name in `ancestorClasses`, the count of children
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

        for ((_, classDef) in classDefinitions) {
            statisticsTable[classCountKey] = (statisticsTable[classCountKey] ?: 0) + 1

            if (classDef.isPrimitive) {
                statisticsTable[primitiveKey] = (statisticsTable[primitiveKey] ?: 0) + 1
            }
            if (classDef.isAbstract) {
                statisticsTable[abstractKey] = (statisticsTable[abstractKey] ?: 0) + 1
            }
            if (classDef is BmmGenericClass) {
                statisticsTable[genericKey] = (statisticsTable[genericKey] ?: 0) + 1
            }

            for (anc in ancestorClasses) {
                val ancKey = "$anc classes"
                if (classDef.hasAncestor(ancKey)) {
                    statisticsTable[ancKey] = (statisticsTable[ancKey] ?: 0) + 1
                }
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

    private val closureTypesDone: MutableSet<String> = mutableSetOf()

    /**
     * Convert a type name which might have a generic part to a class name key for the
     * class definitions index; removes any generic part.
     */
    private fun typeNameToClassKey(aTypeName: String): String {
        require(aTypeName.isNotEmpty()) { "Type_valid" }
        var result = if (aTypeName.contains(BmmDefinitions.GENERIC_LEFT_DELIM)) {
            aTypeName.substring(0, aTypeName.indexOf(BmmDefinitions.GENERIC_LEFT_DELIM))
        } else {
            aTypeName
        }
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

        if (aTypeName.isGeneric) {
            for (genType in aTypeName.genericParameters) {
                if (genType.isFormalTypeParameter) {
                    val genParmDef = genClassDef.genericParameters[genType.name]!!
                    result.addGenericParameter(genParmDef)
                } else {
                    result.addGenericParameter(createBmmTypeFromBmmTypeName(genType))
                }
            }
        } else {
            // Got the name of a generic class, but without the generic params part
            for ((_, genParm) in genClassDef.genericParameters) {
                result.addGenericParameter(genParm)
            }
        }
        return result
    }

    private fun entityTypeSubstitutions(anEntityType: BmmModelType): Set<String> {
        // Find set of base classes of descendants of `anEntityType`
        val baseClassList = anEntityType.definingClass.allDescendants.toMutableList()
        baseClassList.add(anEntityType.definingClass.name)

        val result = mutableSetOf<String>()

        for (baseClassName in baseClassList) {
            if (!hasClassDefinition(baseClassName)) continue

            val baseClass = classDefinition(baseClassName)

            if (baseClass is BmmGenericClass) {
                // For generic classes, we need to generate permutations of generic parameters
                val genParamSubTypes = mutableListOf<Set<String>>()

                for ((_, genParm) in baseClass.genericParameters) {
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
                for (perm in permutations) {
                    val typeStr = buildString {
                        append(baseClassName)
                        if (perm.isNotEmpty()) {
                            append(BmmDefinitions.GENERIC_LEFT_DELIM)
                            perm.forEachIndexed { idx, type ->
                                append(type)
                                if (idx < perm.size - 1) {
                                    append("${BmmDefinitions.GENERIC_SEPARATOR} ")
                                }
                            }
                            append(BmmDefinitions.GENERIC_RIGHT_DELIM)
                        }
                    }
                    result.add(typeStr)
                }
            } else {
                result.add(baseClassName)
            }
        }

        return result
    }

    private fun containerTypeSubstitutions(aContType: BmmContainerType): Set<String> {
        val contSubTypeList = aContType.containerClass.allDescendants.toMutableList()
        contSubTypeList.add(aContType.containerClass.name)

        val itemSubTypeList = typeSubstitutions(aContType.unitaryType)

        val result = mutableSetOf<String>()

        if (aContType is BmmIndexedContainerType) {
            val indexSubTypeList = aContType.indexType.definingClass.allDescendants.toMutableList()
            indexSubTypeList.add(aContType.indexType.definingClass.name)

            for (contType in contSubTypeList) {
                for (itemType in itemSubTypeList) {
                    for (indexType in indexSubTypeList) {
                        result.add("$contType${BmmDefinitions.GENERIC_LEFT_DELIM}$indexType${BmmDefinitions.GENERIC_SEPARATOR}$itemType${BmmDefinitions.GENERIC_RIGHT_DELIM}")
                    }
                }
            }
        } else {
            for (contType in contSubTypeList) {
                for (itemType in itemSubTypeList) {
                    result.add("$contType${BmmDefinitions.GENERIC_LEFT_DELIM}$itemType${BmmDefinitions.GENERIC_RIGHT_DELIM}")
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

        for (item in first) {
            for (restPerm in rest) {
                result.add(listOf(item) + restPerm)
            }
        }
        return result
    }

    private fun doHasPropertyPath(aBmmClass: BmmClass, pathParts: List<String>, index: Int): Boolean {
        if (index >= pathParts.size) return true

        val attrName = pathParts[index].substringBefore("[") // Remove any predicate

        if (aBmmClass.hasProperty(attrName)) {
            val flatProp = aBmmClass.flatProperties[attrName]
            if (flatProp != null) {
                val propTypeName = flatProp.bmmType.effectiveType.typeBaseName
                if (hasClassDefinition(propTypeName)) {
                    val propClassDef = classDefinition(propTypeName)
                    return doHasPropertyPath(propClassDef, pathParts, index + 1)
                }
            }
            return index + 1 >= pathParts.size
        } else {
            // Look in the descendants
            for (desc in aBmmClass.immediateDescendants) {
                if (doHasPropertyPath(desc, pathParts, index)) {
                    return true
                }
            }
        }
        return false
    }

    private fun doPropertyAtPath(aBmmClass: BmmClass, pathParts: List<String>, index: Int): BmmProperty {
        val attrName = pathParts[index].substringBefore("[") // Remove any predicate

        if (aBmmClass.hasProperty(attrName)) {
            val result = aBmmClass.flatProperties[attrName]!!
            if (index + 1 < pathParts.size) {
                val propTypeName = result.bmmType.effectiveType.typeBaseName
                if (hasClassDefinition(propTypeName)) {
                    val propClassDef = classDefinition(propTypeName)
                    return doPropertyAtPath(propClassDef, pathParts, index + 1)
                }
            }
            return result
        } else {
            // Look in the descendants
            for (desc in aBmmClass.immediateDescendants) {
                if (doHasPropertyPath(desc, pathParts, index)) {
                    return doPropertyAtPath(desc, pathParts, index)
                }
            }
        }
        throw IllegalStateException("Property not found at path")
    }

    private fun doClassAtPath(aBmmClass: BmmClass, pathParts: List<String>, index: Int): BmmClass {
        val attrName = pathParts[index].substringBefore("[") // Remove any predicate

        if (aBmmClass.hasProperty(attrName)) {
            val prop = aBmmClass.flatProperties[attrName]!!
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
            for (desc in aBmmClass.immediateDescendants) {
                if (doHasPropertyPath(desc, pathParts, index)) {
                    return doClassAtPath(desc, pathParts, index)
                }
            }
        }
        throw IllegalStateException("Class not found at path")
    }
}

/**
 * Extension properties for BmmClass to support supplier caching
 */
internal var BmmClass.suppliersCache: Set<String>?
    get() = _suppliersCache[this]
    set(value) { _suppliersCache[this] = value }

internal var BmmClass.suppliersNonPrimitiveCache: Set<String>?
    get() = _suppliersNonPrimitiveCache[this]
    set(value) { _suppliersNonPrimitiveCache[this] = value }

internal var BmmClass.supplierClosureCache: MutableSet<String>?
    get() = _supplierClosureCache[this]
    set(value) { _supplierClosureCache[this] = value }

private val _suppliersCache = mutableMapOf<BmmClass, Set<String>?>()
private val _suppliersNonPrimitiveCache = mutableMapOf<BmmClass, Set<String>?>()
private val _supplierClosureCache = mutableMapOf<BmmClass, MutableSet<String>?>()
