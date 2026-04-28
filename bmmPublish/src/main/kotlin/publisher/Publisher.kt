package publisher

import adoc.AdocPackageNavWriter
import adoc.AdocTabbedClassTemplate
import adoc.BmmClassWriterAdoc
import definitions.BmmDefinitions
import bmmModel.metaClass.BmmClass
import bmmModel.model.BmmModelAccess
import bmmModel.visitor.BmmClassIterator
import org.splashform.bmmBuilder.BmmBuilderManager
import org.splashform.utils.Logger
import plantuml.UmlDiagClassWriterPlantuml
import plantuml.UmlDiagPackageWriter
import java.io.File

class Publisher (absSrcDir:String, absTargGenDir: String, absTargSiteDir: String, srcFileExt: String) {

    val absSrcDir: String = absSrcDir
    val absTargGenDir: String = absTargGenDir
    val absTargSiteDir: String = absTargSiteDir

    val srcFileExt: String = srcFileExt

    val umlPackageWriter: UmlDiagPackageWriter = UmlDiagPackageWriter()

    val navPackageWriter: AdocPackageNavWriter = AdocPackageNavWriter()

    var bmmModelAccess = BmmModelAccess()

    fun readBmmLibrary() {
        val bmmBuilderManager = BmmBuilderManager()
        val rootDir = File(absSrcDir)

        if (bmmBuilderManager.scanner.validRepository(rootDir)) {

            // ----------- scan the class files in -------------
            bmmBuilderManager.scanner.scanAndMerge(rootDir)

            // ----------- build the classes -------------
            bmmBuilderManager.buildModels()
            bmmModelAccess = bmmBuilderManager.bmmModelAccess
        } else
            throw IllegalArgumentException ("Invalid Bmm Library")
    }

    fun publishBmmModels() {
        // wipe out current contents of publishing area
        File(absTargGenDir).listFiles()?.forEach { child ->
            child.deleteRecursively()
        }

        // publish bmml native format
        // publishClasses(BmmClassWriterBmml(), absTargDir, BmmDefinitions.BMM3_MODEL_FILE_EXTENSION)

        // publish adoc format
        publishClasses(BmmClassWriterAdoc(), absTargGenDir, BmmDefinitions.ADOC_MODEL_FILE_EXTENSION)

        // publish adoc format diagrams
        publishDiagrams(UmlDiagClassWriterPlantuml(), absTargGenDir, BmmDefinitions.ADOC_MODEL_FILE_EXTENSION)

        // publish navigation files
        publishNavigation(absTargSiteDir, BmmDefinitions.ADOC_MODEL_FILE_EXTENSION)
    }

    fun publishClasses(bmmVisitor: BmmClassWriter, absTargDir: String, fileExt: String) {
        bmmModelAccess.bmmModels.forEach { (name, model) ->
            Logger.trace {"============== Generating BmmModel ${name} classes ==============="}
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
            Logger.trace { "============== Generating BmmModel ${name} diagrams ===============" }
            model.doRecursivePackages { pkg ->
                if (!pkg.classes.isEmpty())
                    umlPackageWriter.publishPackageDiagram(pkg, bmmVisitor, absTargDir, fileExt)
            }
        }
    }

    private fun publishView(bmmlVisitor: BmmClassWriter, cl: BmmClass, filePath: String) {
        val classIt = BmmClassIterator(bmmlVisitor)
        classIt.iterate(cl)

        val classTargFile = File (filePath)
        classTargFile.parentFile.mkdirs()
        classTargFile.writeText(bmmlVisitor.textDoc)
    }

    private fun publishNavigation(absTargDir: String, fileExt: String){
        bmmModelAccess.bmmModels.forEach { (name, model) ->
            Logger.trace { "============== Generating BmmModel ${name} navigation files ===============" }
            model.packages.forEach { (pkgName, pkg) ->
                if (!pkg.classes.isEmpty())
                    navPackageWriter.publishPackage(pkg, absTargDir, fileExt)
            }
        }
    }
}