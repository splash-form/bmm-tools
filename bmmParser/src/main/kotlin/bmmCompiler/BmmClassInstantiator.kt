package org.splashform.bmmCompiler

import org.splashform.bmmModel.metaModel.metaClass.BmmEnumerationInteger
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumerationString
import org.splashform.bmmModel.metaModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaModel.metaClass.BmmSimpleClass
import org.splashform.bmmModel.metaModel.metaClass.BmmSourceArtifact
import org.splashform.bmmParser.BmmlListener
import org.splashform.bmmParser.generated.BmmlParser
import org.splashform.grammarUtils.Logger
import java.io.File

/**
 * Create minimal BmmClass objects, and save with associated Antlr parser AST context for
 * next pass.
 */
class BmmClassInstantiator (bmmlFile: File, bmmModelBuildContext: BmmModelBuildContext): BmmlListener() {

    val bmmlFile = bmmlFile
    var bmmModelAstContext = bmmModelBuildContext
    var classBaseName: String = ""
    var artifactMetatype: String = "class"
    var bmmSourceDescriptor: BmmSourceArtifact = BmmSourceArtifact("dummy")

    var featureDoc: MutableMap<String, String> = mutableMapOf()

    override fun enterBmmModuleDef(ctx: BmmlParser.BmmModuleDefContext) {
        bmmSourceDescriptor = BmmSourceArtifact(bmmlFile.canonicalPath)
    }

    override fun exitBmmModuleImportId(ctx: BmmlParser.BmmModuleImportIdContext) {
        bmmModelAstContext.addImport(bmmlFile.canonicalPath, ctx)
        bmmSourceDescriptor.addImport(ctx.text)
    }

    override fun enterBmmClassDecl (ctx: BmmlParser.BmmClassDeclContext) {
        artifactMetatype = ctx.SYM_CLASS().text
        classBaseName = ctx.classNameDecl().simpleTypeName().text
        Logger.debug {"            CREATE class & antlr AST -> $classBaseName"}
    }

    override fun enterBmmEnumDecl (ctx: BmmlParser.BmmEnumDeclContext) {
        artifactMetatype = ctx.SYM_ENUMERATION().text
        classBaseName = ctx.classNameDecl().simpleTypeName().text
        Logger.debug {"            CREATE enumeration & antlr AST -> $classBaseName"}
    }

    override fun exitBmmClassDecl (ctx: BmmlParser.BmmClassDeclContext) {
        classBaseName = ctx.classNameDecl().simpleTypeName().text
        val classDoc: String = getCommentsBeforeNode(ctx)
        val classAbstract: Boolean = ctx.SYM_ABSTRACT() != null
        val classBuiltin: Boolean = ctx.SYM_BUILTIN() != null

        // initial create of the class

        val bmmClass =
            if (ctx.classNameDecl().classGenParmsDecl() == null)
                BmmSimpleClass(bmmSourceDescriptor, classBaseName, classDoc, classAbstract)
            else
                BmmGenericClass(bmmSourceDescriptor, classBaseName, classDoc, classAbstract)

        bmmClass.isBuiltin = classBuiltin

        bmmModelAstContext.bmmClassAsts[classBaseName] = BmmClassBuildContext(bmmClass, ctx, featureDoc)

        featureDoc = mutableMapOf()
    }

    override fun exitBmmEnumDecl (ctx: BmmlParser.BmmEnumDeclContext) {
        classBaseName = ctx.classNameDecl().simpleTypeName().text
        val classDoc: String = getCommentsBeforeNode(ctx)

        // initial create of the class
        // TODO: replace this hard-wired type check
        val bmmClass =
            if (ctx.bmmEnumBaseDecl().simpleTypeName().text.equals(
                    BmmEnumerationString.STRING_ENUM_TYPE_NAME, ignoreCase = true)
            )
                BmmEnumerationString(bmmSourceDescriptor, classBaseName, classDoc)
            else
                BmmEnumerationInteger(bmmSourceDescriptor, classBaseName, classDoc)

        bmmModelAstContext.bmmEnumAsts[classBaseName] = BmmEnumerationBuildContext(bmmClass, ctx, featureDoc)
        featureDoc = mutableMapOf()
    }

    // ------------------- get enum value comment blocks -------------------

    override fun exitBmmEnumStringValueDecl(ctx: BmmlParser.BmmEnumStringValueDeclContext) {
        featureDoc[ctx.bmmVarId().text] = getCommentsBeforeNode(ctx).toString()
    }

    override fun exitBmmEnumIntegerValueDecl(ctx: BmmlParser.BmmEnumIntegerValueDeclContext) {
        featureDoc[ctx.bmmVarId().text] = getCommentsBeforeNode(ctx).toString()
    }

    // ------------------- get feature comment blocks -------------------

    override fun exitBmmConstantDecl(ctx: BmmlParser.BmmConstantDeclContext) {
        featureDoc[ctx.bmmStaticId().text] = getCommentsBeforeNode(ctx).toString()
    }
    override fun exitBmmSingletonDecl(ctx: BmmlParser.BmmSingletonDeclContext) {
        featureDoc[ctx.bmmStaticId ().text] = getCommentsBeforeNode(ctx).toString()
    }
    override fun exitBmmPropertyDecl(ctx: BmmlParser.BmmPropertyDeclContext) {
        featureDoc[ctx.bmmFeatureName().text] = getCommentsBeforeNode(ctx).toString()
    }

    override fun exitBmmAbstractProperty(ctx: BmmlParser.BmmAbstractPropertyContext) {
        featureDoc[ctx.bmmFeatureName().text] = getCommentsBeforeNode(ctx).toString()
    }

    override fun exitBmmRoutineDecl(ctx: BmmlParser.BmmRoutineDeclContext) {
        if (ctx.bmmFunctionDecl() != null)
            featureDoc[ctx.bmmFunctionDecl()!!.bmmFeatureName()!!.text] = getCommentsBeforeNode(ctx).toString()
        else
            featureDoc[ctx.bmmProcedureDecl()!!.bmmFeatureName().text] = getCommentsBeforeNode(ctx).toString()
    }
}