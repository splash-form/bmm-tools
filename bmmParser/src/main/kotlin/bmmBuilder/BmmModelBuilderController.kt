package org.splashform.bmmBuilder

import bmmModel.model.BmmModel
import org.splashform.bmmParser.generated.BmmlParser

class BmmModelBuilderController(bmmModel: BmmModel) {

    val bmmModel: BmmModel = bmmModel;

    fun modelId(): String = bmmModel.name

    var bmmModelAstContext: BmmModelAstContext = BmmModelAstContext()

    fun bmmImports(): List<BmmlParser.BmmModuleImportIdContext> = bmmModelAstContext.bmmImports.values.toList()

    /**
     * Phase-1 BmmModel builder
     */
    val phase1builder: BmmModelBuilderPhase1 = BmmModelBuilderPhase1(bmmModelAstContext)
}