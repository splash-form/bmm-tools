package bmmModel.model

import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmClass
import java.io.File

/**
 * Abstraction of a package as a tree structure whose nodes can contain other packages and classes.
 */
class BmmPackage(name: String, documentation: String) : BmmModelElement(name, documentation), BmmPackageContainer {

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
     * Make from a path; will cause creation of a chain of child packages
     */
    constructor(aPath: String, aDoc: String, fromPath: Boolean) : this(
        if (fromPath) aPath.split(BmmDefinitions.PACKAGE_NAME_DELIMITER).first() else aPath,
        aDoc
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

    // ------------ Status Report ------------

    /**
     * True if this package has classes
     */
    val hasClasses: Boolean
        get() = classes.isNotEmpty()

    fun hasClass (aClassName: String): Boolean {
        return classes.any { it.name == aClassName }
    }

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
        require(!packages.containsValue(aPkg) && !packages.containsKey(aPkg.name)) { "Valid_package" }
        if (packages.containsValue(aPkg) || packages.containsKey(aPkg.name))
            println ("ERROR")
        packages[aPkg.name] = aPkg
        aPkg.parent = this
        check(packages[aPkg.name] === aPkg) { "Package_added" }
    }

    fun setParent(aParent: BmmPackage) {
        parent = aParent
    }

    fun packageDepth(): Int {
        var Result = 1
        var csr: BmmPackage = this
        while (csr.parent != null) {
            Result++
            csr = csr.parent!!
        }
        return Result
    }

    override fun toString(): String {
        val indent: String = "----".repeat(packageDepth())
        return "$indent $name"
    }

    // ------------ Factory ------------

    val packageFilePath: String
        get() = path.replace(BmmDefinitions.PACKAGE_NAME_DELIMITER, File.separatorChar)

    /**
     * Relative path to a package file, including an extension, which will add ".extension"
     * to the end. The file name will be <package_name>-package[-<variant>].extension, e.g.
     * quantity-package-uml.adoc.
     * Use empty string for no extension.
     */
    fun relFilePath(variant: String, extension: String): String {
        val extStr = if (extension.isEmpty()) "" else ".$extension"
        val variantStr = if (variant.isEmpty()) "" else "-$variant"

        return "$packageFilePath${File.separator}${name}-package$variantStr$extStr"
    }

}
