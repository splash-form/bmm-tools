package org.splashform.bmmBuilder

class BmmModelBuilderController(modelId: String) {

    val modelId: String = modelId

    var bmmModelAstContext: BmmModelAstContext = BmmModelAstContext()

    /**
     * Phase-1 BmmModel builder
     */
    private val phase1builder: BmmModelBuilderPhase1 = BmmModelBuilderPhase1(bmmModelAstContext)
}