package org.splashform.bmmCompiler

import org.splashform.bmmModel.metaModel.metaClass.BmmEnumeration
import org.splashform.bmmParser.generated.BmmlParser

/**
 * Holder for Antlr parser AST context for a BmmEnumeration; allows multi-pass building. The docs
 * of its values and of its other features are in [featureDoc].
 */
data class BmmEnumerationBuildContext(
    val bmmEnumeration: BmmEnumeration,
    val ctx: BmmlParser.BmmEnumDeclContext,
    val featureDoc: MutableMap<String, String> = mutableMapOf()
) {
    /**
     * The context of the enumeration as a class, for its features other than its values (the
     * feature groups after its values), built as those of a class.
     */
    val classBuildCtx: BmmClassBuildContext = BmmClassBuildContext(bmmEnumeration, ctx, featureDoc)
}