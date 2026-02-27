package org.splashform.bmmBuilder

import bmmModel.model.BmmModel
import org.splashform.bmmParser.generated.BmmlParser

class BmmModelBuilderController(bmmModel: BmmModel) {

    val bmmModel: BmmModel = bmmModel;

    fun modelId(): String = bmmModel.name

    var bmmModelBuildContext: BmmModelBuildContext = BmmModelBuildContext()

    fun bmmImports(): List<BmmlParser.BmmModuleImportIdContext> = bmmModelBuildContext.bmmImports.values.toList()

    /**
     * Phase-1 BmmModel builder
     */
    private val phase1Builder: BmmModelBuilderPhase1 = BmmModelBuilderPhase1(bmmModelBuildContext)

    fun doPhase1() {
        phase1Builder.process()
        bmmModel.classDefinitions.forEach { (clName, cl) -> cl.markIsBuilt() }
    }
}