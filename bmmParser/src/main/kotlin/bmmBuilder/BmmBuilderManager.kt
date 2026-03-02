package org.splashform.bmmBuilder

import bmmModel.model.BmmModel
import bmmModel.model.BmmModelAccess
import bmmModel.model.BmmPackage
import org.splashform.utils.Logger
import splash.SplashDefinitions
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
    private val bmmModelBuilders: MutableMap<String, BmmModelInstantiator> = mutableMapOf()

    /**
     * Create a BmmModelBuilderController object.
     */
    fun createBmmModelBuilder (publisherDir: File, modelId: String) {
        // create a new BmmModel object
        Logger.trace {"============== MODEL ${modelId}=============="}

        val bmmModel = BmmModel(modelId, "${publisherDir.name}-$modelId model")
        bmmModelAccess.addModel(bmmModel)

        // create a BmmModelBuilderController for this model
        val builder = BmmModelInstantiator(bmmModel)
        addModelBuilder(builder)

        // add the root package of the model: 'domain'
        val topPkg = BmmPackage(SplashDefinitions.DOMAIN_COMPONENT_NAME, "${SplashDefinitions.DOMAIN_COMPONENT_NAME} package")
        bmmModel.addPackage(topPkg)

        // process the top package of the model (i.e. has same name as model)
        builder.processBmmFile(topPkg,File("$publisherDir/$modelId"))
    }

    fun addModelBuilder(modelBuilder: BmmModelInstantiator) {
        bmmModelBuilders[modelBuilder.modelId()] = modelBuilder
    }

    fun mergeModels (rootDir: File) {
        // now we process the import statements to include lower level classes from 'foundation' and 'representation'
        bmmModelBuilders.forEach { (modelId, builder) ->
            builder.mergeModels(rootDir, modelId)
        }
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