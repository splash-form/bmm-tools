package bmmModel.metaClass

import bmmModel.BasicDefinitions
import bmmModel.model.BmmModelElement
import bmmModel.definitions.BmmDefinitions
import bmmModel.feature.BmmFeature
import bmmModel.feature.BmmFunction
import bmmModel.feature.BmmProperty
import bmmModel.transform.BmmClassFlattener
import bmmModel.model.BmmPackage
import bmmModel.transform.BmmClassProjection
import bmmModel.type.BmmModelType
import java.io.File

/**
 * Definition of a class in an object model. A class is type that may be open
 * or closed in terms of other types mentioned within.
 *
 * Converted from Eiffel BMM_CLASS class.
 */
abstract class BmmClass(name: String, documentation: String, abstractFlag: Boolean) :
    BmmModelElement(name, documentation), BmmEntity, Cloneable {

    // ------------ Meta-model ------------
    open val metaTypeName: String
        get() = BmmDefinitions.SYM_CLASS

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
     * List of all feature groups defined in this class, keyed by name
     */
    private var _featureGroups: MutableMap<String, BmmFeatureGroup> = mutableMapOf()

    val featureGroups: Map<String, BmmFeatureGroup>
        get() = _featureGroups

    fun featureGroup(groupName: String): BmmFeatureGroup {
        return featureGroups[groupName]!!
    }

    /**
     * List of features defined in this class, keyed by name
     */
    override val features: MutableMap<String, BmmFeature>
        get() {
            val result = mutableMapOf<String, BmmFeature>()
            featureGroups.forEach { (_, group) ->
                result.putAll(group.features)
            }
            return result
        }

    fun hasFeatureGroup(name: String): Boolean {
        return featureGroups.containsKey(name)
    }

    fun hasFeatureWithName(featureName: String): Boolean {
        return features.containsKey(featureName)
    }

    fun featureWithName(featureName: String): BmmFeature {
        require(hasFeatureWithName(featureName)) { "Feature_valid" }

        return features[featureName]!!
    }

    fun hasFeature(feature: BmmFeature): Boolean {
        return features.containsValue(feature)
    }

    fun featureGroupOf(feature: BmmFeature): BmmFeatureGroup? {
        require(hasFeature(feature)) { "Feature_valid" }

        var result: BmmFeatureGroup? = null
        for (group in featureGroups.values) {
            if (group.features.containsValue(feature)) {
                result = group
                break
            }
        }
        return result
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

    val packageFilePath: String
        get() = packagePath.replace(BmmDefinitions.PACKAGE_NAME_DELIMITER, File.separatorChar)

    /**
     * Relative path to differential (source) class file, including an extension, which will add ".extension"
     * to the end. Use empty string for no extension.
     */
    fun classRelFilePath(extension: String): String {
        val extStr = if (extension.isEmpty()) "" else ".$extension"
        return "$packageFilePath${File.separator}${name}$extStr"
    }

    /**
     * Relative path to inheritance-flattened class file, including an extension, of form
     * <classRelFilePath>-flat.<extension>
     * Use empty string for no extension.
     */
    fun classRelFilePathFlat(extension: String): String {
        val extStr = if (extension.isEmpty()) "" else ".$extension"
        return "$packageFilePath${File.separator}${name}-flat$extStr"
    }

    /**
     * Same as classRelFilePathFlat, except allows a custom variant in the name, i.e.
     * <classRelFilePath>-<variant>.<extension>
     * Use empty string for no extension.
     */
    fun classRelFilePathCustom(variant: String, extension: String): String {
        val extStr = if (extension.isEmpty()) "" else ".$extension"
        return "$packageFilePath${File.separator}${name}-$variant$extStr"
    }

    /**
     * List of invariants, keyed by name
     */
    private var _invariants: MutableMap<String, BmmFunction> = mutableMapOf()

    val invariants: Map<String, BmmFunction>
        get() = _invariants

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
     * True if this class is a generated flattened class
     */
    var isFlat: Boolean = false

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

        return asFlat().features.containsKey(aPropName) && asFlat().features[aPropName] is BmmProperty
    }

    /**
     * Determine the property type for [aPropName] in type corresponding to this class
     */
    fun effectivePropertyType(aPropName: String): String {
        require(hasProperty(aPropName)) { "Property_valid" }

        return asFlat().features[aPropName]?.bmmType?.typeName ?: BmmDefinitions.UNKNOWN_TYPE_NAME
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
        _flatCache = null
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
        _flatCache = null

        check(ancestors[anAncType.typeName] == anAncType) { "Ancestor_added" }
    }

    fun setIsOverride() {
        isOverride = true
    }

    /**
     * Create an empty feature group with name 'groupName'
     */
    fun addFeatureGroup(groupName: String) {
        require(!hasFeatureGroup(groupName)) { "Feature_group_valid" }

        _featureGroups[groupName] = BmmFeatureGroup(groupName)
        _flatCache = null
    }

    /**
     * Add a feature to a feature group. If the feature has the same name as an existing feature,
     * it must be in the same feature group, and it will replace it.
     */
    fun addFeature(groupName: String, feature: BmmFeature) {
        require(hasFeatureGroup(groupName)) { "Feature_group_valid" }
        require(!hasFeatureWithName(feature.name)
                || featureGroupOf(featureWithName(feature.name))!!.name == groupName)
        { "Feature_in_same_group: class $name: feature with name ${feature.name} already exists in group ${featureGroupOf(featureWithName(feature.name))!!.name}" }

        featureGroup(groupName).add(feature)
        _flatCache = null
        if (feature is BmmProperty) {
            _propertiesCache = null
            _flatPropertiesCache = null
        }
    }

    fun removeFeature(groupName: String, feature: BmmFeature) {
        require(hasFeature(feature)) { "Feature_valid" }
        require(featureGroupOf(feature)!!.name == groupName) { "Feature_group_valid" }

        featureGroup(groupName).remove(feature)
        _flatCache = null
        if (feature is BmmProperty) {
            _propertiesCache = null
            _flatPropertiesCache = null
        }
    }

    // ------------ Factory ------------

    /**
     * Type related to this class
     */
    abstract val type: BmmModelType

    public override fun clone(): BmmClass {
        val result = super.clone() as BmmClass
        result.cloneClassCollections()
        return result
    }

    private fun cloneClassCollections() {
        // clone feature groups, such that the feature list in
        // each group is cloned as well
        val newFeatureGroups = mutableMapOf<String, BmmFeatureGroup>()
        featureGroups.forEach { (fgName, featGroup) ->
            val newFeatGroup = BmmFeatureGroup(fgName)
            newFeatGroup.setFeatures(featGroup.features.values.toList())
            newFeatureGroups[fgName] = newFeatGroup
        }
        _featureGroups = newFeatureGroups

        // clone invariants
        _invariants = invariants.toMutableMap()
    }

    /**
     * inheritance flattened form of class
     */
    open fun asFlat():BmmClass {
        if (_flatCache == null)
            _flatCache = BmmClassFlattener(this).flatten()

        return _flatCache!!
    }

    /**
     * properties-only projection of class
     */
    open fun asProperties():BmmClass {
        if (_propertiesCache == null)
            _propertiesCache = BmmClassProjection(this).properties()

        return _propertiesCache!!
    }


    /**
     * inheritance-flattened, properties-only projection of class
     */
    open fun asFlatProperties():BmmClass {
        if (_flatPropertiesCache == null)
            _flatPropertiesCache = BmmClassProjection(asFlat()).properties()

        return _flatPropertiesCache!!
    }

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

    protected var _flatCache: BmmClass? = null
    protected var _propertiesCache: BmmClass? = null
    protected var _flatPropertiesCache: BmmClass? = null

}
