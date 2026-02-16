package org.splashform.app

import AdocTabbedModuleTemplate
import bmmModel.definitions.BmmDefinitions
import bmmModel.model.BmmModelAccess
import bmmModel.visitor.BmmClassIterator
import bmmModel.visitor.BmmClassVisitor
import org.splashform.bmmBuilder.BmmBuilderManager
import org.splashform.utils.Logger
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
            bmmBuilderManager.bmmModelBuilders.forEach { modelId, builder ->
                Logger.trace { "============== Process Enums for $modelId ===============" }
                builder.phase1Builder.processBmmEnums()
            }

            // ----------- build the classes -------------
            bmmBuilderManager.bmmModelBuilders.forEach { modelId, builder ->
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
//        doPublish(BmmClassWriterBmml(),
//            "$absTargDir",
//            BmmDefinitions.BMM3_MODEL_FILE_EXTENSION)

        // publish adoc table format
        doPublish(BmmClassWriterAdoc(),
            "$absTargDir",
            BmmDefinitions.ADOC_MODEL_FILE_EXTENSION)
    }

    fun doPublish(bmmlVisitor: BmmClassWriter, targFilePathRoot: String, fileExt: String) {
        bmmModelAccess.bmmModels.forEach { name, model ->
            Logger.trace {"============== Publishing BmmModel ${name} ==============="}
            model.classDefinitions.forEach { (name, cl) ->
                // ---- source class (differential) ----
                var classIt = BmmClassIterator(bmmlVisitor)
                classIt.iterate(cl)

                val classTargFile = File ("$targFilePathRoot${File.separator}${cl.classRelFilePath(fileExt)}")
                classTargFile.parentFile.mkdirs()
                classTargFile.writeText(bmmlVisitor.textDoc)

                // ---- flat class ----
                classIt = BmmClassIterator(bmmlVisitor)
                classIt.iterate(cl.toFlat())

                val flatClassTargFile = File ("$targFilePathRoot${File.separator}${cl.classRelFilePathFlat(fileExt)}")
                flatClassTargFile.parentFile.mkdirs()
                flatClassTargFile.writeText(bmmlVisitor.textDoc)

                // ---- tabbed block containing both FIXME: Adoc specific for now ----
                val sectionClassTargFile = File ("$targFilePathRoot${File.separator}${cl.classRelFilePathCustom("section", fileExt)}")
                sectionClassTargFile.parentFile.mkdirs()
                val tabTpl = AdocTabbedModuleTemplate()
                sectionClassTargFile.writeText(tabTpl.makeClassSectionTabbed(cl.metaTypeName, name))
            }
        }
    }
}