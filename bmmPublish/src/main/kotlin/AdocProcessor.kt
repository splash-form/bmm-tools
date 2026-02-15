package org.splashform.app

import bmmModel.definitions.BmmDefinitions
import bmmModel.model.BmmModelAccess
import bmmModel.visitor.BmmClassIterator
import org.splashform.bmmBuilder.BmmBuilderManager
import org.splashform.utils.Logger
import java.io.File

class AdocProcessor (absSrcDir:String, absTargDir: String, srcFileExt: String) {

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
        bmmModelAccess.bmmModels.forEach { name, model ->
            Logger.trace {"============== Publishing BmmModel ${name} ==============="}
            model.classDefinitions.forEach { (name, cl) ->
                val classTargFilePathRoot = "$absTargDir${File.separator}${cl.classRelFilePath}"

                // iterate with visitor

                // source class (differential)
                var bmmlVisitor = BmmClassWriterBmml( AsciidocFormatter())
                var classIt = BmmClassIterator(bmmlVisitor)
                classIt.iterate(cl)

                val classTargFile = File (classTargFilePathRoot)
                classTargFile.parentFile.mkdirs()
                classTargFile.writeText(bmmlVisitor.textDoc)

                // flat class
                bmmlVisitor = BmmClassWriterBmml( AsciidocFormatter())
                classIt = BmmClassIterator(bmmlVisitor)
                classIt.iterate(cl.toFlat())

                val flatClassTargFilePath = classTargFilePathRoot.replace(".${BmmDefinitions.BMM3_MODEL_FILE_EXTENSION}",
                    "-flat.${BmmDefinitions.BMM3_MODEL_FILE_EXTENSION}")
                val flatClassTargFile = File (flatClassTargFilePath)
                flatClassTargFile.parentFile.mkdirs()
                flatClassTargFile.writeText(bmmlVisitor.textDoc)
            }
        }
    }
}