package org.splashform.publisher.plantuml

/**
 * A simple PlantUML template for the package structure below a package.
 */
object PlantumlPackagesTemplate {

    /**
     * ----------------------- Package -----------------------
     */
    private val packageTpl: String = """
package {{packagePath}} {
}
"""

    fun makePackage(
        packagePath: String
        ): String {
        return packageTpl
            .replace("{{packagePath}}", packagePath)
    }

}