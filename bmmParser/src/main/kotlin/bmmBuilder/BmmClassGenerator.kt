package org.splashform.bmmBuilder

import bmmModel.metaClass.BmmEnumerationInteger
import bmmModel.metaClass.BmmEnumerationString
import bmmModel.metaClass.BmmGenericClass
import bmmModel.metaClass.BmmSimpleClass
import org.splashform.bmmParser.BmmlListener
import org.splashform.bmmParser.generated.BmmlParser

/**
 * Create minimal BmmClass object, and save with associated Antlr parser AST context.
 */
class BmmClassGenerator (bmmModelAstContext: BmmModelAstContext): BmmlListener() {

    var bmmModelAstContext = bmmModelAstContext
    var classBaseName: String = ""
    var featureDoc: MutableMap<String, String> = mutableMapOf()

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

        bmmModelAstContext.bmmClassAsts[classBaseName] = BmmClassAstContext(bmmClass, ctx, featureDoc)

        featureDoc = mutableMapOf()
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

        bmmModelAstContext.bmmEnumAsts[classBaseName] = BmmEnumAstContext(bmmClass, ctx, featureDoc)
        featureDoc = mutableMapOf()
    }

    // ------------------- get feature comment blocks -------------------
    override fun exitConstantDecl(ctx: BmmlParser.ConstantDeclContext) {
        featureDoc[ctx.UC_ID().text] = getCommentsBeforeNode(ctx).toString()
    }
    override fun exitBmmSingletonDecl(ctx: BmmlParser.BmmSingletonDeclContext) {
        featureDoc[ctx.bmmStaticId ().text] = getCommentsBeforeNode(ctx).toString()
    }
    override fun exitBmmPropertyDecl(ctx: BmmlParser.BmmPropertyDeclContext) {
        featureDoc[ctx.bmmVarId().text] = getCommentsBeforeNode(ctx).toString()
    }
    override fun exitBmmFunctionDecl(ctx: BmmlParser.BmmFunctionDeclContext) {
        featureDoc[ctx.bmmFeatureName().text] = getCommentsBeforeNode(ctx).toString()
    }
    override fun exitBmmProcedureDecl(ctx: BmmlParser.BmmProcedureDeclContext) {
        featureDoc[ctx.bmmFeatureName().text] = getCommentsBeforeNode(ctx).toString()
    }
}