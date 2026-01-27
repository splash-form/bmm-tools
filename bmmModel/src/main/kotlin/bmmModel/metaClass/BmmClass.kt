package bmmModel.metaClass

import bmmModel.BasicDefinitions
import bmmModel.model.BmmModelElement
import bmmModel.definitions.BmmDefinitions
import bmmModel.feature.BmmConstant
import bmmModel.feature.BmmFeature
import bmmModel.feature.BmmFunction
import bmmModel.feature.BmmProcedure
import bmmModel.feature.BmmProperty
import bmmModel.feature.BmmSingleton
import bmmModel.model.BmmPackage
import bmmModel.type.BmmModelType
import java.io.File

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
     * Package this class belongs to
     */
    var bmmPackage: BmmPackage = BmmPackage("unknown", "unknown")
        private set

    /**
     * List of directly inherited parent types, keyed by type name
     */
    val ancestors: MutableMap<String, BmmModelType> = mutableMapOf()

    /**
     * List of features defined in this class, keyed by name
     */
    override val features: MutableMap<String, BmmFeature>
        get() {
            val result = mutableMapOf<String, BmmFeature>()
            featureGroups.forEach { _, group ->
                group.features.forEach { feature ->
                    result[feature.name] = feature
                }
            }
            return result
        }

    /**
     * List of all feature groups defined in this class, keyed by name
     */
    val featureGroups: MutableMap<String, BmmFeatureGroup> = mutableMapOf()

    fun featureGroup(groupName: String): BmmFeatureGroup {
        return featureGroups[groupName]!!
    }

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
            return bmmPackage.path
        }

    /**
     * Fully qualified class name, of form: 'package.package.Class'
     */
    val classPath: String
        get() = "$packagePath${BmmDefinitions.PACKAGE_NAME_DELIMITER}$name"

    /**
     * Fully qualified class name prepended with schema id
     */
    val globallyQualifiedPath: String
        get() = "${BmmDefinitions.MODEL_NAME_DELIMITER}$classPath"

    /**
     * Relative path to class file'
     */
    val classRelFilePath: String
        get() {
            val pkgFilePath = packagePath.replace(BmmDefinitions.PACKAGE_NAME_DELIMITER, File.separatorChar)
            return "$pkgFilePath${File.separator}${name}.${BmmDefinitions.BMM3_MODEL_FILE_EXTENSION}"
        }

    /**
     * List of all properties due to current and ancestor classes, under feature groups
     */
    val flatFeatureGroups: Map<String, BmmFeatureGroup>
        get() {
            val result = mutableMapOf<String, BmmFeatureGroup>()

            if (_flatFeatureGroupsCache == null) {
                // Merge ancestor properties
                ancestors.forEach { _, ancType ->
                    ancType.definingClass.flatFeatureGroups.forEach { groupName, group ->
                        if (!result.containsKey(groupName))
                            result[groupName] = BmmFeatureGroup(groupName)
                        group.features.forEach { feature ->
                            result[groupName]!!.addFeature(feature)
                        }
                    }
                }

                // Merge current properties (will override ancestor properties of same name)
                featureGroups.forEach { groupName, group ->
                    if (!result.containsKey(groupName))
                        result[groupName] = BmmFeatureGroup(groupName)
                    group.features.forEach { feature ->
                        result[groupName]!!.addFeature(feature)
                    }
                }
                _flatFeatureGroupsCache = result
            } else
                // rewrite into new Map, because this is a val, and the cache is a var
                _flatFeatureGroupsCache!!
                    .forEach { (key, value) -> result[key] = value }

            return result
        }

    /**
     * List of all properties due to current and ancestor classes
     */
    override val flatFeatures: Map<String, BmmFeature>
        get() {
            val result = mutableMapOf<String, BmmFeature>()

            flatFeatureGroups.forEach { key, group ->
                result.putAll(group.features.associate { feature -> feature.name to feature })
            }

            return result
        }

    /**
     * List of invariants, keyed by name
     */
    // val invariants: MutableMap<String, Bmm> = mutableMapOf()

    // ------------ Status Report ------------

    /**
     * True if this class is designated an abstract type.
     */
    override val isAbstract: Boolean = abstractFlag

    /**
     * True if this class is designated a built-in type
     */
    override var isBuiltin: Boolean = false

    /**
     * True if this definition overrides a class of the same name in an included schema
     */
    var isOverride: Boolean = false
        private set

    /**
     * True if this class has descendants
     */
    fun hasDescendants(): Boolean = immediateDescendants.isNotEmpty()

    /**
     * True if this class has descendants
     */
    fun hasAncestors(): Boolean = ancestors.isNotEmpty()

    /**
     * True if [aClassName] is the name of an ancestor class
     */
    fun hasAncestor(aClassName: String): Boolean = allAncestorClasses.contains(aClassName)

    /**
     * True if [aPropName] valid in this type
     */
    fun hasProperty(aPropName: String): Boolean {
        require(aPropName.isNotEmpty()) { "Attr_name_valid" }

        return flatFeatures.containsKey(aPropName) && flatFeatures[aPropName] is BmmProperty
    }

    /**
     * Determine the property type for [aPropName] in type corresponding to this class
     */
    fun effectivePropertyType(aPropName: String): String {
        require(hasProperty(aPropName)) { "Property_valid" }

        return flatFeatures[aPropName]?.bmmType?.typeName ?: BmmDefinitions.UNKNOWN_TYPE_NAME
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

    fun setPackage(aPackage: BmmPackage) {
        bmmPackage = aPackage
    }

    fun addAncestor(anAncType: BmmModelType) {
        require(!ancestors.containsValue(anAncType)) { "New_ancestor" }
        require(!anAncType.definingClass.hasAncestor(name)) {
            "No_cycles: adding inheritance from $name to ${anAncType.definingClass.name} will create a cycle"
        }

        ancestors[anAncType.typeName] = anAncType
        anAncType.definingClass.addImmediateDescendant(this)

        // Clear caches
        _allAncestorTypesCache = null
        _allAncestorClassesCache = null
        resetFlatFeatureGroupsCache()

        check(ancestors[anAncType.typeName] == anAncType) { "Ancestor_added" }
    }

    fun setIsOverride() {
        isOverride = true
    }

    fun addProperty(featGroup: String, aFeatDef: BmmProperty) {
        featureGroup(featGroup).addFeature(aFeatDef)
        resetFlatFeatureGroupsCache()
    }

    fun addConstant(featGroup: String, aFeatDef: BmmConstant) {
        featureGroup(featGroup).addFeature(aFeatDef)
        resetFlatFeatureGroupsCache()
    }

    fun addSingleton(featGroup: String, aFeatDef: BmmSingleton) {
        featureGroup(featGroup).addFeature(aFeatDef)
        resetFlatFeatureGroupsCache()
    }

    fun addFunction(featGroup: String, aFeatDef: BmmFunction) {
        featureGroup(featGroup).addFeature(aFeatDef)
        resetFlatFeatureGroupsCache()
    }

    fun addProcedure(featGroup: String, aFeatDef: BmmProcedure) {
        featureGroup(featGroup).addFeature(aFeatDef)
        resetFlatFeatureGroupsCache()
    }

    fun addFeatureGroup(aFeatureGroup: BmmFeatureGroup) {
        featureGroups[aFeatureGroup.name] = aFeatureGroup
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


    private var _allAncestorTypesCache: MutableSet<String>? = null
    private var _allAncestorClassesCache: MutableSet<String>? = null
    private var _allDescendantsCache: MutableSet<String>? = null

    private var _flatFeatureGroupsCache: MutableMap<String, BmmFeatureGroup>? = null

    internal fun resetFlatFeatureGroupsCache() {
        _flatFeatureGroupsCache = null
        immediateDescendants.forEach { it.resetFlatFeatureGroupsCache() }
    }
}
