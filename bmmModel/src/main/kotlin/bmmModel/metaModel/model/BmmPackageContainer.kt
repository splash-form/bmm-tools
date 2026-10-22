package org.splashform.bmmModel.metaModel.model

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass

/**
 * Abstraction of a model component that contains packages and classes.
 */
interface BmmPackageContainer {


    // ------------ Access ------------

    /**
     * Child packages; keys all in upper case for guaranteed matching.
     */
    val packages: MutableMap<String, BmmPackage>

    /**
     * Package at the path [aPath].
     */
    fun packageAtPath(aPath: String): BmmPackage? {
        require(hasPackagePath(aPath)) { "has_package_path (a_path)" }
        val pkgNames = aPath.uppercase().split(BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER)
        var result: BmmPackage? = packages[pkgNames.first()]
        for (i in 1 until pkgNames.size) {
            if (result == null) break
            result = result.packages[pkgNames[i]]
        }
        return result
    }

    // ------------ Status Report ------------

    /**
     * True if there is a package at the path [aPath].
     */
    fun hasPackagePath(aPath: String): Boolean {
        val pkgNames = aPath.uppercase().split(BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER)
        var pkgCsr: BmmPackageContainer? = this
        var index = 0
        while (index < pkgNames.size && pkgCsr != null && pkgCsr.packages.containsKey(pkgNames[index])) {
            pkgCsr = pkgCsr.packages[pkgNames[index]]
            index++
        }
        return index == pkgNames.size
    }

    /**
     * Recursively execute [test] function, taking package as argument.
     * Returns true if any package satisfies the test.
     */
    fun thereExistsRecursivePackages(test: (BmmPackage) -> Boolean): Boolean {
        for (pkg in packages.values)
            if (test(pkg) || pkg.thereExistsRecursivePackages(test))
                return true

        return false
    }

    /**
     * True if the container recursively contains [aPkg].
     */
    fun recursiveHasPackage(aPkg: BmmPackage): Boolean {
        return thereExistsRecursivePackages { it === aPkg }
    }

    // ------------ Modification ------------

    /**
     * Add a child package.
     */
    fun addPackage(aPkg: BmmPackage) {
        require(!packages.containsValue(aPkg) && !packages.containsKey(aPkg.name.uppercase())) {
            "Valid_package: not packages.has_item (a_pkg) and not packages.has (a_pkg.name.as_upper)"
        }

        packages[aPkg.name.uppercase()] = aPkg

        check(packages[aPkg.name.uppercase()] === aPkg) { "Package_added" }
    }

    // ------------ Iteration ------------

    /**
     * Recursively execute [action] procedure, taking package as argument.
     */
    fun doRecursivePackages(action: (BmmPackage) -> Unit) {
        if (this is BmmPackage)
            action(this)

        packages.forEach { (_, pkg) ->
            pkg.doRecursivePackages(action)
        }
    }


    /**
     * Recursively execute [action] procedure, on every class in the container.
     */
    fun doAllClasses(action: (BmmClass) -> Unit) {
        if (this is BmmPackage)
            classes.forEach { action(it) }

        packages.forEach { (_, pkg) ->
            pkg.doAllClasses(action)
        }
    }
}
