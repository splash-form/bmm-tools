package org.splashform.bmmBuilder

import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumeration
import org.splashform.bmmParser.generated.BmmlParser

/**
 * Holder for Antlr parser AST context for a BmmEnumeration; allows multi-pass building.
 */
data class BmmEnumAstContext(
    val bmmEnumeration: BmmEnumeration,
    val ctx: BmmlParser.BmmEnumDeclContext,
    val featureDoc: MutableMap<String, String> = mutableMapOf()
)