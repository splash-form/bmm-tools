package bmmModel.model

import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmClass

/**
 * Abstraction of a package as a tree structure whose nodes can contain other packages and classes.
 *
 * Converted from Eiffel BMM_PACKAGE class.
 */
class BmmPackage : BmmModelElement, BmmPackageContainer {

    /**
     * Reverse reference to parent model
     */
    var bmmModel: BmmModel? = null

    /**
     * Child packages
     */
    override val packages: MutableMap<String, BmmPackage> = mutableMapOf()

    /**
     * Classes in this package
     */
    val classes: MutableSet<BmmClass> = mutableSetOf()

    /**
     * Parent package
     */
    var parent: BmmPackage? = null
        private set

    // ------------ Initialisation ------------

    /**
     * Make from a simple name
     */
    constructor(aName: String, aDoc: String? = null) : super(aName, aDoc ?: "")

    /**
     * Make from a path; will cause creation of a chain of child packages
     */
    constructor(aPath: String, aDoc: String?, fromPath: Boolean) : super(
        if (fromPath) aPath.split(BmmDefinitions.PACKAGE_NAME_DELIMITER).first() else aPath,
        aDoc ?: ""
    ) {
        if (fromPath) {
            val pkgNames = aPath.split(BmmDefinitions.PACKAGE_NAME_DELIMITER)
            if (pkgNames.size > 1) {
                val childPath = pkgNames.drop(1).joinToString(BmmDefinitions.PACKAGE_NAME_DELIMITER.toString())
                addPackage(BmmPackage(childPath, aDoc, fromPath = true))
            }
        }
    }

    // ------------ Access ------------

    /**
     * Full path of this package from root
     */
    val path: String
        get() {
            val parts = mutableListOf<String>()
            var current: BmmPackage? = this
            while (current != null) {
                parts.add(0, current.name)
                current = current.parent
            }
            return parts.joinToString(BmmDefinitions.PACKAGE_NAME_DELIMITER.toString())
        }

    /**
     * Fully qualified package name prepended with schema name
     */
    val globallyQualifiedPath: String
        get() = bmmModel?.let { "${it.modelId}${BmmDefinitions.SCHEMA_NAME_DELIMITER}$path" } ?: ""

    // ------------ Status Report ------------

    /**
     * True if this package has classes
     */
    val hasClasses: Boolean
        get() = classes.isNotEmpty()

    // ------------ Modification ------------

    /**
     * Add a class to this package
     */
    fun addClass(aClass: BmmClass) {
        require(!classes.contains(aClass)) { "New_class" }
        classes.add(aClass)
        aClass.setPackage(this)
        check(classes.contains(aClass)) { "Class_added" }
        check(aClass.bmmPackage == this) { "Parent_set" }
    }

    /**
     * Add a child package (overrides BmmPackageContainer default)
     */
    override fun addPackage(aPkg: BmmPackage) {
        require(!packages.containsValue(aPkg) && !packages.containsKey(aPkg.name.uppercase())) {
            "Valid_package"
        }
        packages[aPkg.name.uppercase()] = aPkg
        aPkg.parent = this
        check(packages[aPkg.name.uppercase()] === aPkg) { "Package_added" }
    }

    fun setParent(aParent: BmmPackage) {
        parent = aParent
    }

    fun setBmmSchema(aBmmSchema: BmmModel) {
        bmmModel = aBmmSchema
    }

    companion object {
        /**
         * Make from a path string
         */
        fun makeFromPath(aPath: String, aDoc: String? = null): BmmPackage {
            return BmmPackage(aPath, aDoc, fromPath = true)
        }
    }
}
