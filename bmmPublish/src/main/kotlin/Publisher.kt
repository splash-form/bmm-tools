package org.splashform.app

import adoc.AdocTabbedClassTemplate
import adoc.BmmClassWriterAdoc
import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmClass
import bmmModel.model.BmmModelAccess
import bmmModel.util.BmmInheritanceGraph
import bmmModel.visitor.BmmClassIterator
import org.splashform.bmmBuilder.BmmBuilderManager
import org.splashform.utils.Logger
import plantuml.PlantumlClassTemplate
import plantuml.UmlDiagClassWriterPlantuml
import plantuml.UmlDiagPackageContext
import plantuml.UmlDiagTemplate
import java.io.File

class Publisher (absSrcDir:String, absTargDir: String, srcFileExt: String) {

    val absSrcDir: String = absSrcDir
    val absTargDir: String = absTargDir
    val srcFileExt: String = srcFileExt

    var bmmModelAccess = BmmModelAccess()

    fun readBmmLibrary() {
        val bmmBuilderManager = BmmBuilderManager()
        val rootDir = File(absSrcDir)

        if (bmmBuilderManager.scanner.validRepository(rootDir)) {

            // ----------- scan the class files in -------------
            bmmBuilderManager.scanner.scan(rootDir)

            // ----------- build the enums -------------
            bmmBuilderManager.bmmModelBuilders.forEach { (modelId, builder) ->
                Logger.trace { "============== Process Enums for $modelId ===============" }
                builder.phase1Builder.processBmmEnums()
            }

            // ----------- build the classes -------------
            bmmBuilderManager.bmmModelBuilders.forEach { (modelId, builder) ->
                Logger.trace { "============== Process Classes for $modelId ===============" }
                builder.phase1Builder.processBmmClasses()
            }
            Logger.trace { "============== Done ===============" }

            bmmModelAccess = bmmBuilderManager.bmmModelAccess
        } else
            throw IllegalArgumentException ("Invalid Bmm Library")
    }

    fun publishBmmModels() {
        // wipe out current contents of publishing area
        File(absTargDir).listFiles()?.forEach { child ->
            child.deleteRecursively()
        }

        // publish bmml native format
        // publishClasses(BmmClassWriterBmml(), absTargDir, BmmDefinitions.BMM3_MODEL_FILE_EXTENSION)

        // publish adoc format
        publishClasses(BmmClassWriterAdoc(), absTargDir, BmmDefinitions.ADOC_MODEL_FILE_EXTENSION)

        // publish adoc format diagrams
        publishDiagrams(UmlDiagClassWriterPlantuml(), absTargDir, BmmDefinitions.ADOC_MODEL_FILE_EXTENSION)
    }

    fun publishClasses(bmmVisitor: BmmClassWriter, absTargDir: String, fileExt: String) {
        bmmModelAccess.bmmModels.forEach { (name, model) ->
            Logger.trace {"============== Publishing BmmModel ${name} classes ==============="}
            model.classDefinitions.forEach { (name, cl) ->
                // Write source class (differential) to Class.adoc
                publishView(bmmVisitor, cl, "$absTargDir${File.separator}${cl.classRelFilePath(fileExt)}")

                // Write flat class to Class-flat.adoc
                publishView(bmmVisitor, cl.asFlat(), "$absTargDir${File.separator}${cl.classRelFilePathFlat(fileExt)}")

                // Write properties-only projection to Class-properties.adoc
                publishView(bmmVisitor, cl.asProperties(), "$absTargDir${File.separator}${cl.classRelFilePathCustom("properties",fileExt)}")

                // Write properties-only flat projection to Class-properties-flat.adoc
                publishView(bmmVisitor, cl.asFlatProperties(), "$absTargDir${File.separator}${cl.classRelFilePathCustom("properties-flat",fileExt)}")

                // ---- tabbed block containing both FIXME: Adoc specific for now ----
                val sectionClassTargFile = File ("$absTargDir${File.separator}${cl.classRelFilePathCustom("section", fileExt)}")
                sectionClassTargFile.parentFile.mkdirs()
                val tabTpl = AdocTabbedClassTemplate()
                sectionClassTargFile.writeText(tabTpl.makeClassSectionTabbed(cl.metaTypeName, name))
            }
        }
    }

    fun publishDiagrams (bmmVisitor: BmmClassWriter, absTargDir: String, fileExt: String) {
        bmmModelAccess.bmmModels.forEach { (name, model) ->
            Logger.trace { "============== Publishing BmmModel ${name} diagrams ===============" }
            model.doRecursivePackages { pkg ->
                if (pkg.classes.isNotEmpty()) {
                    // generate file path like .../quantity/quantity-uml.adoc
                    val filePath = "$absTargDir${File.separator}${pkg.relFilePath("uml",fileExt)}"
                    val pkgTargFile = File (filePath)
                    pkgTargFile.parentFile.mkdirs()

                    // process this package
                    UmlDiagPackageContext.reset()
                    val sb: StringBuilder = StringBuilder()
                    pkg.classes.forEach { cl ->
                        val classIt = BmmClassIterator(bmmVisitor)
                        classIt.iterate(cl)
                        sb.append(bmmVisitor.textDoc)
                    }

                    // process extra classes that are needed in this diagram, due to relations
                    UmlDiagPackageContext.extraClasses.forEach { cl ->
                        sb.append(PlantumlClassTemplate.makeEmptyClass(
                            cl.isAbstract,
                            cl.metaTypeName,
                            cl.name))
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
                        sb.append(PlantumlClassTemplate.makeEmptyClass(
                            cl.isAbstract,
                            cl.metaTypeName,
                            cl.name))
                    }
                    candInhLinks.forEach { (inhClass, inhTarget) ->
                        sb.append(PlantumlClassTemplate.makeClassInheritanceItem(inhTarget.name, inhClass.name))
                    }

                    Logger.trace { "============== Writing UML to ${filePath} ===============" }
                    pkgTargFile.writeText(
                        UmlDiagTemplate().makeClassDiag("${pkg.name} Package", sb.toString()))
                }
            }
        }
    }

    private fun publishView(bmmlVisitor: BmmClassWriter, cl: BmmClass, filePath: String) {
        // ---- source class (differential) ----
        val classIt = BmmClassIterator(bmmlVisitor)
        classIt.iterate(cl)

        val classTargFile = File (filePath)
        classTargFile.parentFile.mkdirs()
        classTargFile.writeText(bmmlVisitor.textDoc)
    }
}