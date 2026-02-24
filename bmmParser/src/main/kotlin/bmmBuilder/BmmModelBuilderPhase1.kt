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

    // take care of enums first
    fun processBmmEnums() {
        bmmModelBuildContext.bmmEnumAsts.values.forEach { ctx ->
            val visitor = BmmModuleBuilderVisitor(bmmModelBuildContext)
            visitor.visitBmmEnumDecl(ctx.ctx)
        }
    }

    fun processBmmClasses() {
        bmmModelBuildContext.bmmClassAsts.values.forEach { ctx ->
            val visitor = BmmModuleBuilderVisitor(bmmModelBuildContext)
            visitor.visitBmmClassDecl(ctx.ctx)
        }
    }

}