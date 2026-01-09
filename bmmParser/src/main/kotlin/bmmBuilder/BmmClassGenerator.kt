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
class BmmClassGenerator (bmmModelAstContext: BmmModelAstContext): BmmlListener() {

    var bmmModelAstContext = bmmModelAstContext
    var classBaseName: String = ""

    override fun exitBmmModuleImportId(ctx: BmmlParser.BmmModuleImportIdContext) {
        bmmModelAstContext.addImport(ctx)
    }

    override fun exitBmmClassDecl (ctx: BmmlParser.BmmClassDeclContext) {
        classBaseName = ctx.classNameDecl().simpleTypeId().text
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
        classBaseName = ctx.classNameDecl().simpleTypeId().text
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

}