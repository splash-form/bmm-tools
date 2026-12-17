package org.splashform.publisher.plantuml

import org.splashform.bmmModel.metaModel.model.BmmPackage
import org.splashform.grammarUtils.Logger
import org.splashform.publisher.writer.AntoraDefinitions
import org.splashform.publisher.writer.BmmPublisherSettings
import java.io.File

/**
 * Writer of the UML diagram of a BMM package for an Antora site: its [PlantUmlPackageDiagram],
 * each class linked to its page, in an AsciiDoc `[plantuml]` block, rendered when the site is built.
 */
class UmlDiagPackageWriter {

    private val diagram: PlantUmlPackageDiagram =
        PlantUmlPackageDiagram { it -> AntoraDefinitions.htmlLinkForClass(it, BmmPublisherSettings.relDocRoot) }

    /** Write the diagram of [pkg] to `<package path>/<name>-package-uml.<fileExt>` under [absTargDir]. */
    fun publishPackageDiagram (pkg: BmmPackage, absTargDir: String, fileExt: String) {
        val filePath = "$absTargDir${File.separator}${pkg.relFilePath("uml",fileExt)}"
        val pkgTargFile = File (filePath)
        pkgTargFile.parentFile.mkdirs()

        Logger.trace { "============== Writing UML to $filePath ===============" }
        pkgTargFile.writeText(UmlDiagTemplate().makeClassDiag("${pkg.name} Package", diagram.text(pkg)))
    }
}
