package org.splashform.bmmBuilder

import bmmModel.model.BmmModel

class BmmModelBuilderController(bmmModel: BmmModel) {


    val bmmModel: BmmModel = bmmModel;

    fun modelId(): String = bmmModel.name

    var bmmModelAstContext: BmmModelAstContext = BmmModelAstContext()

    /**
     * Phase-1 BmmModel builder
     */
    val phase1builder: BmmModelBuilderPhase1 = BmmModelBuilderPhase1(bmmModelAstContext)
}