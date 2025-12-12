package bmmModel.module

import bmmModel.metaClass.BmmClass
import java.io.Serializable


/**
 * Abstraction of a package as a tree structure whose nodes can contain other packages and classes.
 */
class BmmPackage(name: String) : BmmPackageContainer(name), Serializable {

    /**
     * Classes listed as being in this package.
     */
    private var classes: MutableMap<String, BmmClass> = LinkedHashMap()

    /**
     * Path to root package.
     */
    var path: String = ""

    /**
     * The parent package that contains this package or null if package it a top-level package.
     */
    var parent: BmmPackage? = null


    /**
     * returns classes listed as being in this package as a shallow clone.
     */
    fun getClasses(): MutableList<BmmClass> {
        return ArrayList(classes.values)
    }

    /**
     * Sets classes listed as being in this package.
     */
    fun setClasses(classes: MutableMap<String, BmmClass>) {
        this.classes = classes
    }

    /**
     * Adds class to package.
     */
    fun addClass(className: String, bmmClass: BmmClass) {
        this.classes.put(className, bmmClass)
    }

    /**
     * Adds class to package.
     *
     * @param bmmClass
     */
    fun addClass(bmmClass: BmmClass) {
        this.classes.put(bmmClass.name, bmmClass)
    }

    /**
     * Obtain the set of top-level classes in this package, either from this package itself or by recursing into the
     * structure until classes are obtained from child packages. Recurse into each child only far enough to find the
     * first level of classes.
     */
    val rootClasses: MutableList<BmmClass>
        get() {
            throw UnsupportedOperationException("Not yet implemented")
        }

    fun appendToPath(pathComponent: String) {
        if (this.path == null || this.path.isEmpty()) {
            this.path = pathComponent
        } else {
            this.path = this.path + PACKAGE_PATH_DELIMITER + pathComponent
        }
    }

    fun hasPackagePath(packagePathComponents: MutableList<String?>, currentIndex: Int, sizeRemaining: Int): Boolean {
        var matches = false
        if (sizeRemaining > 1) {
            if (packagePathComponents.get(currentIndex).equals(name, ignoreCase = true)) {
                for (bmmPackage in packages.values) {
                    matches = bmmPackage.hasPackagePath(packagePathComponents, currentIndex + 1, sizeRemaining - 1)
                    if (matches) {
                        break
                    }
                }
            }
        } else if (sizeRemaining == 1) {
            if (packagePathComponents.get(currentIndex).equals(name, ignoreCase = true)) {
                matches = true
            }
        } else {
            throw RuntimeException("Invalid size. Recursion exceeded bounds")
        }
        return matches
    }

    override fun toString(): String {
        return name!!
    }

    val fullPath: String
        get() {
            if (parent != null) {
                return parent.fullPath + "." + this.name
            }
            return this.name
        }
}
