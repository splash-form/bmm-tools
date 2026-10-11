package org.splashform.bmmCompiler

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmParser.generated.BmmlParser

/**
 * Holder for Antlr parser AST context for a BmmClass; allows multi-pass building.
 */
data class BmmClassBuildContext(
    val bmmClass: BmmClass,
    val ctx: BmmlParser.BmmClassDeclContext,
    val featureDoc: MutableMap<String, String> = mutableMapOf()
)