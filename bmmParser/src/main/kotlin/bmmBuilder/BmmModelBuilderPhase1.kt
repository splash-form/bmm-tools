package org.splashform.bmmBuilder

import bmmBuilder.BmmModuleBuilderVisitor
import bmmModel.definitions.BmmBuiltins
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmGenericClass
import bmmModel.metaClass.BmmSimpleClass
import bmmModel.type.BmmContainerType
import bmmModel.type.BmmGenericType
import bmmModel.type.BmmIndexedContainerType
import bmmModel.type.BmmParameterType
import bmmModel.type.BmmSimpleType
import bmmModel.type.BmmType
import bmmModel.type.BmmUnitaryType

import org.splashform.bmmParser.generated.BmmlParser
import org.splashform.util.BmmBuilderException

class BmmModelBuilderPhase1(bmmModelBuildContext: BmmModelBuildContext) {

    val bmmModelBuildContext: BmmModelBuildContext = bmmModelBuildContext

    internal fun process () {
        // build all the class definitions
        bmmModelBuildContext.bmmEnumAsts.values.forEach { ctx ->
            val visitor = BmmModuleBuilderVisitor(bmmModelBuildContext)
            visitor.visitBmmEnumDecl(ctx.ctx)
        }

        bmmModelBuildContext.bmmClassAsts.values.forEach { ctx ->
            val visitor = BmmModuleBuilderVisitor(bmmModelBuildContext)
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

        // mark classes as built; they will start caching computed values

    }

}