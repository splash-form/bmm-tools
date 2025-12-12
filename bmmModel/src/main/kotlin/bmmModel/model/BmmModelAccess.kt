package bmmModel.model

/**
 * Access to service interface to object model.
 *
 * Placeholder class - the full implementation depends on file system and schema parsing
 * infrastructure that is outside the scope of the core BMM library.
 *
 * Converted from Eiffel BMM_MODEL_ACCESS class.
 */
class BmmModelAccess {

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
        bmmModels[model.modelId.uppercase()] = model
    }
}
