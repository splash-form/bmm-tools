package org.splashform.bmmCompiler

import org.splashform.bmmModel.metaModel.metaClass.BmmEnumeration
import org.splashform.bmmParser.generated.BmmlParser

/**
 * Holder for Antlr parser AST context for a BmmEnumeration; allows multi-pass building.
 */
data class BmmEnumerationBuildContext(
    val bmmEnumeration: BmmEnumeration,
    val ctx: BmmlParser.BmmEnumDeclContext,
    val featureDoc: MutableMap<String, String> = mutableMapOf()
)