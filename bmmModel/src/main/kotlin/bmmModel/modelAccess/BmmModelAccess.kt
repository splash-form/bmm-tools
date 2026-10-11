package org.splashform.bmmModel.modelAccess

import org.splashform.bmmModel.metaModel.model.BmmModel

/**
 * Access to service interface to object model.
 *
 * Placeholder class - the full implementation depends on file system and schema parsing
 * infrastructure that is outside the scope of the core BMM library.
 */
object BmmModelAccess {

    // ------------ Access ------------

    /**
     * All validated models, generated from fully merged source schemas.
     * Table is keyed by model_id.
     */
    val bmmModels: MutableMap<String, BmmModel> = mutableMapOf()

    /**
     * Get a BMM model by key.
     */
    fun bmmModel(aModelKey: String): BmmModel? {
        return bmmModels[aModelKey.uppercase()]
    }

    /**
     * Check if a model exists.
     */
    fun hasBmmModel(aModelKey: String): Boolean {
        return bmmModels.containsKey(aModelKey.uppercase())
    }

    /**
     * True if any Reference Model schemas were found.
     */
    val foundValidModels: Boolean
        get() = bmmModels.isNotEmpty()

    // ------------ Modification ------------

    /**
     * Add a model to the access layer.
     */
    fun addModel(model: BmmModel) {
        bmmModels[model.name.uppercase()] = model
    }

    /**
     * Discard all previously accumulated models.
     *
     * BmmModelAccess is a process-wide singleton, not per-invocation state: a host that
     * calls [BmmCompiler.readBmmRepository][org.splashform.bmmCompiler.BmmCompiler.readBmmRepository]
     * more than once in the same process (e.g. an IDE plugin, once per open project) must
     * reset it first, or models from a previous scan leak into the next one's results.
     * [BmmCompiler.readBmmRepository][org.splashform.bmmCompiler.BmmCompiler.readBmmRepository]
     * calls this itself at the start of every scan.
     */
    fun reset() {
        bmmModels.clear()
    }
}