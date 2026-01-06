package org.splashform.bmmBuilder

import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumeration
import bmmModel.metaClass.BmmEnumerationInteger
import bmmModel.metaClass.BmmEnumerationString
import bmmModel.metaClass.BmmGenericClass
import bmmModel.metaClass.BmmSimpleClass
import bmmModel.type.BmmGenericType
import bmmModel.type.BmmModelType
import bmmModel.type.BmmSimpleType
import org.splashform.bmmParser.BmmlListener
import org.splashform.bmmParser.generated.BmmlParser

/**
 * Create minimal BmmClass object, and save with associated Antlr parser AST context.
 */
public class BmmClassGenerator (bmmModelAstContext: BmmModelAstContext): BmmlListener() {

    var bmmModelAstContext = bmmModelAstContext
    var classBaseName: String = ""

    override fun enterBmmModuleDef(ctx: BmmlParser.BmmModuleDefContext) {}
    override fun exitBmmModuleDef(ctx: BmmlParser.BmmModuleDefContext) {}

    override fun exitBmmClassDecl (ctx: BmmlParser.BmmClassDeclContext) {
        classBaseName = ctx.classNameDecl().simpleTypeName().text
        val classDoc: String = getCommentsBeforeNode(ctx).toString()
        val classAbstract: Boolean = ctx.SYM_ABSTRACT() != null

        // initial create of the class
        val bmmClass =
            if (ctx.classNameDecl().SYM_GT() == null)
                BmmSimpleClass(classBaseName, classDoc, classAbstract)
            else
                BmmGenericClass(classBaseName, classDoc, classAbstract)

        bmmModelAstContext.bmmClassAsts[classBaseName] = BmmClassAstContext(bmmClass, ctx)
    }

    override fun exitBmmEnumDecl (ctx: BmmlParser.BmmEnumDeclContext) {
        classBaseName = ctx.classNameDecl().simpleTypeName().text
        val classDoc: String = getCommentsBeforeNode(ctx).toString()

        // initial create of the class
        // TODO: replace this hard-wired type check
        val bmmClass =
            if (ctx.bmmEnumBaseDecl().simpleTypeId().text.equals(
                    BmmEnumerationString.STRING_ENUM_TYPE_NAME, ignoreCase = true)
            )
                BmmEnumerationString(classBaseName, classDoc, false)
            else
                BmmEnumerationInteger(classBaseName, classDoc, false)

        bmmModelAstContext.bmmEnumAsts[classBaseName] = BmmEnumAstContext(bmmClass, ctx)
    }

//    override fun enterBmmPropertyDecl(ctx: BmmlParser.BmmPropertyDeclContext) {
//        val precedingComments = getCommentsBeforeNode(ctx)
//        precedingComments?.forEach { token ->
//            println("Doc comment for ${ctx.bmmVarId().text}: ${token.text}")
//        }
//    }
//
//    override fun enterBmmFunctionDecl(ctx: BmmlParser.BmmFunctionDeclContext) {
//        val precedingComments = getCommentsBeforeNode(ctx)
//        precedingComments?.forEach { token ->
//            println("Doc comment for ${ctx.bmmVarId().text}: ${token.text}")
//        }
//    }

    /**
     * The default implementation does nothing.
     */
//    override fun exitContainerTypeSpecifier(ctx: BmmlParser.ContainerTypeSpecifierContext) {
//        if (ctx.containerType().SYM_MULTIPLICITY_ARRAY() != null) {
//            println("Array type: ${ctx.containerType().text}")
//        } else if (ctx.containerType().SYM_MULTIPLICITY_LIST() != null) {
//            println("List type: ${ctx.containerType().text}")
//        } else
//            println("Simple type: ${ctx.containerType().text}")
//
//    }

//    override fun enterGenericTypeId(ctx: BmmlParser.GenericTypeIdContext) {
//        var bmmClass = BmmGenericClass(ctx.text, "pending", false)
//        var bmmType = BmmGenericType(bmmClass)
//        typeIdStack.addLast(bmmType)
//    }
//
//    override fun enterSimpleTypeId(ctx: BmmlParser.SimpleTypeIdContext) {
//        var bmmClass = BmmSimpleClass(ctx.text, "pending", false)
//        var bmmType = BmmSimpleType(bmmClass)
//
//        // if there is a type on the stack, we are in a generic type
//        val stackType = typeIdStack.lastOrNull()
//        if (stackType is BmmGenericType)
//            stackType.addGenericParameter(bmmType)
//    }
//
//    override fun exitTypeId(ctx: BmmlParser.TypeIdContext) {
//        typeIdStack.removeLast()
//    }
//
//    private val typeIdStack = ArrayDeque<BmmModelType>()
}