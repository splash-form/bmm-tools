package org.splashform.adoc

import org.splashform.adoc.AdocPackageNavTemplate
import org.splashform.bmmModel.metaClass.BmmClass
import org.splashform.bmmModel.model.BmmPackage
import org.splashform.bmmUtils.Logger

class AdocPackageNavWriter {

    /**
     * The output
     */
    var specDoc: String = ""
    var pkgSectionsSb: StringBuilder = StringBuilder()
    var classLinksSb: StringBuilder = StringBuilder()

    private val navPackageTemplate: AdocPackageNavTemplate = AdocPackageNavTemplate()

    fun buildSpecification(component: String, specPkg: BmmPackage) {
        pkgSectionsSb.clear()

        // Generate the package sections recursively. Each BmmPackage has a BmmPackageMetadata
        // object, that may contain  list of subpackages; if it does, this gives the order.
        //
        Logger.trace { "   -- Generating spec ${specPkg} --" }
        specPkg.doRecursivePackages { pkg ->
            buildNavPackage(component, specPkg.name, pkg.relativePath(specPkg), pkg.classes)
        }
        specDoc = navPackageTemplate.makeNavSpec(component,specPkg.name, pkgSectionsSb.toString())
    }

    private fun buildNavPackage(component: String, specPkg: String, pkgName: String, classes: MutableSet<BmmClass>) {
        classLinksSb.clear()
        classLinksSb.append("\n")

        Logger.trace { "     -- Generating Nav entries for pkg ${pkgName} --" }

        // do the class links first
        classes.forEach { cl ->
            classLinksSb.append(navPackageTemplate.makeClassRef(component, specPkg, pkgName, cl.name))
            classLinksSb.append("\n")
        }

        // now create the doc sections for the package
        pkgSectionsSb.append(
            navPackageTemplate.makePackage(
                component,
                specPkg,
                pkgName,
                classLinksSb.toString()
            )
        )
        pkgSectionsSb.append("\n\n")
    }
}