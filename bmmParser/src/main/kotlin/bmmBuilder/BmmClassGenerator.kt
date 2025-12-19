package org.splashform.bmmBuilder

import bmmModel.metaClass.BmmGenericClass
import bmmModel.metaClass.BmmSimpleClass
import bmmModel.type.BmmGenericType
import bmmModel.type.BmmModelType
import bmmModel.type.BmmSimpleType
import org.splashform.bmmParser.BmmlListener
import org.splashform.bmmParser.generated.BmmlParser

public class BmmClassGenerator: BmmlListener() {

    override fun enterBmmModuleDef(ctx: BmmlParser.BmmModuleDefContext) {}
    override fun exitBmmModuleDef(ctx: BmmlParser.BmmModuleDefContext) {}

    override fun enterBmmPropertyDecl(ctx: BmmlParser.BmmPropertyDeclContext) {
        val precedingComments = getCommentsBeforeNode(ctx)
        precedingComments?.forEach { token ->
            println("Doc comment for ${ctx.bmmVarId().text}: ${token.text}")
        }
    }

    override fun enterBmmFunctionDecl(ctx: BmmlParser.BmmFunctionDeclContext) {
        val precedingComments = getCommentsBeforeNode(ctx)
        precedingComments?.forEach { token ->
            println("Doc comment for ${ctx.bmmVarId().text}: ${token.text}")
        }
    }

    /**
     * The default implementation does nothing.
     */
    override fun exitContainerTypeSpecifier(ctx: BmmlParser.ContainerTypeSpecifierContext) {
        if (ctx.containerType().SYM_MULTIPLICITY_ARRAY() != null) {
            println("Array type: ${ctx.containerType().text}")
        } else if (ctx.containerType().SYM_MULTIPLICITY_LIST() != null) {
            println("List type: ${ctx.containerType().text}")
        } else
            println("Simple type: ${ctx.containerType().text}")

    }

    override fun enterGenericTypeId(ctx: BmmlParser.GenericTypeIdContext) {
        var bmmClass = BmmGenericClass(ctx.text, "pending", false)
        var bmmType = BmmGenericType(bmmClass)
        typeIdStack.addLast(bmmType)
    }

    override fun enterSimpleTypeId(ctx: BmmlParser.SimpleTypeIdContext) {
        var bmmClass = BmmSimpleClass(ctx.text, "pending", false)
        var bmmType = BmmSimpleType(bmmClass)

        // if there is a type on the stack, we are in a generic type
        val stackType = typeIdStack.lastOrNull()
        if (stackType is BmmGenericType)
            stackType.addGenericParameter(bmmType)
    }

    override fun exitTypeId(ctx: BmmlParser.TypeIdContext) {
        typeIdStack.removeLast()
    }

    private val typeIdStack = ArrayDeque<BmmModelType>()
}