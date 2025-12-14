package bmmModel.metaClass

import bmmModel.BasicDefinitions
import bmmModel.definitions.BmmBuiltins
import bmmModel.model.BmmModelElement
import bmmModel.definitions.BmmDefinitions
import bmmModel.feature.BmmProperty
import bmmModel.model.BmmModel
import bmmModel.model.BmmPackage
import bmmModel.type.BmmModelType

/**
 * Definition of a class in an object model. A class is type that may be open
 * or closed in terms of other types mentioned within.
 *
 * Converted from Eiffel BMM_CLASS class.
 */
abstract class BmmClass(name: String, documentation: String, abstractFlag: Boolean) :
    BmmModelElement(name, documentation), BmmEntity
{
    // ------------ Access ------------

    /**
     * Reverse reference to parent model
     */
    var bmmModel: BmmModel? = null
        private set

    /**
     * List of directly inheritance parent types, keyed by type name
     */
    val ancestors: MutableMap<String, BmmModelType> = mutableMapOf()

    /**
     * List of attributes defined in this class
     */
    override val properties: MutableMap<String, BmmProperty> = mutableMapOf()

    /**
     * Package this class belongs to
     */
    var bmmPackage: BmmPackage? = null
        private set

    /**
     * Reference to original source schema defining this class
     */
    var sourceSchemaId: String = ""
        private set

    /**
     * List of all inheritance parent class names
     */
    val allAncestorClasses: Set<String>
        get() {
            if (_allAncestorClassesCache == null) {
                val result = mutableSetOf<String>()
                for ((_, ancType) in ancestors) {
                    result.add(ancType.definingClass.name)
                    result.addAll(ancType.definingClass.allAncestorClasses)
                    result.remove(name) // remove own class name
                }
                _allAncestorClassesCache = result
            }
            return _allAncestorClassesCache!!
        }

    /**
     * List of all inheritance parent type names
     */
    val allAncestorTypes: Set<String>
        get() {
            if (_allAncestorTypesCache == null) {
                val result = mutableSetOf<String>()
                for ((key, ancType) in ancestors) {
                    result.add(key)
                    result.addAll(ancType.definingClass.allAncestorTypes)
                }
                _allAncestorTypesCache = result
            }
            return _allAncestorTypesCache!!
        }

    /**
     * List of immediate inheritance descendants
     */
    val immediateDescendants: MutableList<BmmClass> = mutableListOf()

    /**
     * Type names of all descendant classes of this class
     */
    val allDescendants: Set<String>
        get() {
            if (_allDescendantsCache == null) {
                val result = mutableSetOf<String>()
                for (desc in immediateDescendants) {
                    result.add(desc.name)
                    result.addAll(desc.allDescendants)
                }
                _allDescendantsCache = result
            }
            return _allDescendantsCache!!
        }

    /**
     * Fully qualified package name, of form: 'package.package'
     */
    val packagePath: String
        get() {
            require(bmmPackage != null) { "attached package" }
            return bmmPackage!!.path
        }

    /**
     * Fully qualified class name, of form: 'package.package.CLASS'
     */
    val classPath: String
        get() = "$packagePath${BmmDefinitions.PACKAGE_NAME_DELIMITER}$name"

    /**
     * Fully qualified class name prepended with schema id
     */
    val globallyQualifiedPath: String
        get() = "${bmmModel?.modelId ?: ""}${BmmDefinitions.MODEL_NAME_DELIMITER}$classPath"

    /**
     * List of all properties due to current and ancestor classes
     */
    override val flatProperties: Map<String, BmmProperty>
        get() {
            if (_flatPropertiesCache == null) {
                val result = mutableMapOf<String, BmmProperty>()
                // Merge ancestor properties
                for ((_, ancType) in ancestors) {
                    result.putAll(ancType.definingClass.flatProperties)
                }
                // Merge current properties (will override ancestor properties of same name)
                result.putAll(properties)
                _flatPropertiesCache = result
            }
            return _flatPropertiesCache!!
        }

    // ------------ Status Report ------------

    /**
     * True if this class is designated an abstract type.
     * Uses a backing property because the val is treateed as part of the
     * interface inherited from BmmEntity.
     */
    private var _isAbstract: Boolean = abstractFlag
    override val isAbstract: Boolean
        get() = _isAbstract

    /**
     * True if this class is designated a primitive type
     * Uses a backing property because the val is treateed as part of the
     * interface inherited from BmmEntity.
     */
    private var _isPrimitive: Boolean = false
    override val isPrimitive: Boolean
        get() = _isPrimitive

    /**
     * True if this definition overrides a class of the same name in an included schema
     */
    var isOverride: Boolean = false
        private set

    /**
     * True if this class has descendants
     */
    val hasDescendants: Boolean
        get() = immediateDescendants.isNotEmpty()

    /**
     * True if [aClassName] is the name of an ancestor class
     */
    fun hasAncestor(aClassName: String): Boolean = allAncestorClasses.contains(aClassName)

    /**
     * True if [aPropName] valid in this type
     */
    fun hasProperty(aPropName: String): Boolean {
        require(aPropName.isNotEmpty()) { "Attr_name_valid" }
        return flatProperties.containsKey(aPropName)
    }

    /**
     * Determine the property type for [aPropName] in type corresponding to this class
     */
    fun effectivePropertyType(aPropName: String): String {
        require(hasProperty(aPropName)) { "Property_valid" }
        return flatProperties[aPropName]?.bmmType?.typeName ?: BmmDefinitions.UNKNOWN_TYPE_NAME
    }

    /**
     * True if [aClassName] is among the ancestor classes
     */
    fun hasAncestorClass(aClassName: String): Boolean {
        require(aClassName.isNotEmpty()) { "Class_name_valid" }
        return aClassName.equals(BasicDefinitions.ANY_TYPE_NAME, ignoreCase = true) ||
                allAncestorClasses.contains(aClassName)
    }

    // ------------ Modification ------------

    fun setBmmModel(aBmmModel: BmmModel) {
        bmmModel = aBmmModel
    }

    fun setPackage(aPackage: BmmPackage) {
        bmmPackage = aPackage
    }

    fun setSourceSchemaId(anId: String) {
        sourceSchemaId = anId
    }

    fun addAncestor(anAncType: BmmModelType) {
        require(!ancestors.containsValue(anAncType)) { "New_ancestor" }

        ancestors[anAncType.typeName] = anAncType
        anAncType.definingClass.addImmediateDescendant(this)

        // Clear caches
        _allAncestorTypesCache = null
        _allAncestorClassesCache = null
        resetFlatPropertiesCache()

        check(ancestors[anAncType.typeName] == anAncType) { "Ancestor_added" }
    }

    fun setIsOverride() {
        isOverride = true
    }

    fun addProperty(aPropDef: BmmProperty) {
        properties[aPropDef.name] = aPropDef
        resetFlatPropertiesCache()
    }

    // ------------ Factory ------------

    /**
     * Type related to this class
     */
    abstract val type: BmmModelType

    // ------------ Implementation ------------

    internal fun addImmediateDescendant(aClass: BmmClass) {
        if (!immediateDescendants.contains(aClass)) {
            immediateDescendants.add(aClass)
            _allDescendantsCache = null
        }
    }

    private var _flatPropertiesCache: MutableMap<String, BmmProperty>? = null
    private var _allAncestorTypesCache: MutableSet<String>? = null
    private var _allAncestorClassesCache: MutableSet<String>? = null
    private var _allDescendantsCache: MutableSet<String>? = null

    internal fun resetFlatPropertiesCache() {
        _flatPropertiesCache = null
        immediateDescendants.forEach { it.resetFlatPropertiesCache() }
    }
}
