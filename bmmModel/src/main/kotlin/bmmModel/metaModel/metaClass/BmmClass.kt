package org.splashform.bmmModel.metaModel.metaClass

import org.splashform.bmmModel.definitions.BasicDefinitions
import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.definitions.BmmDefinitions
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmProperty
import org.splashform.bmmModel.metaModel.feature.BmmTaggedExpression
import org.splashform.bmmModel.transform.BmmClassFlattener
import org.splashform.bmmModel.metaModel.model.BmmPackage
import org.splashform.bmmModel.transform.BmmClassProjection
import org.splashform.bmmModel.metaModel.type.BmmModelType
import org.splashform.bmmModel.util.BmmInheritanceGraph
import java.io.File

/**
 * Definition of a class in an object model. A class is type that may be open
 * or closed in terms of other types mentioned within.
 */
abstract class BmmClass(srcDesc: BmmSourceArtifact, name: String, documentation: String, abstractFlag: Boolean) :
    BmmModule(srcDesc, name, documentation), BmmEntity, Cloneable {

    // ------------------------- Meta-model -------------------------

    open val metaTypeName: String
        get() = BmmSyntaxDefinitions.SYM_CLASS

    /**
     * Model library component. The value of this field will depend on the class library
     * in use. Here. 'component' is used to mark classes as being within one of any
     * number of low-coupled components. Checking its value might be used to (for example)
     * determine whether to treat instances as UML 'attributes' in diagrams, or to determine
     * dependency to another class.
     */
    var component: String = ""

    // ------------------------- Access -------------------------

    /**
     * Package (in the UML or Java sense) this class belongs to.
     */
    var bmmPackage: BmmPackage = BmmPackage(".", "unknown", "unknown")
        private set

    /**
     * List of directly inherited parent types, keyed by type name
     */
    val inheritanceParents: MutableMap<String, BmmModelType> = mutableMapOf()

    /**
     * Source lines on which inheritance parents are declared, keyed by type name
     */
    private val inheritanceParentLines: MutableMap<String, Int> = mutableMapOf()

    /**
     * Source line on which inheritance parent [aTypeName] is declared; if unknown, the line of the class.
     */
    fun inheritanceParentLine(aTypeName: String): Int =
        inheritanceParentLines[aTypeName]?.takeIf { it > 0 } ?: sourceLine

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
     * List of features defined in this class, keyed by name; extracted from feature groups.
     */
    override val features: MutableMap<String, BmmFeature>
        get() {
            val result = mutableMapOf<String, BmmFeature>()
            featureGroups.forEach { (_, group) ->
                result.putAll(group.features)
            }
            return result
        }

    /**
     * Return true if the feature group 'name' exists in this class.
     */
    fun hasFeatureGroup(name: String): Boolean {
        return featureGroups.containsKey(name)
    }

    /**
     * Return true if the feature with 'name' exists in this class.
     */
    fun hasFeature(featureName: String): Boolean {
        return features.containsKey(featureName)
    }

    /**
     * Return the feature with 'name', if it exists in this class. If not, a
     * pre-condition violation will be triggered.
     */
    fun feature(featureName: String): BmmFeature {
        require(hasFeature(featureName)) { "Feature_valid" }

        return features[featureName]!!
    }

    /**
     * Return true if the feature object 'feature' exists in this class.
     */
    fun hasBmmFeature(feature: BmmFeature): Boolean {
        return features.containsValue(feature)
    }

    /**
     * Return the feature group of a feature. Assumes 'feature' exists in
     * this class; if not, a precondition violation is triggered.
     */
    fun featureGroupOf(feature: BmmFeature): BmmFeatureGroup? {
        require(hasBmmFeature(feature)) { "Feature_valid" }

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
     * List of all inheritance parent class names.
     */
    fun allAncestorClassNames(): Set<String> {
        return ancestorsGraph().allAncestorNames
    }

    /**
     * Return the inheritance ancestors of this class as a graph structure.
     */
    fun ancestorsGraph(): BmmInheritanceGraph {
        var result: BmmInheritanceGraph
        if (_ancestorsGraphCache != null)
            result = _ancestorsGraphCache!!
        else
            result = BmmInheritanceGraph(this)

        if (isBuilt)
            _ancestorsGraphCache = result

        return result
    }

    /**
     * List of all inheritance parent type names
     */
    val allAncestorTypes: Set<String>
        get() {
            var result = mutableSetOf<String>()
            if (_allAncestorTypesCache != null)
                result = _allAncestorTypesCache!!
            else {
                inheritanceParents.forEach { (key, ancType) ->
                    result.add(key)
                    result.addAll(ancType.definingClass.allAncestorTypes)
                }
            }
            if (isBuilt)
                _allAncestorTypesCache = result

            return result
        }

    /**
     * List of immediate inheritance descendants
     */
    val immediateDescendants: MutableList<BmmClass> = mutableListOf()

    /**
     * Type names of all descendant classes of this class
     */
    val allDescendants: Set<BmmClass>
        get() {
            var result = mutableSetOf<BmmClass>()

            if (_allDescendantsCache != null)
                result = _allDescendantsCache!!
            else
                immediateDescendants.forEach { desc ->
                    result.add(desc)
                    result.addAll(desc.allDescendants)
                }

            if (isBuilt)
                _allDescendantsCache = result

            return result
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
        get() = "$packagePath${BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER}$name"

    /**
     * Fully qualified class name prepended with schema id
     */
    val globallyQualifiedPath: String
        get() = "${BmmSyntaxDefinitions.MODEL_NAME_DELIMITER}$classPath"

    val packageFilePath: String
        get() = packagePath.replace(BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER, File.separatorChar)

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
     * Internal representation of invariants, keyed by name.
     */
    private var _invariants: MutableMap<String, BmmTaggedExpression> = mutableMapOf()

    /**
     * List of invariants, keyed by name.
     */
    val invariants: Map<String, BmmTaggedExpression>
        get() = _invariants

    // ------------------------- Status Report -------------------------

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
     * True if this class has ancestors, other than Any (if we include Any, this operation
     * always returns true).
     */
    fun hasAncestors(): Boolean = inheritanceParents.size > 1 ||
            inheritanceParents.size == 1 && !inheritanceParents.containsKey(BasicDefinitions.ANY_TYPE_NAME)

    /**
     * True if [aClassName] is the name of an ancestor class; excludes Any, which is an ancestor of everything.
     */
    fun hasAncestor(aClassName: String): Boolean = ancestorsGraph().hasAncestor(aClassName)

    /**
     * True if [aClassName] is the name of an immediate ancestor class; excludes Any, which is an ancestor of everything.
     */
    fun hasInheritanceParent(aClassName: String): Boolean = inheritanceParents.containsKey(aClassName)

    /**
     * True if [aPropName] valid in this type
     */
    fun hasFlatProperty(aPropName: String): Boolean {
        require(aPropName.isNotEmpty()) { "Attr_name_valid" }

        return asFlat().features.containsKey(aPropName) && asFlat().features[aPropName] is BmmProperty
    }

    /**
     * Determine the property type for [aPropName] in type corresponding to this class
     */
    fun effectivePropertyType(aPropName: String): String {
        require(hasFlatProperty(aPropName)) { "Property_valid" }

        return asFlat().features[aPropName]?.bmmType?.typeName ?: BmmDefinitions.UNKNOWN_TYPE_NAME
    }

    // ------------------------- Modification -------------------------

    /**
     * During the building phase, set the package of this class.
     */
    fun setPackage(aPackage: BmmPackage) {
        require (!isBuilt) {"class is already built"}

        bmmPackage = aPackage
    }

    /**
     * During the building phase, add an inheritance parent.
     */
    fun addInheritanceParent(anAncType: BmmModelType, aSourceLine: Int = 0) {
        require (!isBuilt) {"class is already built"}
        require(!inheritanceParents.containsValue(anAncType)) { "New_ancestor" }
        require(!anAncType.definingClass.hasAncestor(name)) {
            "No_cycles: adding inheritance from $name to ${anAncType.definingClass.name} will create a cycle"
        }

        inheritanceParents[anAncType.typeName] = anAncType
        inheritanceParentLines[anAncType.typeName] = aSourceLine
        anAncType.definingClass.addImmediateDescendant(this)

        check(inheritanceParents[anAncType.typeName] == anAncType) { "Ancestor_added" }
    }

    fun setIsOverride() {
        isOverride = true
    }

    /**
     * During the building phase, create an empty feature group with name 'groupName'.
     */
    fun addFeatureGroup(groupName: String) {
        require (!isBuilt) {"class is already built"}
        require(!hasFeatureGroup(groupName)) { "Feature_group_valid" }

        _featureGroups[groupName] = BmmFeatureGroup(groupName)
    }

    /**
     * During the building phase, remove feature group. Will remove all features within the group.
     */
    fun removeFeatureGroup(groupName: String) {
        require (!isBuilt) {"class is already built"}
        require(hasFeatureGroup(groupName)) { "Feature_group_valid" }

        _featureGroups.remove(groupName)
    }

    /**
     * During the building phase, add a feature to a feature group.
     */
    fun addFeature(groupName: String, feature: BmmFeature) {
        require (!isBuilt) {"class is already built"}
        require(hasFeatureGroup(groupName)) { "Feature_group_valid" }
        require(!hasFeature(feature.name)
                || featureGroupOf(feature(feature.name))!!.name == groupName)
        { "Feature_in_same_group: class $name: feature with name ${feature.name} already exists in group ${featureGroupOf(feature(feature.name))!!.name}" }

        featureGroup(groupName).add(feature)
        // the features a flat form inherits keep the scope of the class that defines them
        if (!isFlat)
            feature.scope = this
    }

    /**
     * Update a feature in its feature group with a new definition of the same name (during the
     * building phase, or of a class built: see [clearFeatureCaches]).
     */
    fun updateFeature(feature: BmmFeature) {
        require(hasFeature(feature.name)) { "Feature_valid" }

        featureGroupOf(feature(feature.name))!!.add(feature)
        clearFeatureCaches()
    }

    /**
     * Replace the feature [oldFeat] by [newFeature], in the same feature group (see
     * [clearFeatureCaches]).
     */
    fun replaceFeature(oldFeat: String, newFeature: BmmFeature) {
        require(hasFeature(oldFeat)) { "Old_feature_valid" }
        require(newFeature.name == oldFeat || !hasFeature(newFeature.name)) { "New_feature_valid" }

        val fg = featureGroupOf(feature(oldFeat))!!
        fg.remove(feature(oldFeat))
        fg.add(newFeature)
        if (!isFlat)
            newFeature.scope = this
        clearFeatureCaches()
    }

    /**
     * Rename the feature [oldFeat] of this class to [newFeat], keeping its place in its feature
     * group (the feature object is the same, renamed; the maps keyed by its name are rebuilt).
     * The class's own feature only: its redefinitions in descendants, or the feature it
     * redefines, are not renamed (see `BmmModel.renameFeature`). See [clearFeatureCaches].
     */
    fun renameFeature(oldFeat: String, newFeat: String) {
        require(hasFeature(oldFeat)) { "Old_feature_valid" }
        require(newFeat.isNotEmpty() && (newFeat == oldFeat || !hasFeature(newFeat))) { "New_feature_valid" }

        val feature = feature(oldFeat)
        featureGroupOf(feature)!!.rename(feature, newFeat)
        clearFeatureCaches()
    }

    /**
     * Remove a feature from its feature group [groupName] (see [clearFeatureCaches]).
     */
    fun removeFeature(groupName: String, feature: BmmFeature) {
        require(hasBmmFeature(feature)) { "Feature_valid" }
        require(featureGroupOf(feature)!!.name == groupName) { "Feature_group_valid" }

        featureGroup(groupName).remove(feature)
        clearFeatureCaches()
    }

    /**
     * Remove the feature [featureName] of this class (see [clearFeatureCaches]).
     */
    fun removeFeature(featureName: String) {
        require(hasFeature(featureName)) { "Feature_valid" }

        val feature = feature(featureName)
        removeFeature(featureGroupOf(feature)!!.name, feature)
    }

    /**
     * Clear the caches holding the features of this class after a change of them: its flat and
     * properties forms, and those of all its descendants, whose flat forms hold its features
     * (keyed by name).
     */
    fun clearFeatureCaches() {
        clearClassCaches()
        allDescendants.forEach { it -> it.clearClassCaches() }
    }

    /**
     * During the building phase, add an invariant.
     */
    fun addInvariant (inv: BmmTaggedExpression) {
        require (!isBuilt) {"class is already built"}
        _invariants.put(inv.name, inv)
    }

    // ------------------------- Factory -------------------------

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
        // clone feature groups, such that the feature list in each group is cloned as well.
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
     * Inheritance flattened form of class, with the features of `Any` if [includeAny]. Only the
     * form with them is cached.
     */
    open fun asFlat(includeAny: Boolean = true):BmmClass = when {
        !includeAny -> BmmClassFlattener(this).flatten(false)
        _flatCache != null -> _flatCache!!
        else -> BmmClassFlattener(this).flatten(true).also { it -> if (isBuilt) _flatCache = it }
    }

    /**
     * Properties-only projection of class.
     */
    open fun asProperties():BmmClass {
        var result: BmmClass
        if (_propertiesCache != null)
            result = _propertiesCache!!
        else
            result = BmmClassProjection(this).properties()

        if (isBuilt)
            _propertiesCache = result

        return result
    }

    /**
     * Inheritance-flattened, properties-only projection of class.
     */
    open fun asFlatProperties(): BmmClass {
        var result: BmmClass
        if (_flatPropertiesCache != null)
            result = _flatPropertiesCache!!
        else
            result = BmmClassProjection(asFlat()).properties()

        if (isBuilt)
            _flatPropertiesCache = result

        return result
    }

    // ------------------------- Implementation -------------------------

    internal fun addImmediateDescendant(aClass: BmmClass) {
        require (!isBuilt) {"class is already built"}
        if (!immediateDescendants.contains(aClass)) {
            immediateDescendants.add(aClass)
            _allDescendantsCache = null
        }
    }

    protected fun clearAllCaches() {
        clearInheritanceCaches()
        clearClassCaches()
    }

    protected fun clearInheritanceCaches() {
        _allAncestorTypesCache = null
        _ancestorsGraphCache = null
        _allDescendantsCache = null

        immediateDescendants.forEach { desc ->
            desc.clearInheritanceCaches()
        }
    }

    protected fun clearClassCaches() {
        _flatCache = null
        _propertiesCache = null
        _flatPropertiesCache = null
    }

    private var _allAncestorTypesCache: MutableSet<String>? = null
    private var _ancestorsGraphCache: BmmInheritanceGraph? = null
    private var _allDescendantsCache: MutableSet<BmmClass>? = null

    protected var _flatCache: BmmClass? = null
    protected var _propertiesCache: BmmClass? = null
    protected var _flatPropertiesCache: BmmClass? = null

    override fun toString(): String {
        return name
    }
}
