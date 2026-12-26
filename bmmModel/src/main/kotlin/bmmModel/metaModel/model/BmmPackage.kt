package org.splashform.bmmModel.metaModel.model

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmSourceArtifact
import java.io.File

/**
 * Abstraction of a package as a tree structure whose nodes can contain other packages and classes.
 */
class BmmPackage(fileSystemPath: String, name: String, documentation: String) : BmmModelElement(name, documentation), BmmPackageContainer {

    /**
     * Source artifact descriptor.
     */
    val sourceDescriptor = BmmSourceArtifact(fileSystemPath)

    // ------------ Initialisation ------------

    /**
     * Make from a path; will cause creation of a chain of child packages
     */
    constructor(fileSystemPath: String, aName: String, aDoc: String, nameIsPath: Boolean) : this(
        fileSystemPath,
        if (nameIsPath) aName.split(BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER).first() else aName,
        aDoc
    ) {
        if (nameIsPath) {
            val pkgNames = aName.split(BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER)
            if (pkgNames.size > 1) {
                val childPath = pkgNames.drop(1).joinToString(BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER.toString())
                val fsPath = File(fileSystemPath, pkgNames[1]).path

                addPackage(BmmPackage(fsPath, childPath, aDoc, nameIsPath = true))
            }
        }
    }


    // ------------ Meta-data ---------

    var metadata = BmmPackageMetadata()

    // ------------ Access ------------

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

    /**
     * Full path of this package from root
     */
    val path: String
        get() {
            val parts = mutableListOf<String>()
            var csr: BmmPackage? = this
            while (csr != null) {
                parts.add(0, csr.name)
                csr = csr.parent
            }
            return parts.joinToString(BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER.toString())
        }


    /**
     * Generate the path of this package relative to aPkg, which must be a parent.
     * Returns an empty string if this is the same package as parentPkg.
     */
    fun relativePath(parentPkg: BmmPackage): String {
        val parts = mutableListOf<String>()
        var csr: BmmPackage? = this
        while (csr != parentPkg && csr != null) {
            parts.add(0, csr.name)
            csr = csr.parent
        }
        return parts.joinToString(BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER.toString())
    }

    /**
     * Return a map of leaf packages, keyed by their paths relative to this package.
     */
    fun leafPackages(): Map<String, BmmPackage> {
        val result = mutableMapOf<String, BmmPackage>()
        doRecursivePackages { it ->
            if (it != this && it.packages.isEmpty())
                result[it.relativePath(this)] = it
        }
        return result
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

    val isEmpty: Boolean
        get() = packages.isEmpty() && classes.isEmpty()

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
        get() = path.replace(BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER, File.separatorChar)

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

    /**
     * Order the sub-packages as the [metadata] lists them (names matched ignoring case): those
     * listed first, in its order, then the others, as they were; the names it lists that are not
     * sub-packages are ignored.
     */
    fun finalise() {
        if (metadata.packages.isNotEmpty()) {
            val listed = metadata.packages.mapNotNull { name -> packages.keys.firstOrNull { it -> it.equals(name, ignoreCase = true) } }.distinct()
            val ordered = (listed + packages.keys.filter { it -> it !in listed }).associateWith { it -> packages.getValue(it) }
            packages.clear()
            packages.putAll(ordered)
        }
    }
}
