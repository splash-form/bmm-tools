package bmmModel.module

import java.io.Serializable
import java.util.*
import java.util.function.Consumer


/**
 * Abstraction of a BMM model component that contains packages and classes.
 */
abstract class BmmPackageContainer(name: String) : BmmModelElement(name), Serializable {

    /**
     * Child packages; keys all in upper case for guaranteed matching.
     */
    val packages: MutableMap<String, BmmPackage> = LinkedHashMap<String, BmmPackage>()

    /**
     * Adds a package to this BMM Package Container. Package must have a name.
     */
    fun addPackage(bmmPackage: BmmPackage) {
        packages.put(bmmPackage.name, bmmPackage)
    }

    /**
     * Returns package with name argument or null if no package matches the query.
     */
    fun getPackage(packageName: String): BmmPackage? {
        return packages[packageName]
    }

    /**
     * Package at the path `a_path'.
     */
    fun packageAtPath(packagePath: String): BmmPackage? {
        TODO("Not implemented yet")
    }

    /**
     * Recursively execute `action', which is a procedure taking a BMM_PACKAGE argument, on all members of packages.
     */
    fun doRecursivePackages(action: Consumer<BmmPackage?>) {
        packages.forEach { (packageName: String, bmmPackage: BmmPackage) ->
            action.accept(bmmPackage)
            bmmPackage.doRecursivePackages(action)
        }
    }

    /**
     * True if there is a package at the path `a_path'; paths are delimited with Package_name_delimiter.
     */
    fun hasPackagePath(packagePathString: String): Boolean {
        val components: Array<String?> =
            packagePathString.split(("\\" + PACKAGE_PATH_DELIMITER).toRegex()).dropLastWhile { it.isEmpty() }
                .toTypedArray()
        val packagePath: MutableList<String?> = ArrayList<String?>()
        packagePath.addAll(Arrays.asList<String?>(*components))
        var exists = false
        if (this is BmmPackage) {
            exists = this.hasPackagePath(packagePath, 0, packagePath.size)
        } else {
            for (bmmPackage in packages!!.values) {
                exists = bmmPackage.hasPackagePath(packagePath, 0, packagePath.size)
                if (exists) {
                    break
                }
            }
        }
        return exists
    }

    /**
     * Method looks for the first instance of a package of the same name
     * as the argument package in the container's package hierarchy.
     */
    fun hasPackageNameInHierarchy(testPackage: BmmPackage): Boolean {
        var found = false
        if (packages != null) {
            if (packages.containsKey(testPackage.name)) {
                found = true
            } else {
                for (bmmPackage in packages.values) {
                    found = bmmPackage.hasPackageNameInHierarchy(testPackage)
                    if (found) {
                        break
                    }
                }
            }
        }
        return found
    }

    companion object {
        const val PACKAGE_PATH_DELIMITER: String = "."
    }
}
