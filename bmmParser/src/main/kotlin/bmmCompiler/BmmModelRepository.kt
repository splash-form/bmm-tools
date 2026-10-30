package bmmCompiler

import org.splashform.bmmCompiler.BmmModelBuilder
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.modelAccess.BmmModelAccess.bmmModels
import org.splashform.grammarUtils.logger.CompileStatusReporter

class BmmModelRepositoryItem(builder: BmmModelBuilder) {
    val model: BmmModel
        get() = builder.bmmModel

    val modelId: String
        get() = model.name

    val builder: BmmModelBuilder = builder

    val errorReporter: CompileStatusReporter
        get() = builder.errorReporter
}

object BmmModelRepository {

    fun addModel(builder: BmmModelBuilder) {
        items[builder.modelId] = BmmModelRepositoryItem(builder)
    }

    fun hasModel(modelName: String): Boolean {
        return items.containsKey(modelName)
    }

    /**
     * Get a BMM model by key.
     */
    fun bmmModel(aModelKey: String): BmmModel? {
        return bmmModels[aModelKey.uppercase()]
    }

    /**
     * Discard all previously accumulated models.
     */
    fun clear() {
        items.clear()
    }

    /**
     * All validated models, keyed by model_id.
     */
    val items: MutableMap<String, BmmModelRepositoryItem> = mutableMapOf()
}