package org.splashform.bmmCompiler

import org.antlr.v4.kotlinruntime.ParserRuleContext
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmTaggedExpression
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import java.util.IdentityHashMap

/**
 * Holder for Antlr parser AST context for a BmmClass (its declaration [ctx]: of a class, or of an
 * enumeration, see [BmmEnumerationBuildContext.classBuildCtx]); allows multi-pass building. Pass 1
 * ([BmmClassBuilderVisitor]) records in [features] and [assertions] the objects it creates for the
 * nodes of the parse tree that have expressions (constants, routines; invariants, pre- and
 * post-conditions), whose expressions pass 2 ([BmmExpressionBuilderVisitor]) builds.
 */
data class BmmClassBuildContext(
    val bmmClass: BmmClass,
    val ctx: ParserRuleContext,
    val featureDoc: MutableMap<String, String> = mutableMapOf(),
    val features: MutableMap<ParserRuleContext, BmmFeature> = IdentityHashMap(),
    val assertions: MutableMap<ParserRuleContext, BmmTaggedExpression> = IdentityHashMap()
)
