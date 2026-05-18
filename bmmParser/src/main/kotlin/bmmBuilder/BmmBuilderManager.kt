package org.splashform.bmmBuilder

import bmmModel.model.BmmModel
import bmmModel.model.BmmModelAccess
import bmmModel.model.BmmPackage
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
    private val bmmModelBuilders: MutableMap<String, BmmModelInstantiator> = mutableMapOf()

    /**
     * Create a BmmModel for the models found under publisherDir and perform
     * pass 0 - parsing classes.
     */
    fun createModel (publisherDir: File, domainId: String) {
        // create a new BmmModel object
        Logger.trace {"============== MODEL ${domainId}=============="}

        val modelId = "${publisherDir.name}:$domainId"
        val bmmModel = BmmModel(modelId, "$modelId model")
        bmmModelAccess.addModel(bmmModel)

        // create a BmmModelBuilderController for this model
        val builder = BmmModelInstantiator(bmmModel)
        bmmModelBuilders[builder.modelId()] = builder

        // add the root package of the model: 'domain-xxxx'
        val topPkg = BmmPackage(domainId, "$domainId package")
        bmmModel.addPackage(topPkg)

        // bypass the publisher directory (since we included it in the model name), and add
        // all packages found beneath the publisher directory.
        publisherDir.listFiles()
            ?.forEach {pkg ->
                builder.parseBmmFile(domainId, topPkg,pkg)
            }
    }

    /**
     * Now we process the import statements to include lower level classes from other locations
     * e.g. 'representation'
     */
    fun mergeImports (rootDir: File) {
        bmmModelBuilders.forEach { (modelId, builder) ->
            builder.mergeImports(rootDir)
        }
    }

    fun buildModels() {
        bmmModelBuilders.forEach { modelId, builder ->
            Logger.trace {"============== Phase 1 - build classes for ${modelId} ==============="}
            builder.doPhase1()
            builder.finalise()
        }
    }

    /**
     * Phase-0 file system scanner
     */
    val scanner: BmmScanner = BmmScanner(this)

}