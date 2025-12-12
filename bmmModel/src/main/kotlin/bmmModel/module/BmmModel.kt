package bmmModel.module

import bmmModel.BasicDefinitions
import bmmModel.BmmDefinitions
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumeration
import bmmModel.metaClass.BmmProperty
import bmmModel.metaClass.BmmSimpleClass
import bmmModel.metaType.BmmModelType
import bmmModel.metaType.BmmSimpleType
import com.nedap.archie.paths.PathSegment
import java.io.Serializable
import java.util.*

/**
 * Model of a BMM schema (along with what is inherited from BMM_SCHEMA_CORE).
 */
class BmmModel(name: String) : BmmPackageContainer(name), Serializable {

    /**
     * Model metadata.
     */
    var metaData: BmmModelMetaData = BmmModelMetaData()

    /**
     * Returns the derived name of the model, consisting on model publisher, model name, model release.
     * e.g. `"openEHR_DEMOGRAPHIC_3.1.0"`
     */
    fun modelId(): String {
        return BmmDefinitions.createModelId(metaData.publisher, name, metaData.release)
    }

    /**
     * All classes in this model, including for used generic types,
     * keyed by type name, no spaces.
     */
    val classDefinitions: MutableMap<String, BmmClass> =
        TreeMap(String.CASE_INSENSITIVE_ORDER) // Simulate make_caseless

    /**
     * List of keys in `classDefinitions` of items marked as primitive types.
     */
    val primitiveTypes: Set<String>
        get() = classDefinitions.values
            .filter { it.isPrimitive }
            .map { it.name }
            .toSet()

    /**
     * List of keys in `classDefinitions` of items that are enumeration types.
     */
    val enumerationTypes: Set<String>
        get() = classDefinitions.values
            .filterIsInstance<BmmEnumeration<>>()
            .map { it.name }
            .toSet()

    fun hasClassDefinition(name: String): Boolean {
        return classDefinitions.containsKey(name.uppercase(Locale.getDefault()))
    }

    fun addClassDefinition(bmmClassDefinition: BmmClass) {
        classDefinitions.put(bmmClassDefinition.name.uppercase(Locale.getDefault()), bmmClassDefinition)
    }

    fun addClassDefinition(bmmClassDefinition: BmmClass, packageDefinition: BmmPackage) {
        require ()
        if (getClassDefinition(bmmClassDefinition.getName()) == null) { // && recursiveHasPackage(packageDefinition)) {
            addClassDefinition(bmmClassDefinition)
            packageDefinition.addClass(bmmClassDefinition)
            bmmClassDefinition.setBmmPackage(packageDefinition)
            bmmClassDefinition.setBmmModel(this)
        }
    }

    /**
     * Retrieve the class definition corresponding to typeName (which may contain a generic part) or null
     * if the class is not found.
     *
     * @param typeName the typename to get the class definition for
     * @return the found class definition, or null if it cannot be found
     */
    fun getClassDefinition(typeName: String?): BmmClass {
        return this.classDefinitions.get(BmmDefinitions.typeNameToClassKey(typeName))!!
    }

    /**
     * List of keys in `class_definitions' of items marked as primitive types, as defined in input schema.
     *
     * Note: no caching at this time. This list is created from scratch every time.
     *
     * @return a list of keys of primitive types
     */
    val primitiveTypes: MutableList<String>
        get() {
            val primitives: MutableList<String?> = ArrayList<String?>()
            classDefinitions.forEach { (id: String?, bmmClass: BmmClass?) ->
                if (bmmClass != null && bmmClass.isPrimitiveType()) {
                    primitives.add(id)
                }
            }
            return primitives
        }

    val enumerationTypes: MutableList<String?>
        /**
         * List of keys in `class_definitions' of items that are enumeration types, as defined in input schema.
         *
         * Note: no caching at this time. This list is created from scratch every time.
         *
         * @return
         */
        get() {
            val enumerations: MutableList<String?> = ArrayList<String?>()
            classDefinitions.forEach { (id: String?, bmmClass: BmmClass?) ->
                if (bmmClass != null && bmmClass is BmmEnumeration<*>) {
                    enumerations.add(id)
                }
            }
            return enumerations
        }

    /**
     * Retrieve the enumeration definition corresponding to `a_type_name'.
     *
     * @param bmmEnumerationName
     * @return
     */
    fun getEnumerationDefinition(bmmEnumerationName: String?): BmmEnumeration<*>? {
        throw UnsupportedOperationException("Not yet implemented")
    }

    /**
     * True if `a_ms_property_type' is a valid 'MS' dynamic type for `a_property' in BMM type `a_bmm_type_name'.
     * 'MS' conformance means 'model-semantic' conformance, which abstracts away container types like List&lt;&gt;, Set&lt;&gt;
     * etc and compares the dynamic type with the relation target type in the UML sense, i.e. regardless of whether
     * there is single or multiple containment.
     *
     * @param bmmTypeName
     * @param bmmPropertyName
     * @param msPropertyName
     * @return
     */
    fun isMsConformantPropertyType(bmmTypeName: String?, bmmPropertyName: String?, msPropertyName: String?): Boolean {
        throw UnsupportedOperationException("Not yet implemented")
    }

    /**
     * Return true if propertyPath exists within a type, including among flat properties
     * and descendant classes (i.e. compute dynamic attachment possibilities).
     * @param typeName : type within which to find the property
     * @param propertyPath : path
     * @return BmmProperty
     */
    fun hasPropertyAtPath(typeName: String?, propertyPath: String?): Boolean {
        return propertyAtPath(typeName, propertyPath) != null
    }

    /**
     * Return BmmProperty object at a path within a type, including among flat properties
     * and descendant classes (i.e. compute dynamic attachment possibilities).
     * precondition hasPropertyAtPath ()
     * @param typeName : type within which to find the property
     * @param propertyPath : path
     * @return BmmProperty
     */
    fun propertyAtPath(typeName: String?, propertyPath: String?): BmmProperty<*>? {
        val bmmClass = getClassDefinition(typeName)
        if (bmmClass != null) {
            return propertyAtPath(bmmClass, APathQuery(propertyPath).getPathSegments())
        } else {
            return null
        }
    }

    private fun propertyAtPath(bmmClass: BmmClass, pathSegments: MutableList<PathSegment?>): BmmProperty<*>? {
        var result: BmmProperty<*>? = null
        val nodeName: String? = pathSegments.get(0).getNodeName()
        if (bmmClass.hasFlatPropertyWithName(nodeName)) {
            if (pathSegments.size == 1) {
                result = bmmClass.getFlatProperties().get(nodeName)
            } else {
                val bmmPropTypeClass = getClassDefinition(
                    bmmClass.getFlatProperties().get(nodeName)!!.getType().getEffectiveType().typeBaseName()
                )
                if (bmmPropTypeClass != null) {
                    result = propertyAtPath(bmmPropTypeClass, pathSegments.subList(1, pathSegments.size))
                }
            }
        } else {
            for (descClass in bmmClass.getImmediateDescendants()) {
                val descClassProperty = propertyAtPath(getClassDefinition(descClass), pathSegments)
                if (descClassProperty != null) {
                    result = descClassProperty
                    break
                }
            }
        }
        return result
    }

    /**
     * Return all ancestor types of `a_class_name' up to root class (usually 'ANY', 'Object' or something similar).
     * Does not include current class. Returns empty list if none.
     *
     * @param bmmClassName
     * @return
     */
    fun getAllAncestorClasses(bmmClassName: String?): MutableList<String?> {
        val classMap: MutableMap<String?, BmmClass?> = LinkedHashMap<String?, BmmClass?>()
        val bmmClass = getClassDefinition(bmmClassName)
        populateAllAncestorClassMap(bmmClass, classMap)
        return ArrayList<String?>(classMap.keys)
    }

    fun getAllAncestorClassObjects(bmmClass: BmmClass): MutableMap<String?, BmmClass?> {
        val result: MutableMap<String?, BmmClass?> = LinkedHashMap<String?, BmmClass?>()
        populateAllAncestorClassMap(bmmClass, result)
        return result
    }

    protected fun populateAllAncestorClassMap(bmmClass: BmmClass, classMap: MutableMap<String?, BmmClass?>) {
        bmmClass.getAncestors().forEach { (className: String?, typeDef: BmmModelType?) ->
            classMap.put(className, typeDef!!.getBaseClass())
            populateAllAncestorClassMap(typeDef.getBaseClass(), classMap)
        }
    }

    fun getAllDescendantClassObjects(bmmClass: BmmClass): MutableMap<String?, BmmClass?> {
        val result: MutableMap<String?, BmmClass?> = LinkedHashMap<String?, BmmClass?>()
        this.classDefinitions.forEach { (className: String?, classDef: BmmClass?) ->
            val allAncestors = getAllAncestorClassObjects(classDef!!)
            if (allAncestors.containsKey(bmmClass.getName())) {
                result.put(classDef.getName(), classDef)
            }
        }
        return result
    }

    val anyClassDefinition: BmmSimpleClass?
        get() {
            if (getClassDefinition(BasicDefinitions.ANY_TYPE) != null) {
                return getClassDefinition(BasicDefinitions.ANY_TYPE) as BmmSimpleClass?
            }
            val result = BmmSimpleClass(BasicDefinitions.ANY_TYPE, null, false)
            result.setAbstract(true)
            result.setDocumentation("Root class of type system")
            return result
        }

    val anyTypeDefinition: BmmSimpleType
        get() = BmmSimpleType(this.anyClassDefinition)

    /**
     * Check descendant relation
     *
     * @param descendantType
     * @param ancestorType
     * @return
     */
    fun descendantOf(descendantType: String?, ancestorType: String?): Boolean {
        return getClassDefinition(descendantType).findAllAncestors().contains(ancestorType)
    }

    /**
     * Check conformance of `a_desc_type' to `an_anc_type'; the types may be generic, and may contain open generic
     * parameters like 'T' etc. These are replaced with their appropriate constrainer types, or Any during the conformance
     * testing process.
     *
     * Conformance is found if:
     *
     * [base class test] types are non-generic, and either type names are identical, or else `a_desc_type' has
     * `an_anc_type' in its ancestors both types are generic and pass base class test; number of generic params matches,
     * and each generic parameter type, after 'open parameter' substitution, recursively passes `type_name_conforms_to'
     * test descendant type is generic and ancestor type is not, and they pass base classes test
     *
     * @param descendantType
     * @param ancestorType
     * @return
     */
    fun doesTypeConformTo(descendantType: String?, ancestorType: String?): Boolean {
        throw UnsupportedOperationException("Not yet implememented")
    }

    /**
     * Get names of all immediate supplier classes to the type aTypeName
     * @param typeName
     * @return
     */
    fun suppliers(typeName: String?): MutableSet<String?> {
        val bmmClass = getClassDefinition(typeName)
        val result: MutableSet<String?> = HashSet<String?>()

        for (bmmProperty in bmmClass.getFlatProperties().values) {
            val ftl = bmmProperty.getType().getFlattenedTypeList()
            result.addAll(ftl)
            for (type in ftl) {
                result.addAll(getClassDefinition(type).getImmediateDescendants())
            }
        }

        return result
    }

    /**
     * Get names of all supplier classes in reachability closure to the type aTypeName
     * @param typeName
     * @return
     */
    fun supplierClosure(typeName: String?): MutableSet<String?> {
        val bmmClass = getClassDefinition(typeName)
        val immediateSuppliers: MutableSet<String?>
        val result: MutableSet<String?> = HashSet<String?>()

        val closureTypesDone: MutableSet<String?> = HashSet<String?>()
        closureTypesDone.add(bmmClass.getName())
        immediateSuppliers = suppliers(typeName)
        result.addAll(immediateSuppliers)

        for (immSupp in immediateSuppliers) {
            if (!closureTypesDone.contains(immSupp)) {
                result.addAll(supplierClosure(immSupp))
                closureTypesDone.add(immSupp)
            }
        }

        return result
    }

    fun effectivePropertyType(typeName: String?, propertyName: String?): String? {
        val bmmClass = getClassDefinition(typeName)
        if (bmmClass == null) {
            return BmmDefinitions.UNKNOWN_TYPE_NAME
        }
        return bmmClass.effectivePropertyType(propertyName)
    }

    /****************************************************************************
     * From Bmm Schema Core
     */
    var rmPublisher: String?
        /**
         * Returns the publisher of model expressed in the schema.
         *
         * @return
         */
        get() = bmmSchemaCore.getRmPublisher()
        /**
         * Sets the publisher of model expressed in the schema.
         *
         * @param rmPublisher
         */
        set(rmPublisher) {
            bmmSchemaCore.setRmPublisher(rmPublisher)
        }

    var rmRelease: String?
        /**
         * Returns the release of model expressed in the schema as a 3-part numeric, e.g. "3.1.0" .
         *
         * @return
         */
        get() = bmmSchemaCore.getRmRelease()
        /**
         * Sets the release of model expressed in the schema as a 3-part numeric, e.g. "3.1.0" .
         *
         * @param rmRelease
         */
        set(rmRelease) {
            bmmSchemaCore.setRmRelease(rmRelease)
        }

    var schemaName: String?
        /**
         * Returns the name of model expressed in schema; a 'schema' usually contains all of the packages of one 'model'
         * of a publisher. A publisher with more than one model can have multiple schemas. Persisted attribute.
         *
         * @return
         */
        get() = bmmSchemaCore.getSchemaName()
        /**
         * Sets the name of model expressed in schema; a 'schema' usually contains all of the packages of one 'model'
         * of a publisher. A publisher with more than one model can have multiple schemas. Persisted attribute.
         *
         * @param schemaName
         */
        set(schemaName) {
            bmmSchemaCore.setSchemaName(schemaName)
        }

    var schemaRevision: String?
        /**
         * Returns the revision of schema.
         *
         * @return
         */
        get() = bmmSchemaCore.getSchemaRevision()
        /**
         * Sets the revision of schema.
         *
         * @param schemaRevision
         */
        set(schemaRevision) {
            bmmSchemaCore.setSchemaRevision(schemaRevision)
        }

    var schemaLifecycleState: String?
        /**
         * Returns the lifecycle state of the schema.
         *
         * @return
         */
        get() = bmmSchemaCore.getSchemaLifecycleState()
        /**
         * Sets the lifecycle state of the schema.
         *
         * @param schemaLifecycleState
         */
        set(schemaLifecycleState) {
            bmmSchemaCore.setSchemaLifecycleState(schemaLifecycleState)
        }

    var schemaAuthor: String?
        /**
         * Returns the primary author of schema.
         *
         * @return
         */
        get() = bmmSchemaCore.getSchemaAuthor()
        /**
         * Sets the primary author of schema.
         *
         * @param schemaAuthor
         */
        set(schemaAuthor) {
            bmmSchemaCore.setSchemaAuthor(schemaAuthor)
        }

    var schemaDescription: String?
        /**
         * Returns the description of schema.
         *
         * @return
         */
        get() = bmmSchemaCore.getSchemaDescription()
        /**
         * Sets the description of schema.
         *
         * @param schemaDescription
         */
        set(schemaDescription) {
            bmmSchemaCore.setSchemaDescription(schemaDescription)
        }

    var schemaContributors: MutableList<String?>?
        /**
         * Returns the contributing authors of schema.
         *
         * @return
         */
        get() = bmmSchemaCore.getSchemaContributors()
        /**
         * Sets the contributing authors of schema.
         *
         * @param schemaContributors
         */
        set(schemaContributors) {
            bmmSchemaCore.setSchemaContributors(schemaContributors)
        }

    var archetypeParentClass: String?
        /**
         * Returns the name of a parent class used within the schema to provide archetype capability, enabling filtering of
         * classes in RM visualisation. If empty, 'Any' is assumed. Persisted attribute.
         *
         * @return
         */
        get() = bmmSchemaCore.getArchetypeParentClass()
        /**
         * Sets the name of a parent class used within the schema to provide archetype capability, enabling filtering of
         * classes in RM visualisation. If empty, 'Any' is assumed. Persisted attribute.
         *
         * @param archetypeParentClass
         */
        set(archetypeParentClass) {
            bmmSchemaCore.setArchetypeParentClass(archetypeParentClass)
        }

    var archetypeDataValueParentClass: String?
        /**
         * Returns the name of a parent class of logical 'data types' used within the schema to provide archetype capability, enabling
         * filtering of classes in RM visualisation. If empty, 'Any' is assumed. Persisted attribute.
         *
         * @return
         */
        get() = bmmSchemaCore.getArchetypeDataValueParentClass()
        /**
         * Sets the name of a parent class of logical 'data types' used within the schema to provide archetype capability,
         * enabling filtering of classes in RM visualisation. If empty, 'Any' is assumed. Persisted attribute.
         *
         * @param archetypeDataValueParentClass
         */
        set(archetypeDataValueParentClass) {
            bmmSchemaCore.setArchetypeDataValueParentClass(archetypeDataValueParentClass)
        }

    var archetypeRmClosurePackages: MutableList<String?>?
        /**
         * List of top-level package paths that provide the RM 'model' part in archetype identifiers, e.g. the path "org.openehr.ehr"
         * gives "EHR" in "openEHR-EHR". Within this namespace, archetypes can be based on any class reachable from classes defined directly in these packages.
         *
         * @return
         */
        get() = bmmSchemaCore.getArchetypeRmClosurePackages()
        /**
         * Returns the list of top-level package paths that provide the RM 'model' part in achetype identifiers, e.g. the path
         * "org.openehr.ehr" gives "EHR" in "openEHR-EHR". Within this namespace, archetypes can be based on any class reachable
         * from classes defined directly in these packages.
         *
         * @param rmClosurePackages
         */
        set(rmClosurePackages) {
            bmmSchemaCore.setArchetypeRmClosurePackages(rmClosurePackages)
        }

    /**
     * Method adds a top-level package paths that provide the RM 'model' part in achetype identifiers, e.g. the path
     * "org.openehr.ehr" gives "EHR" in "openEHR-EHR". Within this namespace, archetypes can be based on any class reachable from classes defined directly in these packages.
     *
     * @param rmClosurePackage
     */
    public override fun addArchetypeRmClosurePackage(rmClosurePackage: String?) {
        bmmSchemaCore.addArchetypeRmClosurePackage(rmClosurePackage)
    }

    var archetypeVisualizeDescendantsOf: String?
        /**
         * Method returns a class whose descendants should be made visible in tree and grid renderings of the archetype
         * definition, if archetype_parent_class is not set, designate . For openEHR and CEN this class is normally the
         * same as the archetype_parent_class, i.e. LOCATABLE and RECORD_COMPONENT respectively. It is typically set for CEN,
         * because archetype_parent_class may not be stated, due to demographic types not inheriting from it.
         *
         * @return
         */
        get() = bmmSchemaCore.getArchetypeVisualizeDescendantsOf()
        /**
         * Method a class whose descendants should be made visible in tree and grid renderings of the archetype
         * definition, if archetype_parent_class is not set, designate . For openEHR and CEN this class is normally the
         * same as the archetype_parent_class, i.e. LOCATABLE and RECORD_COMPONENT respectively. It is typically set for CEN,
         * because archetype_parent_class may not be stated, due to demographic types not inheriting from it.
         *
         * @param archetypeVisualizeDescendantsOf
         */
        set(archetypeVisualizeDescendantsOf) {
            bmmSchemaCore.setArchetypeVisualizeDescendantsOf(archetypeVisualizeDescendantsOf)
        }

    val schemaId: String
        /**
         * Returns the derived name of schema, based on model publisher, model name, model release.
         *
         * @return
         */
        get() = bmmSchemaCore.getSchemaId()

    var modelName: String?
        get() = bmmSchemaCore.getModelName()
        set(modelName) {
            this.bmmSchemaCore.setModelName(modelName)
        }
}
