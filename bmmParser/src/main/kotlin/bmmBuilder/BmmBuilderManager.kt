package org.splashform.bmmBuilder

import bmmModel.model.BmmModelAccess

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
    val bmmModelBuilders: MutableMap<String, BmmModelBuilderController> = mutableMapOf()

    fun addModelBuilder(modelBuilder: BmmModelBuilderController) {
        bmmModelBuilders[modelBuilder.modelId()] = modelBuilder
    }

    /**
     * Phase-0 file system scanner
     */
    public val scanner: BmmScanner = BmmScanner(this)

}