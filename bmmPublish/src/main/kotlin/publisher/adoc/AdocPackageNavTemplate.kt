package org.splashform.publisher.adoc

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import java.io.File

/**
 * A simple Asciidoc template for a navigation file.
 */
open class AdocPackageNavTemplate {

    /**
     * ----------------------- Specification level navigation ------------------------------
     */
    private val navSpecTemplate: String = """
include::ROOT:partial${'$'}includes.adoc[]

= {{specPackageName.sc}} Specification

:sectnums:

{{SPEC_PACKAGES}}

"""

    fun makeNavSpec (
        componentName: String,
        specPackageName: String,
        specPackages: String,
    ): String {
        return navSpecTemplate
            .replace("{{specPackageName.sc}}", specPackageName.replaceFirstChar { it.uppercase() })
            .replace("{{componentName}}", componentName)
            .replace("{{specPackageName}}", specPackageName)
            .replace("{{SPEC_PACKAGES}}", specPackages)
    }

    /**
     * Combine to make {{SPEC_PACKAGES}}
     */
    private val navPackageTemplate: String = """
== {{packageName.sc}} Package

=== Overview 

include::ROOT:example${'$'}bmm/{{componentName}}/{{specPackageName}}/{{packageName}}/{{packageBaseName}}-package-uml.adoc[]

=== Classes

{{CLASSES}}
"""

    fun makePackage(
        componentName: String,
        specPackageName: String,
        packageName: String,
        classes: String
    ): String {
        val effPackageName = packageName.ifEmpty { specPackageName }

        return navPackageTemplate
            .replace("{{packageName.sc}}", effPackageName.replaceFirstChar { it.uppercase() })
            .replace("{{componentName}}", componentName)
            .replace("{{specPackageName}}", if (!packageName.isEmpty()) specPackageName else "")
            .replace("{{packageName}}", effPackageName.replace(BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER, File.separatorChar))
            .replace("{{packageBaseName}}", effPackageName.substringAfterLast(BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER))
            .replace("{{CLASSES}}", classes)
    }

    /**
     * Class link; combine to make {{CLASSES}}
     */
    private val navPackageClassRefTemplate: String = "include::ROOT:example\$bmm/{{componentName}}/{{specPackageName}}/{{packageName}}/{{className}}-section.adoc[leveloffset=+1]"

    fun makeClassRef(
        componentName: String,
        specPackageName: String,
        packageName: String,
        className: String
    ): String {
        return navPackageClassRefTemplate
            .replace("{{componentName}}", componentName)
            .replace("{{specPackageName}}", specPackageName)
            .replace("{{packageName}}", packageName.replace(BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER, File.separatorChar))
            .replace("{{className}}", className)
    }

}