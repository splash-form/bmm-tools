package org.splashform.bmmBuilder

import bmmBuilder.BmmClassBuilderVisitor
import bmmModel.metaClass.BmmGenericClass

import org.splashform.util.BmmBuilderException
import org.splashform.utils.Logger

class BmmModelBuilderPhase1(bmmModelBuildContext: BmmModelBuildContext) {

    val bmmModelBuildContext: BmmModelBuildContext = bmmModelBuildContext

    internal fun process () {
        // build all the class definitions
        bmmModelBuildContext.bmmEnumAsts.values.forEach { ctx ->
            val visitor = BmmClassBuilderVisitor(bmmModelBuildContext)
            Logger.debug {"     Phase 1: BUILD enumeration for ${ctx.bmmEnumeration.name}"}

            visitor.visitBmmEnumDecl(ctx.ctx)
        }

        bmmModelBuildContext.bmmClassAsts.values.forEach { ctx ->
            val visitor = BmmClassBuilderVisitor(bmmModelBuildContext)
            Logger.debug {"     Phase 1: BUILD class for ${ctx.bmmClass.name}"}

            visitor.visitBmmClassDecl(ctx.ctx)
        }

        // perform some validation
        bmmModelBuildContext.bmmClassAsts.values.forEach { ctx ->
            val bmmClass = ctx.bmmClass
            if (bmmClass is BmmGenericClass && bmmClass.genericParameters.isEmpty())
                throw BmmBuilderException(
                    "Class ${bmmClass.name} is generic but has no generic parameters"
                )
        }
    }

}