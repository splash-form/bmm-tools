// Generated from /home/thomas/Splash/splashform/bmm-tools/bmmParser/src/main/antlr/BmmlParser.g4 by ANTLR 4.13.1
package bmmBuilder

import bmmModel.definitions.BmmBuiltins
import bmmModel.feature.BmmConstant
import bmmModel.feature.BmmContainerProperty
import bmmModel.feature.BmmFunction
import bmmModel.feature.BmmIndexedContainerProperty
import bmmModel.feature.BmmOperator
import bmmModel.feature.BmmParameter
import bmmModel.feature.BmmProcedure
import bmmModel.feature.BmmRoutine
import bmmModel.feature.BmmSingleton
import bmmModel.feature.BmmUnitaryProperty
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumerationInteger
import bmmModel.metaClass.BmmEnumerationString
import bmmModel.metaClass.BmmFeatureGroup
import bmmModel.metaClass.BmmSimpleClass
import bmmModel.type.BmmContainerType
import bmmModel.type.BmmIndexedContainerType
import bmmModel.type.BmmModelType
import bmmModel.type.BmmParameterType
import bmmModel.type.BmmSimpleType
import bmmModel.type.BmmType
import bmmModel.type.BmmUnitaryType
import bmmModel.value.BmmIntegerValue
import bmmModel.value.BmmStringValue
import org.antlr.v4.kotlinruntime.tree.AbstractParseTreeVisitor
import org.splashform.bmmBuilder.BmmClassAstContext
import org.splashform.bmmBuilder.BmmEnumAstContext
import org.splashform.bmmBuilder.BmmModelAstContext
import org.splashform.bmmParser.generated.BmmlParser
import org.splashform.bmmParser.generated.BmmlParserBaseVisitor
import org.splashform.bmmParser.generated.BmmlParserVisitor
import org.splashform.util.BmmBuilderException
import java.util.Stack
import kotlin.collections.contains

/**
 * This class provides an empty implementation of [BmmlParserVisitor],
 * which can be extended to create a visitor which only needs to handle a subset
 * of the available methods.
 *
 * @param T The return type of the visit operation.
 *   Use [Unit] for operations with no return type
 */
public class BmmBuilderVisitor(bmmModelAstContext: BmmModelAstContext) : BmmlParserBaseVisitor<Unit>() {

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmModuleDef(ctx: BmmlParser.BmmModuleDefContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitNoticeBlock(ctx: BmmlParser.NoticeBlockContext) {
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmModuleImport(ctx: BmmlParser.BmmModuleImportContext) {
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmModuleDecl(ctx: BmmlParser.BmmModuleDeclContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmClassDecl(ctx: BmmlParser.BmmClassDeclContext) {
        bmmClassCtx  = bmmModelAstContext.bmmClassAstContext(ctx.classNameDecl().simpleTypeId().text)!!
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmClassInheritDecl(ctx: BmmlParser.BmmClassInheritDeclContext) {
        ctx.typeId().forEach { inhTypeIdCtx ->
            // Create type in bmmType
            visitTypeId(inhTypeIdCtx)
            if (bmmType is BmmModelType) {
                if (!(bmmType as BmmModelType).definingClass.hasAncestor(bmmClassCtx.bmmClass.name))
                    bmmClassCtx.bmmClass.addAncestor(bmmType as BmmModelType)
                else
                    throw BmmBuilderException(
                        "Error: adding type ${(bmmType as BmmModelType).definingClass.name} as ancestor of ${bmmClassCtx.bmmClass.name} will create a cycle"
                    )
            } else
                throw BmmBuilderException("Error: could not create type for inherited type ${inhTypeIdCtx.text}")
        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmEnumDecl(ctx: BmmlParser.BmmEnumDeclContext) {
        bmmEnumCtx  = bmmModelAstContext.bmmEnumAstContext(ctx.classNameDecl().simpleTypeId().text)!!
        this.visitChildren(ctx)

        // add the type to the type table
        bmmModelAstContext.addType(bmmEnumCtx.bmmEnumeration.type)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmEnumBaseDecl(ctx: BmmlParser.BmmEnumBaseDeclContext) {
        if (ctx.simpleTypeId().text.equals(
                BmmEnumerationString.STRING_ENUM_TYPE_NAME, ignoreCase = true)
        )
            bmmEnumCtx.bmmEnumeration.addAncestor(bmmModelAstContext.bmmClassAsts[BmmEnumerationString.STRING_ENUM_TYPE_NAME]!!.bmmClass.type)
        else
            bmmEnumCtx.bmmEnumeration.addAncestor(bmmModelAstContext.bmmClassAsts[BmmEnumerationInteger.INTEGER_ENUM_TYPE_NAME]!!.bmmClass.type)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmEnumFeatureGroup(ctx: BmmlParser.BmmEnumFeatureGroupContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmEnumFeatureDecl(ctx: BmmlParser.BmmEnumFeatureDeclContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmIntegerEnumDecl(ctx: BmmlParser.BmmIntegerEnumDeclContext) {
        bmmEnumCtx.bmmEnumeration.setItem( ctx.bmmVarId().text,
            BmmIntegerValue(ctx.INTEGER().text))
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmStringEnumDecl(ctx: BmmlParser.BmmStringEnumDeclContext) {
        bmmEnumCtx.bmmEnumeration.setItem( ctx.bmmVarId().text,
            BmmStringValue(ctx.STRING().text))    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmFeatureGroup(ctx: BmmlParser.BmmFeatureGroupContext) {
        featGroupName = ctx.bmmFeatureGroupDecl().STRING().text
        bmmFeatureGroup = BmmFeatureGroup(featGroupName)
        bmmClassCtx.bmmClass.addFeatureGroup(bmmFeatureGroup)
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmFeatureGroupDecl(ctx: BmmlParser.BmmFeatureGroupDeclContext) {
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmFeatureDecl(ctx: BmmlParser.BmmFeatureDeclContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmConstantDecl(ctx: BmmlParser.BmmConstantDeclContext) {
        val featureName = ctx.bmmStaticId().text

        bmmClassCtx.bmmClass.addConstant(featGroupName, BmmConstant(
            featureName,
            bmmClassCtx.featureDoc[featureName]!!,
            createBmmType(ctx.typeId()))
        )
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmSingletonDecl(ctx: BmmlParser.BmmSingletonDeclContext) {
        val featureName = ctx.bmmStaticId().text

        // Create type in bmmType
        visitTypeId(ctx.typeId())
        bmmClassCtx.bmmClass.addSingleton(featGroupName, BmmSingleton(
            featureName,
            bmmClassCtx.featureDoc[featureName]!!,
            bmmType)
        )
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmPropertyDecl(ctx: BmmlParser.BmmPropertyDeclContext) {
        val featureName = ctx.bmmVarId().text
        // Create type in bmmType
        visitTypeId(ctx.typeId())
        when {
            // ------ BmmIndexedContainerType ------
            (isIndexedContainerType (ctx.typeId())) -> {
                bmmClassCtx.bmmClass.addProperty(featGroupName, BmmIndexedContainerProperty(
                    featureName, bmmClassCtx.featureDoc[featureName]!!,
                    bmmType as BmmIndexedContainerType,
                    ctx.SYM_NULLABLE_TYPE_DECL() != null)
                )
            }
            // ------ BmmContainerType ------
            (isContainerType (ctx.typeId())) -> {
                bmmClassCtx.bmmClass.addProperty(featGroupName, BmmContainerProperty(
                    featureName, bmmClassCtx.featureDoc[featureName]!!,
                    bmmType as BmmContainerType,
                    ctx.SYM_NULLABLE_TYPE_DECL() != null)
                )
            }
            // ------ BmmUnitaryType ------
            else -> {
                bmmClassCtx.bmmClass.addProperty(featGroupName, BmmUnitaryProperty(
                    featureName, bmmClassCtx.featureDoc[featureName]!!,
                    bmmType as BmmUnitaryType,
                    ctx.SYM_NULLABLE_TYPE_DECL() != null)
                )
            }
        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmRoutineDecl(ctx: BmmlParser.BmmRoutineDeclContext) {
        abstractFlag = ctx.SYM_ABSTRACT() != null
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmProcedureDecl(ctx: BmmlParser.BmmProcedureDeclContext) {
        val procName = ctx.bmmFeatureName().text

        // create the proc def
        bmmRoutine = BmmProcedure(procName, bmmClassCtx.featureDoc[procName]!!, abstractFlag)

        this.visitChildren(ctx)

        bmmClassCtx.bmmClass.addProcedure(featGroupName, bmmProcedure)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmFunctionDecl(ctx: BmmlParser.BmmFunctionDeclContext) {
        val funcName = ctx.bmmFeatureName().text

        // Create type in bmmType
        visitTypeId(ctx.typeId())

        // create the function def
        bmmRoutine = BmmFunction(
            funcName, bmmClassCtx.featureDoc[funcName]!!, bmmType, abstractFlag)

        this.visitChildren(ctx)

        bmmClassCtx.bmmClass.addFunction(featGroupName, bmmFunction)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmFeatureName(ctx: BmmlParser.BmmFeatureNameContext) {
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmParamsDecl(ctx: BmmlParser.BmmParamsDeclContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmParamDecl(ctx: BmmlParser.BmmParamDeclContext) {
        // Create type in bmmType
        visitTypeId(ctx.typeId())

        bmmRoutine.addParameter(BmmParameter(ctx.bmmVarId().text, bmmType))
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmAliasBlock(ctx: BmmlParser.BmmAliasBlockContext) {
        val symbols = ctx.bmmAliasId().map { bmmAliasId ->
            bmmAliasId.STRING().text
        }
        bmmFunction.operatorDefinition = BmmOperator (symbols)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmAliasId(ctx: BmmlParser.BmmAliasIdContext) {
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmPrecondBlock(ctx: BmmlParser.BmmPrecondBlockContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmPostcondBlock(ctx: BmmlParser.BmmPostcondBlockContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmStatementBlock(ctx: BmmlParser.BmmStatementBlockContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmVarId(ctx: BmmlParser.BmmVarIdContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmStaticId(ctx: BmmlParser.BmmStaticIdContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitClassNameDecl(ctx: BmmlParser.ClassNameDeclContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitClassGenParmName(ctx: BmmlParser.ClassGenParmNameContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmInvariantDecl(ctx: BmmlParser.BmmInvariantDeclContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmStatement(ctx: BmmlParser.BmmStatementContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmVariableDecl(ctx: BmmlParser.BmmVariableDeclContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmAssignment(ctx: BmmlParser.BmmAssignmentContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmAssertion(ctx: BmmlParser.BmmAssertionContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitStatementBlock(ctx: BmmlParser.StatementBlockContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitStatement(ctx: BmmlParser.StatementContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDeclaration(ctx: BmmlParser.DeclarationContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitVariableDecl(ctx: BmmlParser.VariableDeclContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitConstantDecl(ctx: BmmlParser.ConstantDeclContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitAssignment(ctx: BmmlParser.AssignmentContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitAssertion(ctx: BmmlParser.AssertionContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTypeId(ctx: BmmlParser.TypeIdContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitSimpleTypeId(ctx: BmmlParser.SimpleTypeIdContext) {
        if (ctx.text.length > 1) {
            val bmmClass: BmmClass? = bmmModelAstContext.bmmClass(ctx.text)
            when {
                (bmmClass == null) ->
                    BmmBuilderException("No class found for type ${ctx.text}")

                (bmmClass !is BmmSimpleClass) ->
                    BmmBuilderException("Class found for type ${ctx.text} should be BmmSimpleClass")

                else -> {
                    bmmType = BmmSimpleType(bmmClass)
                    bmmModelAstContext.addType(bmmType)
                }
            }
        } else  // it's a bare generic parameter type, e.g. 'T'
            bmmType = BmmParameterType(ctx.text)
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitSimpleTypeName(ctx: BmmlParser.SimpleTypeNameContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTypeValueConstraint(ctx: BmmlParser.TypeValueConstraintContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitNamespaceId(ctx: BmmlParser.NamespaceIdContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitNamespaceSegmentId(ctx: BmmlParser.NamespaceSegmentIdContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitGenericTypeId(ctx: BmmlParser.GenericTypeIdContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitFunctionalTypeId(ctx: BmmlParser.FunctionalTypeIdContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElExpression(ctx: BmmlParser.ElExpressionContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElOperatorExpression(ctx: BmmlParser.ElOperatorExpressionContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElBooleanExpr(ctx: BmmlParser.ElBooleanExprContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElBooleanLeaf(ctx: BmmlParser.ElBooleanLeafContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElForAllExpr(ctx: BmmlParser.ElForAllExprContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElThereExistsExpr(ctx: BmmlParser.ElThereExistsExprContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElArithmeticConstraintExpr(ctx: BmmlParser.ElArithmeticConstraintExprContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElGeneralConstraintExpr(ctx: BmmlParser.ElGeneralConstraintExprContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElArithmeticComparisonExpr(ctx: BmmlParser.ElArithmeticComparisonExprContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElComparisonBinop(ctx: BmmlParser.ElComparisonBinopContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElArithmeticExpr(ctx: BmmlParser.ElArithmeticExprContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElArithmeticLeaf(ctx: BmmlParser.ElArithmeticLeafContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElArithmeticValue(ctx: BmmlParser.ElArithmeticValueContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElObjectComparisonExpr(ctx: BmmlParser.ElObjectComparisonExprContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElEqualityBinop(ctx: BmmlParser.ElEqualityBinopContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElTuple(ctx: BmmlParser.ElTupleContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElTerminal(ctx: BmmlParser.ElTerminalContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElSimpleTerminal(ctx: BmmlParser.ElSimpleTerminalContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElValueGenerator(ctx: BmmlParser.ElValueGeneratorContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElBareRef(ctx: BmmlParser.ElBareRefContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElInstantiableRef(ctx: BmmlParser.ElInstantiableRefContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElScopedFeatureRef(ctx: BmmlParser.ElScopedFeatureRefContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElScoper(ctx: BmmlParser.ElScoperContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElBoundVariableId(ctx: BmmlParser.ElBoundVariableIdContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElLocalVariableId(ctx: BmmlParser.ElLocalVariableIdContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElConstantId(ctx: BmmlParser.ElConstantIdContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElFunctionCall(ctx: BmmlParser.ElFunctionCallContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElExprList(ctx: BmmlParser.ElExprListContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlDecisionTable(ctx: BmmlParser.DlDecisionTableContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlCaseTable(ctx: BmmlParser.DlCaseTableContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlConditionTable(ctx: BmmlParser.DlConditionTableContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlConditionBranch(ctx: BmmlParser.DlConditionBranchContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlConditionDefaultBranch(ctx: BmmlParser.DlConditionDefaultBranchContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlBinaryChoice(ctx: BmmlParser.DlBinaryChoiceContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlGeneralCaseTable(ctx: BmmlParser.DlGeneralCaseTableContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlGeneralCaseBranch(ctx: BmmlParser.DlGeneralCaseBranchContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlGeneralCaseDefaultBranch(ctx: BmmlParser.DlGeneralCaseDefaultBranchContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlSimpleCaseTable(ctx: BmmlParser.DlSimpleCaseTableContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlSimpleCaseBranch(ctx: BmmlParser.DlSimpleCaseBranchContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlSimpleCaseDefaultBranch(ctx: BmmlParser.DlSimpleCaseDefaultBranchContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCComplexObject(ctx: BmmlParser.CComplexObjectContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitNodeId(ctx: BmmlParser.NodeIdContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitNodeIdCode(ctx: BmmlParser.NodeIdCodeContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCAttributes(ctx: BmmlParser.CAttributesContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCAttribute(ctx: BmmlParser.CAttributeContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCAttributeDef(ctx: BmmlParser.CAttributeDefContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCRegularObjectOrdered(ctx: BmmlParser.CRegularObjectOrderedContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitSiblingOrder(ctx: BmmlParser.SiblingOrderContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCRegularObject(ctx: BmmlParser.CRegularObjectContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCArchetypeRoot(ctx: BmmlParser.CArchetypeRootContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCComplexObjectProxy(ctx: BmmlParser.CComplexObjectProxyContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCRegularPrimitiveObject(ctx: BmmlParser.CRegularPrimitiveObjectContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitArchetypeSlot(ctx: BmmlParser.ArchetypeSlotContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCIncludes(ctx: BmmlParser.CIncludesContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCExcludes(ctx: BmmlParser.CExcludesContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitArchetypeIdConstraint(ctx: BmmlParser.ArchetypeIdConstraintContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitArchetypeIdPath(ctx: BmmlParser.ArchetypeIdPathContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCAttributeTuple(ctx: BmmlParser.CAttributeTupleContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCAttributeTupleAttrs(ctx: BmmlParser.CAttributeTupleAttrsContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCPrimitiveTuples(ctx: BmmlParser.CPrimitiveTuplesContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCPrimitiveTuple(ctx: BmmlParser.CPrimitiveTupleContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCExistence(ctx: BmmlParser.CExistenceContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitExistence(ctx: BmmlParser.ExistenceContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCCardinality(ctx: BmmlParser.CCardinalityContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCardinality(ctx: BmmlParser.CardinalityContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCOccurrences(ctx: BmmlParser.COccurrencesContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitMultiplicity(ctx: BmmlParser.MultiplicityContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitMultiplicityMod(ctx: BmmlParser.MultiplicityModContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitOrderingMod(ctx: BmmlParser.OrderingModContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitUniqueMod(ctx: BmmlParser.UniqueModContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitRmTypeId(ctx: BmmlParser.RmTypeIdContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitRmAttributeId(ctx: BmmlParser.RmAttributeIdContext) {
        this.visitChildren(ctx)
    }

    fun createBmmType(typeIdCtx: BmmlParser.TypeIdContext): BmmType {
        TODO("Not yet implemented")
    }

    private lateinit var bmmClassCtx: BmmClassAstContext
    private lateinit var bmmEnumCtx: BmmEnumAstContext

    private lateinit var featGroupName: String
    private lateinit var bmmFeatureGroup: BmmFeatureGroup

    private lateinit var bmmRoutine: BmmRoutine
    private val bmmFunction: BmmFunction
        get() = bmmRoutine as BmmFunction

    private val bmmProcedure: BmmProcedure
        get() = bmmRoutine as BmmProcedure

    private var abstractFlag: Boolean

    private lateinit var bmmType: BmmType

    /**
     * pre-built set of BmmClass & BmmEnumeration, from first pass
     */
    private val bmmModelAstContext: BmmModelAstContext = bmmModelAstContext

    private fun isIndexedContainerType (typeId: BmmlParser.TypeIdContext): Boolean {
        val genTypeId = typeId.genericTypeId()
        return if (genTypeId != null)
            genTypeId.simpleTypeName().text.equals(BmmBuiltins.BUILTIN_MAP_TYPE_NAME)
        else
            false
    }

    private fun isContainerType (typeId: BmmlParser.TypeIdContext): Boolean {
        val genTypeId = typeId.genericTypeId()
        return if (genTypeId != null)
            BmmBuiltins.builtinContainerTypes.contains(genTypeId.simpleTypeName().text)
        else
            false
    }

    override fun defaultResult() { }
}