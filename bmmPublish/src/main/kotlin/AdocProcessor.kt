package org.splashform.app

import bmmModel.definitions.BmmDefinitions
import bmmModel.model.BmmModelAccess
import org.splashform.bmmBuilder.BmmBuilderManager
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
                println("============== Process Enums for ${modelId} ===============")
                builder.phase1builder.processBmmEnums()
            }

            // ----------- build the classes -------------
            bmmBuilderManager.bmmModelBuilders.forEach { modelId, builder ->
                println("============== Process Classes for ${modelId} ===============")
                builder.phase1builder.processBmmClasses()
            }

            println("============== Done ===============")
            bmmModelAccess = bmmBuilderManager.bmmModelAccess
        }
    }

    fun publishBmmModels() {
        bmmModelAccess.bmmModels.forEach { name, model ->
            println("============== Publishing BmmModel ${name} ===============")
            model.classDefinitions.forEach { (name, cl) ->
                var classTargFilePathRoot = "$absTargDir${File.separator}${cl.classRelFilePath}"

                // class
                val classConv = BmmClassConverter(cl, AsciidocFormatter(), false)
                classConv.process()
                val classTargFilePath = classTargFilePathRoot.replace(".${BmmDefinitions.BMM3_MODEL_FILE_EXTENSION}", ".adoc")
                val classTargFile = File (classTargFilePath)
                classTargFile.parentFile.mkdirs()
                classTargFile.writeText(classConv.textDoc)

                // flat class
                val flatClassConv = BmmClassConverter(cl, AsciidocFormatter(), true)
                flatClassConv.process()
                val flatClassTargFilePath = classTargFilePathRoot.replace(".${BmmDefinitions.BMM3_MODEL_FILE_EXTENSION}", "-flat.adoc")
                val flatClassTargFile = File (flatClassTargFilePath)
                flatClassTargFile.parentFile.mkdirs()
                flatClassTargFile.writeText(flatClassConv.textDoc)
            }
        }
    }
}