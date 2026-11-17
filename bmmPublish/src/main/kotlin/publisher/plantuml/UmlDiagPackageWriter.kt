package org.splashform.publisher.plantuml

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.model.BmmPackage
import org.splashform.bmmModel.util.BmmInheritanceGraph
import org.splashform.bmmModel.visitor.BmmClassIterator
import org.splashform.grammarUtils.Logger
import org.splashform.publisher.writer.BmmClassWriter
import org.splashform.publisher.writer.AntoraDefinitions
import org.splashform.publisher.writer.BmmPublisherSettings
import java.io.File
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.forEach

/**
 * Write a BMM package out as a UML diagram.
 */
class UmlDiagPackageWriter {

    // we separate the main diagram SB from the inheritance SB, because
    // the inheritance content goes first, to try and improve the PlantUML output.
    private val classesSb: StringBuilder = StringBuilder()
    private val inheritanceSb: StringBuilder = StringBuilder()

    fun publishPackageDiagram (pkg: BmmPackage, bmmVisitor: BmmClassWriter, absTargDir: String, fileExt: String) {
        // generate file path like .../quantity/quantity-uml.adoc
        val filePath = "$absTargDir${File.separator}${pkg.relFilePath("uml",fileExt)}"
        val pkgTargFile = File (filePath)
        pkgTargFile.parentFile.mkdirs()

        UmlDiagPackageContext.reset()
        classesSb.clear()
        inheritanceSb.clear()

        // generate the class diagrams for this package
        buildClassDiagram (pkg, bmmVisitor)

        // generate package diagrams for next level down of packages
        // We do this using the leaf package paths, because PlantUML is smart
        // enough to create the recursive parent package structure.
        pkg.leafPackages().forEach { (pkgPath, pkg) ->
            classesSb.append(PlantumlPackagesTemplate.makePackage(pkgPath))
        }

        Logger.trace { "============== Writing UML to ${filePath} ===============" }
        pkgTargFile.writeText(
            UmlDiagTemplate().makeClassDiag("${pkg.name} Package", "${inheritanceSb}${classesSb}"))
    }

    /**
     * Build the class part of the diagram for this package.
     */
    private fun buildClassDiagram (pkg: BmmPackage, bmmVisitor: BmmClassWriter) {
        pkg.classes.forEach { cl ->
            val classIt = BmmClassIterator(bmmVisitor)
            classIt.iterate(cl)
            classesSb.append(bmmVisitor.textDoc)
        }

        // process extra classes that are needed in this diagram, due to relations
        UmlDiagPackageContext.extraClasses.forEach { cl ->
            classesSb.append(PlantumlClassTemplate.makeEmptyClass(
                cl.packagePath,
                cl.isAbstract,
                cl.metaTypeName,
                cl.type.typeSignature,
                AntoraDefinitions.htmlLinkForClass(cl, BmmPublisherSettings.relDocRoot)))
        }

        // add missing inheritance paths between these extra classes
        val ancGraphs: MutableMap<String, BmmInheritanceGraph> = mutableMapOf()
        UmlDiagPackageContext.extraClasses.forEach { cl ->
            Logger.debug { "Build inheritance graph for  ${cl.name} class" }
            ancGraphs[cl.name] = cl.ancestorsGraph()
        }
        val candInhLinks: MutableSet<Pair<BmmClass, BmmClass>> = mutableSetOf()
        val candInhClassess: MutableSet<BmmClass> = mutableSetOf()
        UmlDiagPackageContext.extraClasses.forEach { cl ->
            Logger.debug { "  Do inheritance check for  ${cl.name} in ancestors of ..." }
            ancGraphs.forEach { (ancName, ancGraph) ->
                // if the ancestor list contains cl, build some inheritance graph
                // from class ancName to class cl
                Logger.debug { "    class ${ancName} " }

                if (ancName != cl.name && ancGraph.hasVertex(cl)) {
                    val inhPath: List<BmmClass> = ancGraph.pathBetween(ancGraph.rootClass, cl)
                    Logger.debug { "      inheritance chain ${inhPath.joinToString(separator = " -> ") { it.name}} " }

                    inhPath.forEachIndexed { idx, inhClass ->
                        // hop through the list generating pairs of inheritance links
                        if (idx < inhPath.lastIndex) {
                            candInhLinks.add(Pair(inhClass, inhPath[idx + 1]))
                            Logger.debug { "        add inh link ${inhClass.name} -> ${inhPath[idx + 1].name} " }

                            // add classes except for the first, and last, which is already excluded by
                            // the previous if statement.
                            if (idx > 0) {
                                candInhClassess.add(inhClass)
                                Logger.debug { "        add inh class ${inhClass.name} " }
                            }

                        }
                    }
                }
            }
        }

        // now process the new relations and classes
        candInhClassess.forEach { cl ->
            inheritanceSb.append(PlantumlClassTemplate.makeEmptyClass(
                cl.packagePath,
                cl.isAbstract,
                cl.metaTypeName,
                cl.type.typeSignature,
                AntoraDefinitions.htmlLinkForClass(cl, BmmPublisherSettings.relDocRoot))
            )
        }
        candInhLinks.forEach { (inhClass, inhTarget) ->
            inheritanceSb.append(PlantumlClassTemplate.makeClassInheritanceItem(inhTarget.name, inhClass.name))
        }
    }

}