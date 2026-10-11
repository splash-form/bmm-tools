package bmmCompiler

import org.splashform.bmmCompiler.BmmModelBuilder
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmParser.BmmStatusReporter

class BmmModelRepositoryItem(builder: BmmModelBuilder) {
    val model: BmmModel
        get() = builder.bmmModel

    val modelId: String
        get() = model.name

    val builder: BmmModelBuilder = builder

    val errorReporter: BmmStatusReporter
        get() = builder.errorReporter
}

object BmmModelRepository {

    fun addModel(builder: BmmModelBuilder) {
        items[builder.modelId] = BmmModelRepositoryItem(builder)
    }

    fun hasModel(modelName: String): Boolean {
        return items.containsKey(modelName)
    }

    fun clear() {
        items.clear()
    }

    val items: MutableMap<String, BmmModelRepositoryItem> = mutableMapOf()
}