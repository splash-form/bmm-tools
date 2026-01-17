package org.splashform.app

import bmmModel.model.BmmModelAccess
import org.splashform.bmmBuilder.BmmBuilderManager
import java.io.File

class AdocProcessor (prefixDir: String, srcRelDir:String, srcFileExt: String, targRelDir: String) {

    val prefixDir: String = prefixDir
    val srcRelDir: String = srcRelDir
    val targRelDir: String = targRelDir
    val srcFileExt: String = srcFileExt

    var bmmModelAccess = BmmModelAccess()

    fun readBmmLibrary() {
        val bmmBuilderManager = BmmBuilderManager()
        val rootDir = File("$prefixDir/$srcRelDir")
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
                println("class path ${cl.packagePath} class name ${cl.name} ")

            }
        }
    }
}