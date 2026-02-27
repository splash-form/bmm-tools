package org.splashform.bmmBuilder

import bmmModel.definitions.BmmDefinitions
import bmmModel.model.BmmModel
import bmmModel.model.BmmModelAccess
import bmmModel.model.BmmPackage
import org.antlr.v4.kotlinruntime.CharStreams
import org.splashform.bmmBuilder.BmmScanner.Companion.DOMAIN_COMPONENT_NAME
import org.splashform.bmmBuilder.BmmScanner.Companion.modelComponents
import org.splashform.bmmParser.BmmlReader
import org.splashform.util.BmmBuilderException
import org.splashform.utils.Logger
import java.io.File

/**
 * Top-level BmmModel builder manager. Will find and build all models requested from
 * a specified part of the file system.
 */
class BmmBuilderManager {

    /**
     * BmmModels table
     */
    val bmmModelAccess = BmmModelAccess()

    /**
     * BmmModel builders table
     */
    private val bmmModelBuilders: MutableMap<String, BmmModelBuilderController> = mutableMapOf()

    /**
     * Create a BmmModel builder object.
     */
    fun createBmmModelBuilder (publisherDir: File, modelId: String) {
        // create a new BmmModel object
        Logger.trace {"============== MODEL ${modelId}=============="}

        val bmmModel = BmmModel(modelId, "${publisherDir.name}-$modelId model")
        bmmModelAccess.addModel(bmmModel)

        // create a BmmModelBuilderController for this model
        val builder = BmmModelBuilderController(bmmModel)
        addModelBuilder(builder)

        // add the root package of the model: 'domain'
        val topPkg = BmmPackage(DOMAIN_COMPONENT_NAME, "$DOMAIN_COMPONENT_NAME package")
        bmmModel.addPackage(topPkg)

        // add the root package of the model, which will be something like 'care_record'
//        val rootPackage = BmmPackage(modelId, "$modelId package")
//        topPkg.addPackage(rootPackage)

        // process the top package of the model (i.e. has same name as model)
        processBmmFile(builder,topPkg,File("$publisherDir/$modelId"))
    }

    fun mergeModels (rootDir: File) {
        // now we process the import statements to include lower level classes from 'foundation' and 'representation'
        bmmModelBuilders.forEach { modelId, builder ->
            Logger.trace {"============== Process Imports for $modelId ==============="}
            builder.bmmImports().forEach { it ->
                Logger.trace {"    Importing ${it.text} --------------"}
                val modelComponent = it.bmmModelComponent().text
                if (!modelComponents.contains(modelComponent))
                    throw BmmBuilderException("ERROR: Imported component $modelComponent is not a valid model level")
                else {
                    val importPath = "$rootDir/$modelComponent/${it.namespaceId().text}"
                    val importDir = File (importPath)
                    if(!importDir.exists())
                        throw BmmBuilderException("ERROR: Imported component $importPath does not exist")
                    else {
                        // add the root package of the component: 'foundation', etc
                        val topPkg = BmmPackage(modelComponent, "$modelComponent package")
                        if (builder.bmmModel.hasPackagePath(topPkg.name))
                            throw BmmBuilderException("ERROR: component-level package ${topPkg.name} already in model ${modelId}")

                        builder.bmmModel.addPackage(topPkg)

                        // iterate on the contents of a path like 'foundation/org.splashform'
                        File(importPath).listFiles()!!
                            .filter { it.isFile && it.extension == BmmDefinitions.BMM3_MODEL_FILE_EXTENSION || it.isDirectory }
                            .forEach { file -> processBmmFile(builder,topPkg,file) }
                    }
                }
            }
        }
    }

    private var debugDepth: Int = 0

    private fun processBmmFile (builder: BmmModelBuilderController, parentPkg: BmmPackage, childFile: File) {
        debugDepth++
        val indent = " ".repeat(debugDepth * 4)

        if (childFile.isDirectory) {
            Logger.trace{"    ${indent}package ${childFile.name} --------------"}

            val newChildPackage = BmmPackage(childFile.name, childFile.name)
            parentPkg.addPackage(newChildPackage)
            childFile.listFiles()
                ?.filter { it.isFile && it.extension == BmmDefinitions.BMM3_MODEL_FILE_EXTENSION || it.isDirectory }
                ?.forEach { file ->
                    processBmmFile(builder,newChildPackage,file)
                }
        }
        else {
            Logger.debug{"        ${indent}class ${childFile.name} --------------"}

            val reader = BmmlReader(true, true)
            val listener = BmmClassGenerator(builder.bmmModelBuildContext)
            reader.read(CharStreams.fromFileName(childFile.path, Charsets.UTF_8),
                "bmml", 0, listener)

            // report results
            if (reader.errors.hasErrors()) {
                Logger.error{"ERRORS: ----------------- $childFile ----------------"}
                throw BmmBuilderException(childFile.path + ": " + reader.errors.errors()[0].qualifiedMessage()) // first error only
            } else {
                if (reader.errors.hasWarnings()) {
                    Logger.warn{"WARNINGS:  ----------------- $childFile ----------------"}
                    Logger.warn{childFile.path + ": " + reader.errors.warnings()[0].qualifiedMessage()} // first error only
                }
                val bmmClass = builder.bmmModelBuildContext.bmmClass(listener.classBaseName)
                builder.bmmModel.addClassDefinition(bmmClass!!, parentPkg)
            }
        }
        debugDepth--
    }

    fun addModelBuilder(modelBuilder: BmmModelBuilderController) {
        bmmModelBuilders[modelBuilder.modelId()] = modelBuilder
    }

    fun buildModels() {
        bmmModelBuilders.forEach { modelId, builder ->
            Logger.trace {"============== Process classes for ${modelId} ==============="}
            builder.doPhase1()
        }
        Logger.trace { "============== Done ===============" }
    }

    /**
     * Phase-0 file system scanner
     */
    val scanner: BmmScanner = BmmScanner(this)

}