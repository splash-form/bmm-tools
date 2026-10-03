// Generated from /home/thomas/Splash/splashform/bmm-tools/bmmParser/src/main/antlr/BmmlParser.g4 by ANTLR 4.13.1
package org.splashform.bmmBuilder

import org.splashform.definitions.BmmSyntaxDefinitions
import org.antlr.v4.kotlinruntime.ParserRuleContext
import org.antlr.v4.kotlinruntime.tree.TerminalNode
import org.splashform.bmmModel.BasicDefinitions
import org.splashform.definitions.BmmBuiltins
import org.splashform.bmmModel.feature.BmmConstant
import org.splashform.bmmModel.feature.BmmContainerProperty
import org.splashform.bmmModel.feature.BmmFunction
import org.splashform.bmmModel.feature.BmmIndexedContainerProperty
import org.splashform.bmmModel.feature.BmmOperator
import org.splashform.bmmModel.feature.BmmParameter
import org.splashform.bmmModel.feature.BmmProcedure
import org.splashform.bmmModel.feature.BmmProperty
import org.splashform.bmmModel.feature.BmmRoutine
import org.splashform.bmmModel.feature.BmmTaggedExpression
import org.splashform.bmmModel.feature.BmmSingleton
import org.splashform.bmmModel.feature.BmmUnitaryProperty
import org.splashform.bmmModel.metaClass.BmmClass
import org.splashform.bmmModel.metaClass.BmmEnumerationInteger
import org.splashform.bmmModel.metaClass.BmmEnumerationString
import org.splashform.bmmModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaClass.BmmSimpleClass
import org.splashform.bmmModel.metaClass.BmmValueSetSpec
import org.splashform.bmmModel.statement.BmmFunctionExpression
import org.splashform.bmmModel.type.BmmFunctionType
import org.splashform.bmmModel.type.BmmProcedureType
import org.splashform.bmmModel.type.BmmRoutineType
import org.splashform.bmmModel.type.BmmContainerType
import org.splashform.bmmModel.type.BmmEffectiveType
import org.splashform.bmmModel.type.BmmGenericType
import org.splashform.bmmModel.type.BmmIndexedContainerType
import org.splashform.bmmModel.type.BmmModelType
import org.splashform.bmmModel.type.BmmParameterType
import org.splashform.bmmModel.type.BmmSimpleType
import org.splashform.bmmModel.type.BmmType
import org.splashform.bmmModel.type.BmmUnitaryType
import org.splashform.bmmModel.value.BmmBooleanValue
import org.splashform.bmmModel.value.BmmCharacterValue
import org.splashform.bmmModel.value.BmmContainerValue
import org.splashform.bmmModel.value.BmmDecimalValue
import org.splashform.bmmModel.value.BmmIndexedContainerValue
import org.splashform.bmmModel.value.BmmIntegerValue
import org.splashform.bmmModel.value.BmmPrimitiveValue
import org.splashform.bmmModel.value.BmmStringValue
import org.splashform.definitions.ElDefinitions
import org.splashform.definitions.ElDefinitions.SYM_RESULT
import org.splashform.definitions.ElDefinitions.SYM_SELF
import org.splashform.elModel.ElFeatureRef
import org.splashform.elModel.ElFunctionCall
import org.splashform.elModel.ElPropertyRef
import org.splashform.elModel.ElStaticRef
import org.splashform.elModel.agent.ElFunctionAgent
import org.splashform.elModel.expression.ElBinaryOperator
import org.splashform.elModel.expression.ElExpression
import org.splashform.elModel.expression.ElLiteral
import org.splashform.elModel.expression.ElOperator
import org.splashform.elModel.expression.ElTuple
import org.splashform.elModel.expression.ElTupleItem
import org.splashform.elModel.expression.ElUnaryOperator
import org.splashform.elModel.expression.ElValueGenerator
import org.splashform.elModel.reference.ElReadonlyVariableRef
import org.splashform.elModel.reference.ElTypeRef
import org.splashform.elModel.reference.ElWritableVariableRef
import org.splashform.bmmParser.generated.BmmlParser
import org.splashform.bmmParser.generated.BmmlParserBaseVisitor
import org.splashform.bmmUtils.Logger
import java.util.Stack
import kotlin.collections.contains

/**
 * This class is an implementation of [BmmlParserBaseVisitor], that is used to build BmmClass
 * objects from their initial instantiated but empty state. This phase builds a full BmmClass
 * or BmmEnumeration.
 */
class BmmClassBuilderVisitor(bmmModelBuildContext: BmmModelBuildContext) :
    BmmlParserBaseVisitor<Unit>()
{
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmModuleDef(ctx: BmmlParser.BmmModuleDefContext) {
        visitChildren(ctx)
    }

    override fun visitNoticeBlock(ctx: BmmlParser.NoticeBlockContext) {
    }

    override fun visitBmmModuleImport(ctx: BmmlParser.BmmModuleImportContext) {
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmModuleDecl(ctx: BmmlParser.BmmModuleDeclContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmClassDecl(ctx: BmmlParser.BmmClassDeclContext) {
        bmmClassBuildCtx  = bmmModelBuildContext.bmmClassAstContext(ctx.classNameDecl().simpleTypeName().text)!!
        bmmClassBuildCtx.bmmClass.sourceLine = sourceLine(ctx.classNameDecl())
        if (bmmModelBuildContext.bmmTypes.containsKey(BasicDefinitions.ANY_TYPE_NAME)) {
            val anyType: BmmType = bmmModelBuildContext.bmmTypes[BasicDefinitions.ANY_TYPE_NAME]!!
            if (anyType !is BmmSimpleType)
                reportError (ctx,
                    "In ${bmmClassBuildCtx.bmmClass}, found ${BasicDefinitions.ANY_TYPE_NAME} but is not BmmSimpleType"
                )
            else
                bmmAnyType = anyType
        } else
            reportError (ctx,"Could not find ${BasicDefinitions.ANY_TYPE_NAME} type")

        visitChildren(ctx)
    }

    override fun visitClassGenParmsDecl(ctx: BmmlParser.ClassGenParmsDeclContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmClassInheritDecl(ctx: BmmlParser.BmmClassInheritDeclContext) {
        ctx.typeId().forEach { inhTypeIdCtx ->
            // Create type in bmmType
            Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitBmmClassInheritDecl: ENTER ${inhTypeIdCtx.text}" }

            visitTypeId(inhTypeIdCtx)
            if (bmmType.peek() is BmmModelType) {
                val inhClassname = (bmmType.peek() as BmmModelType).definingClass.name

                // Warn if Any type is included, because it messes up round tripping
                if (inhClassname.equals(BasicDefinitions.ANY_TYPE_NAME, ignoreCase = true))
                    reportWarning (ctx,
                        "Warning: inheritance to $inhClassname declaration ignored; recommend removal"
                    )
                else if (!bmmClassBuildCtx.bmmClass.hasInheritanceParent(inhClassname))
                    bmmClassBuildCtx.bmmClass.addInheritanceParent(bmmType.peek() as BmmModelType, sourceLine(inhTypeIdCtx))
                else
                    reportError (ctx,
                        "Error: adding type $inhClassname as ancestor of ${bmmClassBuildCtx.bmmClass.name} will create a cycle"
                    )
            } else
                reportError (ctx,"In ${bmmClassBuildCtx.bmmClass}, could not create type for inherited type ${inhTypeIdCtx.text}")

            popBmmType("visitBmmClassInheritDecl(1): POP")
        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmEnumDecl(ctx: BmmlParser.BmmEnumDeclContext) {
        bmmEnumBuildCtx = bmmModelBuildContext.bmmEnumAstContext(ctx.classNameDecl().simpleTypeName().text)!!
        bmmEnumBuildCtx.bmmEnumeration.sourceLine = sourceLine(ctx.classNameDecl())
        visitChildren(ctx)

        // add the type to the type table
        bmmModelBuildContext.addType(bmmEnumBuildCtx.bmmEnumeration.type)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmEnumBaseDecl(ctx: BmmlParser.BmmEnumBaseDeclContext) {
        if (ctx.simpleTypeId().text.equals(
                BmmEnumerationString.STRING_ENUM_TYPE_NAME, ignoreCase = true)
        )
            bmmEnumBuildCtx.bmmEnumeration.addInheritanceParent(bmmModelBuildContext.bmmClassAsts[BmmEnumerationString.STRING_ENUM_TYPE_NAME]!!.bmmClass.type)
        else
            bmmEnumBuildCtx.bmmEnumeration.addInheritanceParent(bmmModelBuildContext.bmmClassAsts[BmmEnumerationInteger.INTEGER_ENUM_TYPE_NAME]!!.bmmClass.type)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmEnumValueGroup(ctx: BmmlParser.BmmEnumValueGroupContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmEnumValueDecl(ctx: BmmlParser.BmmEnumValueDeclContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmEnumIntegerValueDecl(ctx: BmmlParser.BmmEnumIntegerValueDeclContext) {
        val featureName = ctx.bmmVarId().text
        bmmEnumBuildCtx.bmmEnumeration.addItem( featureName,
            BmmIntegerValue(ctx.INTEGER().text),
            bmmEnumBuildCtx.featureDoc[featureName]!!)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmEnumStringValueDecl(ctx: BmmlParser.BmmEnumStringValueDeclContext) {
        val featureName = ctx.bmmVarId().text
        bmmEnumBuildCtx.bmmEnumeration.addItem( featureName,
            BmmStringValue(ctx.STRING().text.substring(1, ctx.STRING().text.length - 1)),
            bmmEnumBuildCtx.featureDoc[featureName]!!)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmFeatureGroup(ctx: BmmlParser.BmmFeatureGroupContext) {
        featGroupName = ctx.bmmFeatureGroupDecl().STRING().text.removePrefix("\"").removeSuffix("\"")
        bmmClassBuildCtx.bmmClass.addFeatureGroup(featGroupName)
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmFeatureGroupDecl(ctx: BmmlParser.BmmFeatureGroupDeclContext) {}

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmFeatureDecl(ctx: BmmlParser.BmmFeatureDeclContext) {
        visitChildren(ctx)
    }

    /**
     * Process AST of the following rule:
     *      bmmConstantDecl: SYM_CONSTANT bmmStaticId ':' typeId SYM_EQ elExpression ;
     */
    override fun visitBmmConstantDecl(ctx: BmmlParser.BmmConstantDeclContext) {
        val featureName = ctx.bmmStaticId().text

        // visit the type, which will generate its structural form
        visitChildren(ctx)

        val bmmConstant = BmmConstant(
            featureName,
            bmmClassBuildCtx.featureDoc[featureName]!!,
            bmmType.peek(),
            elExpression.peek()
        )
        bmmConstant.sourceLine = sourceLine(ctx.bmmStaticId())
        bmmClassBuildCtx.bmmClass.addFeature(featGroupName, bmmConstant)

        // remove the ElExpression for the constant initialiser from the stack
        popElExpression("visitBmmConstantDecl: POP")

        popBmmType("visitBmmConstantDecl: POP")
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmSingletonDecl(ctx: BmmlParser.BmmSingletonDeclContext) {
        val featureName = ctx.bmmStaticId().text

        // Create type in bmmType
        visitChildren(ctx)
        val bmmSingleton = BmmSingleton(
            featureName,
            bmmClassBuildCtx.featureDoc[featureName]!!,
            bmmType.peek()
        )
        bmmSingleton.sourceLine = sourceLine(ctx.bmmStaticId())
        bmmClassBuildCtx.bmmClass.addFeature(featGroupName, bmmSingleton)

        popBmmType("visitBmmSingletonDecl: POP bmmType")
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmPropertyDecl(ctx: BmmlParser.BmmPropertyDeclContext) {
        val featureName = ctx.bmmFeatureName().text
        // Create type in bmmType stack
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitBmmPropertyDecl: ENTER $featureName" }

        visitChildren(ctx)
        when {
            // ------ BmmIndexedContainerType ------
            (bmmType.peek() is BmmIndexedContainerType) -> {
                bmmClassBuildCtx.bmmClass.addFeature(featGroupName, BmmIndexedContainerProperty(
                    featureName, bmmClassBuildCtx.featureDoc[featureName]!!,
                    bmmType.peek() as BmmIndexedContainerType,
                    ctx.SYM_NULLABLE_TYPE_DECL() != null)
                )
            }
            // ------ BmmContainerType ------
            (bmmType.peek() is BmmContainerType) -> {
                bmmClassBuildCtx.bmmClass.addFeature(featGroupName, BmmContainerProperty(
                    featureName, bmmClassBuildCtx.featureDoc[featureName]!!,
                    bmmType.peek() as BmmContainerType,
                    ctx.SYM_NULLABLE_TYPE_DECL() != null)
                )
            }
            // ------ BmmUnitaryType ------
            else -> {
                bmmClassBuildCtx.bmmClass.addFeature(featGroupName, BmmUnitaryProperty(
                    featureName, bmmClassBuildCtx.featureDoc[featureName]!!,
                    bmmType.peek() as BmmUnitaryType,
                    ctx.SYM_NULLABLE_TYPE_DECL() != null)
                )
            }
        }

        val bmmProperty = bmmClassBuildCtx.bmmClass.featureWithName(featureName) as BmmProperty
        bmmProperty.sourceLine = sourceLine(ctx.bmmFeatureName())

        // If the property represents a reference, set the appropriate flag
        if (ctx.SYM_REF() != null)
            bmmProperty.isReference = true

        popBmmType("visitBmmPropertyDecl(1): POP")
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmRoutineDecl(ctx: BmmlParser.BmmRoutineDeclContext) {
        abstractFlag = ctx.SYM_ABSTRACT() != null
        visitChildren(ctx)
        bmmRoutine = null
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmProcedureDecl(ctx: BmmlParser.BmmProcedureDeclContext) {
        val procName = ctx.bmmFeatureName().text

        // create the proc def
        bmmRoutine = BmmProcedure(procName, bmmClassBuildCtx.featureDoc[procName]!!, abstractFlag)
        bmmRoutine!!.sourceLine = sourceLine(ctx.bmmFeatureName())

        // gather the params and body
        visitChildren(ctx)

        bmmClassBuildCtx.bmmClass.addFeature(featGroupName, bmmProcedure)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmFunctionDecl(ctx: BmmlParser.BmmFunctionDeclContext) {
        val funcName = ctx.bmmFeatureName()!!.text
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitBmmFunctionDecl: ENTER" }

        // Creates type in bmmType
        visitTypeId(ctx.typeId()!!)
        bmmRoutine = BmmFunction(
            funcName, bmmClassBuildCtx.featureDoc[funcName]!!, bmmType.peek(), abstractFlag)
        bmmRoutine!!.sourceLine = sourceLine(ctx.bmmFeatureName()!!)
        popBmmType("visitBmmFunctionDecl(1): POP")

        //
        // From here, we process the pieces separately rather than just visting all children
        //
        if (ctx.bmmParamsDecl() != null)
            visitBmmParamsDecl(ctx.bmmParamsDecl()!!)

        if (ctx.bmmAliasBlock() != null)
            visitBmmAliasBlock(ctx.bmmAliasBlock()!!)

        if (ctx.bmmRoutineBody() != null)
            visitBmmRoutineBody(ctx.bmmRoutineBody()!!)

        if (ctx.bmmFunctionExpr() != null)
            visitBmmFunctionExpr(ctx.bmmFunctionExpr()!!)

        bmmClassBuildCtx.bmmClass.addFeature(featGroupName, bmmFunction)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmRoutineBody(ctx: BmmlParser.BmmRoutineBodyContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmFunctionExpr(ctx: BmmlParser.BmmFunctionExprContext) {
        visitChildren(ctx)
        bmmFunction.definition = BmmFunctionExpression(elExpression.peek())
        popElExpression("visitBmmFunctionExpr")
    }

    override fun visitBmmFeatureName(ctx: BmmlParser.BmmFeatureNameContext) {
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmParamsDecl(ctx: BmmlParser.BmmParamsDeclContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmParamDecl(ctx: BmmlParser.BmmParamDeclContext) {
        // Create type in bmmType
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitBmmParamDecl: ENTER" }

        visitChildren(ctx)
        bmmRoutine!!.addParameter(BmmParameter(ctx.bmmVarId().text, bmmType.peek()))
        popBmmType("visitBmmParamDecl(1): POP")
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmAliasBlock(ctx: BmmlParser.BmmAliasBlockContext) {
        val symbols = ctx.bmmAliasId().map { bmmAliasId ->
            bmmAliasId.STRING().text.removePrefix("\"").removeSuffix("\"")
        }
        bmmFunction.operatorDefinition = BmmOperator (symbols)
    }

    override fun visitBmmAliasId(ctx: BmmlParser.BmmAliasIdContext) {
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmPrecondBlock(ctx: BmmlParser.BmmPrecondBlockContext) {
        // following this call, there should be a routineAssertionFunction to add to the
        // current routine
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmPrecondBlock: ENTER ${ctx.text}" }

        buildingPrecond = true

        visitChildren(ctx)

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmPrecondBlock: EXIT" }
    }

    override fun visitBmmPostcondBlock(ctx: BmmlParser.BmmPostcondBlockContext) {
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmPostcondBlock: ENTER ${ctx.text}" }

        buildingPrecond = false

        visitChildren(ctx)

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmPostcondBlock: EXIT" }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmStatementBlock(ctx: BmmlParser.BmmStatementBlockContext) {
        visitChildren(ctx)
    }

    override fun visitFunctionalTypeId(ctx: BmmlParser.FunctionalTypeIdContext) {
        if (ctx.functionalResultTypeId().text == BasicDefinitions.UNIT_TYPE_NAME)
            bmmRoutineType.push(BmmProcedureType())
        else
            bmmRoutineType.push(BmmFunctionType(BmmBuiltins.anyType))

        visitChildren(ctx)

        // grab the built functional type, put it on the main type stack, and pop off the
        // functional type stack
        pushBmmType(bmmRoutineType.peek(), "visitFunctionalTypeId(1): PUSH")

        bmmRoutineType.pop()
    }

    override fun visitFunctionalParamTypeId(ctx: BmmlParser.FunctionalParamTypeIdContext) {
        // get one param type
        visitChildren(ctx)
        bmmRoutineType.peek().addArgumentType(bmmType.peek())

        popBmmType("visitFunctionalParamTypeId(1): POP")
    }

    override fun visitFunctionalResultTypeId(ctx: BmmlParser.FunctionalResultTypeIdContext) {
        // if it's a function, get result type
        if (bmmRoutineType.peek() is BmmFunctionType) {
            visitChildren(ctx)
            (bmmRoutineType.peek() as BmmFunctionType).resultType = bmmType.peek()

            popBmmType("visitFunctionalResultTypeId(1): POP")
        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmVarId(ctx: BmmlParser.BmmVarIdContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmStaticId(ctx: BmmlParser.BmmStaticIdContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitClassNameDecl(ctx: BmmlParser.ClassNameDeclContext) {
        visitChildren(ctx)
    }

    override fun visitClassGenParmDecl(ctx: BmmlParser.ClassGenParmDeclContext) {
        visitChildren(ctx)
        if (bmmClassBuildCtx.bmmClass is BmmGenericClass) {
            val bmmGenClass: BmmGenericClass = bmmClassBuildCtx.bmmClass as BmmGenericClass
            if (ctx.typeId() != null) {
                bmmGenClass.addGenericParameter(
                    BmmParameterType(ctx.simpleTypeName().text,
                        bmmType.peek() as BmmEffectiveType,
                        bmmAnyType))

                popBmmType("visitClassGenParmDecl(2): POP")
            } else
                bmmGenClass.addGenericParameter(
                    BmmParameterType(ctx.simpleTypeName().text, bmmAnyType))
        }
        else
            reportError (ctx,"Class ${bmmClassBuildCtx.bmmClass.name} should be BmmGenericClass but is not")
    }

    /**
     * TODO
     */
    override fun visitBmmInvariantDecl(ctx: BmmlParser.BmmInvariantDeclContext) {
        visitChildren(ctx)
    }

    /**
     * TODO
     */
    override fun visitBmmStatement(ctx: BmmlParser.BmmStatementContext) {
        visitChildren(ctx)
    }

    /**
     * TODO
     */
    override fun visitBmmVariableDecl(ctx: BmmlParser.BmmVariableDeclContext) {
        visitChildren(ctx)
    }

    /**
     * TODO
     */
    override fun visitBmmAssignment(ctx: BmmlParser.BmmAssignmentContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmRoutineAssertion(ctx: BmmlParser.BmmRoutineAssertionContext) {
        // create a bmmRoutineTaggedExpression object to represent the assertion function
        bmmRoutineTaggedExpr = BmmTaggedExpression(ctx.LC_ID().text)

        visitChildren(ctx)

        bmmRoutineTaggedExpr!!.expression = elExpression.peek()

        if (buildingPrecond)
            bmmRoutine!!.addPreCondition(bmmRoutineTaggedExpr!!)
        else
            bmmRoutine!!.addPostCondition(bmmRoutineTaggedExpr!!)

        bmmRoutineTaggedExpr = null

        popElExpression("visitBmmRoutineAssertion: POP")
    }

    override fun visitBmmClassAssertion(ctx: BmmlParser.BmmClassAssertionContext) {
        // create a bmmInvariantTaggedExpression object to represent the assertion function
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmClassAssertion: ENTER ${ctx.text}" }

        bmmInvariantTaggedExpression = BmmTaggedExpression(ctx.LC_ID().text)

        visitChildren(ctx)

        // get the built expression
        bmmInvariantTaggedExpression!!.expression = elExpression.peek()
        bmmClassBuildCtx.bmmClass.addInvariant(bmmInvariantTaggedExpression!!)
        bmmInvariantTaggedExpression = null

        popElExpression("visitBmmClassAssertion: POP")

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmClassAssertion: EXIT" }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmAssertionStatement(ctx: BmmlParser.BmmAssertionStatementContext) {
        visitChildren(ctx)
    }

    override fun visitTypeId(ctx: BmmlParser.TypeIdContext) {
        bmmTypeStackDebugIndent += 1
        visitChildren(ctx)
        bmmTypeStackDebugIndent -= 1
    }

    /**
     * Logically terminal, with no more type ids below.
     */
    override fun visitSimpleTypeId(ctx: BmmlParser.SimpleTypeIdContext) {
        // check if it's a bare generic parameter type, e.g. 'T'
        val simpleTypeName = ctx.simpleTypeName().text
        if (simpleTypeName.length > 1) {
            val bmmClass: BmmClass? = bmmModelBuildContext.bmmClass(simpleTypeName)
            when {
                (bmmClass == null) ->
                    reportError (ctx, "no class found for type ${simpleTypeName} - missing import?")

                (bmmClass !is BmmSimpleClass) ->
                    reportError (ctx, "class found for type ${simpleTypeName} should be BmmSimpleClass, or else declaration should be generic")

                else -> {
                    val newTYpe = BmmSimpleType(bmmClass)
                    pushBmmType (newTYpe, "visitSimpleTypeId(1): PUSH  ${newTYpe.typeName}")
                    bmmModelBuildContext.addType(bmmType.peek())
                }
            }
        } else {
            val newType = BmmParameterType(simpleTypeName)
            pushBmmType(newType, "visitSimpleTypeId(2): PUSH  ${newType.typeName}")
        }

        // process any constraint
        visitChildren(ctx)
    }

    /**
     * Nothing needed.
     */
    override fun visitSimpleTypeName(ctx: BmmlParser.SimpleTypeNameContext) { }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTypeValueConstraint(ctx: BmmlParser.TypeValueConstraintContext) {
        if (bmmType.peek() is BmmModelType)
            (bmmType.peek() as BmmModelType).setValueConstraint(BmmValueSetSpec(ctx.namespaceId().text))
    }

    /**
     * Nothing needed.
     */
    override fun visitNamespaceId(ctx: BmmlParser.NamespaceIdContext) {  }

    /**
     * Nothing needed.
     */
    override fun visitNamespaceSegmentId(ctx: BmmlParser.NamespaceSegmentIdContext) {  }

    /**
     * This function converts parsed generic types to BMM metatypes like BmmContainerType, BmmGenericType.
     * It uses recursive calling to visitTypeId() on the parameter types, so that an initial call will
     * have the effect that the entire generic type - including nested generic forms - will have been
     * completely processed.
     *
     * We have to detect whether there are nested containers, like List<List<String>>, for which we have to
     * use BmmGenericType, not BmmContainerType or BmmIndexedContainerType, because the latter two only take
     * BmmUnitaryType parameters. The local variable hasContainerParam flag does this. If generic nesting is
     * detected within the initial call, the flag hasContainerParam is turned on.
     *
     * The global var inNestedContainer is used during the recursive calling to know whether to avoid trying
     * to use BmmContainerType or BmmIndexedContainerType - if there are nested containers, only BmmGenericType
     * may be used.
     *
     * The startNestedContainer flag captures whether we are entering into a nested container type for the
     * first time, and is used to turn off when finally backing out of the recursive call chain.
     */
    override fun visitGenericTypeId(ctx: BmmlParser.GenericTypeIdContext) {
        val simpleTypeName = ctx.simpleTypeName().text

        var hasContainerParam: Boolean = false
        hasContainerParam = ctx.typeId().any{ it -> typeIdIsContainer(it)}

        val startNestedContainer = !inNestedContainer && hasContainerParam
        inNestedContainer = inNestedContainer || hasContainerParam
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitGenericTypeId: ENTER ${ctx.text}" }
        if (startNestedContainer)
            Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "turning ON inNestedGeneric flag" }
        else if (inNestedContainer)
            Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "IN inNestedGeneric flag" }

        val bmmClass: BmmClass? = bmmModelBuildContext.bmmClass(simpleTypeName)
        if (bmmClass == null)
            reportError (ctx, "no class found for type $simpleTypeName in generic type ${ctx.text}")

        when {
            //
            // Type is Map<String, Thing> or similar. If there is any nested container, like
            // Map<String, Map<String, String>>, it falls through to pure generic processing.
            // This is because the meta type BmmIndexedContainerType cannot be used for nested
            // containers, only containers of BMM Unitary types.
            // However, non-container generics, like Map<String, Thing<T>>, are processed here.
            //
            (simpleTypeName.equals(BmmBuiltins.BUILTIN_MAP_TYPE_NAME) && !inNestedContainer) -> {
                when {
                    (bmmClass !is BmmGenericClass) ->
                        reportError (ctx, "class $simpleTypeName should be generic")

                    (ctx.typeId().size != 2) ->
                        reportError (ctx, "class $simpleTypeName should have two parameters")

                    else -> {
                        val keyTypeName = ctx.typeId(0)!!.text
                        val bmmKeyClass: BmmSimpleClass? =
                            bmmModelBuildContext.bmmClass(keyTypeName) as BmmSimpleClass?

                        if (bmmKeyClass != null) {
                            val bmmKeyType = BmmSimpleType(bmmKeyClass)

                            // Construct the item type, which could be anything
                            visitTypeId(ctx.typeId(1)!!)
                            val bmmItemType = bmmType.peek()

                            // if the item type is a unitary type, we use the BmmIndexedContainerType meta-type
                            if (bmmItemType is BmmUnitaryType) {
                                bmmModelBuildContext.addType(bmmItemType)
                                popBmmType("visitGenericTypeId(2): POP")

                                val newType = BmmIndexedContainerType(bmmItemType, bmmKeyType, bmmClass)
                                pushBmmType(newType, "visitGenericTypeId(2): PUSH ${newType.typeName}")

                                bmmModelBuildContext.addType(bmmKeyType)
                                bmmModelBuildContext.addType(newType)
                            }
                            // it's a BmmContainerType
                            else {
                                check (bmmItemType is BmmContainerType)

                            }
                        } else
                            reportError (ctx, "index type param $keyTypeName of class Map<> doesn't exist")
                    }
                }
            }

            //
            // Type is List<String> or Set<> or Array<>. The processing logic is the same as for Map<>,
            // i.e. nest containers fall through to generic representation rather than BmmContainerType.
            //
            (BmmBuiltins.builtinContainerTypes.contains(simpleTypeName) && !inNestedContainer) -> {
                when {
                    (bmmClass !is BmmGenericClass) ->
                        reportError (ctx, "class $simpleTypeName should be generic")

                    (ctx.typeId().size != 1) ->
                        reportError (ctx, "class $simpleTypeName should have one parameter")

                    else -> {
                        visitTypeId(ctx.typeId(0)!!)
                        val itemType: BmmUnitaryType = bmmType.peek() as BmmUnitaryType
                        popBmmType("visitGenericTypeId(3): POP")

                        val newType = BmmContainerType(itemType, bmmClass)
                        pushBmmType(newType, "visitGenericTypeId(3): PUSH ${newType.typeName}")
                        bmmModelBuildContext.addType(bmmType.peek())
                    }
                }
            }

            // it's not a built-in container type - treat as normal generic type
           (bmmClass is BmmGenericClass) -> {
                val genType = BmmGenericType( bmmClass)

                // now do all the parameters
                ctx.typeId().forEach { paramTypeId ->
                    visitTypeId(paramTypeId)
                    val parmType = bmmType.peek()

                    popBmmType("visitGenericTypeId(3): POP")

                    if (parmType is BmmUnitaryType)
                        genType.addGenericParameter(parmType)
                    else
                        reportError (ctx, "class ${ctx.text} has non-Unitary paramater type ${parmType.typeName}")
                }
                pushBmmType(genType, "visitGenericTypeId(4): PUSH ${genType.typeName}")

                bmmModelBuildContext.addType(bmmType.peek())
            }

            else -> {
                reportError(ctx, "class $simpleTypeName should be generic but is not")
            }
        }

        //
        // Turn startNestedContainer flag off, if we turned it on here, This is due to recursive calling
        // entered in the above rules (i.e. that will take care of the parameter types of the initial
        // generic type, being fully complete by here.
        //
        if (startNestedContainer) {
            inNestedContainer = false
            Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "turning off inNestedGeneric flag" }
        }
    }

    /**
     * Detect if a type signature has nested containers, i.e. if any of its parameters is List<>, Map<>
     * or similar.
     */
    private fun typeIdIsContainer(ctx: BmmlParser.TypeIdContext): Boolean {
        return ctx.text.count{it == BmmSyntaxDefinitions.GENERIC_LEFT_DELIM} > 0 &&                       // generic
            (BmmBuiltins.builtinContainerTypes.any { it -> ctx.text.startsWith(it) } ||     // List, Set etc
                    ctx.text.startsWith(BmmBuiltins.BUILTIN_MAP_TYPE_NAME)                  // Map
        )
    }

    /**
     * Adds expression to elExpression stack.
     */
    override fun visitElExpression(ctx: BmmlParser.ElExpressionContext) {
        visitChildren(ctx)
    }

    /**
     * Shared implementation for every binary-operator alternative of the unified `elExpr` rule
     * (AND/OR/XOR/IMPLIES/equality/comparison/exponent/mult-div/add-sub). All of these follow the
     * same shape: `operand ( op operand )*`. This will put as many operands as there are on the
     * stack - e.g. a AND b AND c will put 3. If there is no operator (just one matched operand),
     * this call leaves that single already-built expression untouched on the stack. Otherwise it
     * pops all the operands and left-folds them, one operator at a time, into a single chain of
     * binops (e.g. a AND b AND c -> (a AND b) AND c), pushing only the final result.
     */
    private fun visitElExprBinaryOp(ctx: ParserRuleContext, opSymbol: List<TerminalNode>, methodTag: String) {
        visitChildren(ctx)

        // no operator matched - the single operand is already on the stack, nothing more to do
        if (opSymbol.isEmpty())
            return

        val operands = mutableListOf<ElExpression>()

        // there are opSymbol.size operators, hence opSymbol.size + 1 operands to pop
        for (i in 1..opSymbol.size + 1) {
            operands.add(0, elExpression.peek())
            popElExpression("$methodTag($i): POP operand ($i)")
        }

        var accumulator = operands[0]
        for (i in opSymbol.indices) {
            accumulator = ElBinaryOperator(
                BmmOperator(listOf<String>(opSymbol[i].text)),
                accumulator,
                operands[i + 1]
            )
            Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "$methodTag($i): built $accumulator" }
        }

        // push the single, fully-folded result for subsequent use
        pushElExpression(accumulator, "$methodTag: PUSH binop $accumulator")
    }

    /**
     * Unary `¬expr`.
     */
    override fun visitElExprNot(ctx: BmmlParser.ElExprNotContext) {
        val symNot = ctx.SYM_NOT()

        visitChildren(ctx)

        // SYM_NOT is optional - if absent, the operand built by visitChildren is left untouched
        if (symNot != null) {
            val newElUnop = ElUnaryOperator(BmmOperator(listOf<String>(symNot.text)),
                ElLiteral(BmmBooleanValue(BmmBuiltins.BOOLEAN_FALSE_VALUE)))

            newElUnop.operand = elExpression.peek()
            popElExpression("visitElExprNot(1): POP operand")

            // push the new expr for subsequent use
            pushElExpression(newElUnop, "visitElExprNot(2): PUSH unop ${newElUnop.operator}")

            Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElExprNot(3): EXIT - built ${elExpression.peek()}" }
        }
    }

    override fun visitElExprAnd(ctx: BmmlParser.ElExprAndContext) =
        visitElExprBinaryOp(ctx, ctx.SYM_AND(), "visitElExprAnd")

    override fun visitElExprOr(ctx: BmmlParser.ElExprOrContext) =
        visitElExprBinaryOp(ctx, ctx.elOrBinop().map { ctx -> ctx.getChild(0) as TerminalNode }, "visitElExprOr")

    override fun visitElExprImplies(ctx: BmmlParser.ElExprImpliesContext) =
        visitElExprBinaryOp(ctx, ctx.SYM_IMPLIES(), "visitElExprImplies")

    /**
     * Equality/inequality (=, ≠) between two `elExpr` operands of any kind.
     */
    override fun visitElExprEquality(ctx: BmmlParser.ElExprEqualityContext) =
        visitElExprBinaryOp(ctx, ctx.elEqualityBinop().map { ctx -> ctx.getChild(0) as TerminalNode }, "visitElExprEquality")

    /**
     * Generic ordering comparison (>, <, ≤, ≥) between two `elExpr` operands of any kind - replaces
     * the earlier elBooleanExpr-EQ / elArithmeticComparisonExpr / elObjectComparisonExpr trio,
     * which independently duplicated this role and were the source of the grammar ambiguities.
     */
    override fun visitElExprComparison(ctx: BmmlParser.ElExprComparisonContext) =
        visitElExprBinaryOp(ctx, ctx.elComparisonBinop().map { ctx -> ctx.getChild(0) as TerminalNode }, "visitElExprComparison")

    override fun visitElExprExp(ctx: BmmlParser.ElExprExpContext) =
        visitElExprBinaryOp(ctx, listOfNotNull(ctx.SYM_CARET()), "visitElExprExp")

    override fun visitElExprMultDiv(ctx: BmmlParser.ElExprMultDivContext) =
        visitElExprBinaryOp(ctx, ctx.elMultDivBinop ().map { ctx -> ctx.getChild(0) as TerminalNode }, "visitElExprMultDiv")

    override fun visitElExprAddSub(ctx: BmmlParser.ElExprAddSubContext) =
        visitElExprBinaryOp(ctx, ctx.elAddSubBinop().map { ctx -> ctx.getChild(0) as TerminalNode }, "visitElExprAddSub")

    /**
     * TODO - ternary `cond ? a : b` form (formerly dlBinaryChoice).
     */
    override fun visitElExprTernary(ctx: BmmlParser.ElExprTernaryContext) {
        visitChildren(ctx)
    }

    /**
     * TODO - formerly visitElArithmeticConstraintExpr / visitElGeneralConstraintExpr, merged
     * into one alternative since cObjectMatcher is a strict superset of cInlineOrderedObject.
     */
    override fun visitElExprMatches(ctx: BmmlParser.ElExprMatchesContext) {
        visitChildren(ctx)
    }

    /**
     * The no-operator ("just an atom") alternative of elExpr.
     */
    override fun visitElAtom(ctx: BmmlParser.ElAtomContext) {
        visitChildren(ctx)
    }

    /**
     * The single canonical leaf/atom of elExpr. Passes through to whichever alternative matched;
     * the one case needing extra handling is a parenthesised sub-expression, which marks the
     * built operator's precedence as explicitly overridden (mirrors the old elBooleanLeafParen /
     * elArithmeticLeafParen behaviour).
     */
    override fun visitElExprParen(ctx: BmmlParser.ElExprParenContext) {
        visitChildren(ctx)

        require (elExpression.peek() is ElOperator) {
            "Class ${bmmClassBuildCtx.bmmClass.name}: Parentheses only available on operators (expr = ${elExpression.peek()})"
        }
        (elExpression.peek() as ElOperator).precedenceOverridden = true
    }

    /**
     * Build a unary operator expression representing ∃expr
     */
    override fun visitElExprVoidComparison(ctx: BmmlParser.ElExprVoidComparisonContext) {
        val newElUnop = ElUnaryOperator(BmmOperator(listOf<String>(ctx.SYM_THERE_EXISTS()!!.text)),
            ElLiteral(BmmBooleanValue(BmmBuiltins.BOOLEAN_FALSE_VALUE)))

        visitChildren(ctx)

        newElUnop.operand = elExpression.peek()
        popElExpression("visitElVoidComparison(1): POP operand")

        // push the new expr for subsequent use
        pushElExpression(newElUnop, "visitElVoidComparison(2): PUSH unop ${newElUnop.operator}")

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElVoidComparison(3): EXIT - built ${elExpression.peek()}" }
    }

    /**
     * Parsed form:
     *
     *     SYM_FOR_ALL elVariableId ':' elValueGenerator '¦' elExpr
     *
     * We convert this to a BMM structure for:
     *
     *     elValueGenerator.for_all (agent elExpr)
     */
    override fun visitElExprForAll(ctx: BmmlParser.ElExprForAllContext) {
        // first, create the function call object
        val funcCall = ElFunctionCall(ElDefinitions.SYM_FOR_ALL_TEXT, ElFunctionAgent(ElDefinitions.SYM_FOR_ALL_TEXT))

        // visit the valueGenerator, this will leave an ElExpression on the stack, which we take
        visitChildren (ctx.elValueGenerator())
        check (elExpression.peek() is ElValueGenerator)
        funcCall.scoper = (elExpression.peek() as ElValueGenerator)
        popElExpression("visitElExprForAll(1): POP scoper")

        // Set the function call argument - the call agent - up, with the elExpr.
        // To do that, we visit the elExpr first, and take it off the stack
        visitChildren (ctx.elExpression())
        val argsTupleList =  mutableListOf<ElTupleItem>()
        argsTupleList.add(0, ElTupleItem(elExpression.peek()))
        funcCall.agent.closedArgs = ElTuple(argsTupleList)

        popElExpression("visitElExprForAll(2): POP for_all expr arg")

        // Now we put the for_all function call (scoped by the elValueGenerator, and with its argument)
        // on the stack - it is the final object
        pushElExpression(funcCall, "visitElExprForAll(3): PUSH for_all func call for ${funcCall.name}")

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElExprForAll(4): EXIT - built ${elExpression.peek()}" }
    }

    /**
     * Parsed form:
     *
     *     SYM_THERE_EXISTS elVariableId ':' elValueGenerator '¦' elExpr
     *
     * We convert this to a BMM structure for:
     *
     *     elValueGenerator.there_exists (agent elExpr)
     */
    override fun visitElExprThereExists(ctx: BmmlParser.ElExprThereExistsContext) {
        // first, create the function call object
        val funcCall = ElFunctionCall(ElDefinitions.SYM_THERE_EXISTS_TEXT, ElFunctionAgent(ElDefinitions.SYM_THERE_EXISTS_TEXT))

        // visit the valueGenerator, this will leave an ElExpression on the stack, which we take
        visitChildren (ctx.elValueGenerator())
        check (elExpression.peek() is ElValueGenerator)
        funcCall.scoper = (elExpression.peek() as ElValueGenerator)

        popElExpression("visitElExprThereExists(1): POP scoper")

        // Set the function call argument - the call agent - up, with the elExpr.
        // To do that, we visit the elExpr first, and take it off the stack
        visitChildren (ctx.elExpression())
        val argsTupleList =  mutableListOf<ElTupleItem>()
        argsTupleList.add(0, ElTupleItem(elExpression.peek()))
        funcCall.agent.closedArgs = ElTuple(argsTupleList)

        popElExpression("visitElExprThereExists(2): POP there_exists expr arg")

        // Now we put the there_exists function call (scoped by the elValueGenerator, and with its argument)
        // on the stack - it is the final object
        pushElExpression(funcCall, "visitElExprThereExists(3): PUSH there_exists func call for ${funcCall.name}" )

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElExprThereExists(4): EXIT - built ${elExpression.peek()}" }
    }

    override fun visitElComparisonBinop(ctx: BmmlParser.ElComparisonBinopContext) { }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElArithmeticValue(ctx: BmmlParser.ElArithmeticValueContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElTuple(ctx: BmmlParser.ElTupleContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElSimpleTerminal(ctx: BmmlParser.ElSimpleTerminalContext) {
        visitChildren(ctx)
    }

    /**
     * This will leave a new ElExpression on the elExpression stack.
     */
    override fun visitElValueGenerator(ctx: BmmlParser.ElValueGeneratorContext) {
        if (ctx.SYM_SELF() != null) {
            pushElExpression(ElReadonlyVariableRef(SYM_SELF), "visitElValueGenerator: PUSH Self")
        }
        else
            visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElBareRef(ctx: BmmlParser.ElBareRefContext) {
        visitChildren(ctx)
    }

    /**
     * This will leave a new ElExpression on the elExpression stack.
     */
    override fun visitElInstantiableRef(ctx: BmmlParser.ElInstantiableRefContext) {
        //
        // Here we have to work out what kind of reference we have. If we are in a class invariant,
        // there are no variables like Result or local variables only class properties or func calls;
        // If we are in a pre- or post-condition or statement, it can be any of
        //   Result -> ElWritableVariableRef
        //   Self -> ElReadonlyVariableRef (taken care of already in visitElValueGenerator)
        //   Param -> ElReadonlyVariableRef - check by looking up param list of routine
        //   Property -> ElPropertyRef - check by looking up property list in class
        //   Local var -> ElWritableVariableRef - if nothing else matches
        //
        var newExpr: ElExpression = ElLiteral(BmmIntegerValue("0"))
        if (bmmInvariantTaggedExpression != null) {
            newExpr = ElPropertyRef(ctx.elVariableId()!!.text)
        } else {
            check (bmmRoutine != null)
            when {
                ctx.SYM_RESULT() != null-> newExpr = ElWritableVariableRef(SYM_RESULT)
                ctx.elBoundVariableId() != null-> newExpr = ElWritableVariableRef(ctx.elBoundVariableId()!!.text)
                ctx.elVariableId() != null-> when {
                    bmmRoutine!!.parameters.containsKey(ctx.elVariableId()!!.text) -> newExpr = ElReadonlyVariableRef(ctx.elVariableId()!!.text)
                    bmmRoutine!!.locals.containsKey(ctx.elVariableId()!!.text) -> newExpr = ElWritableVariableRef(ctx.elVariableId()!!.text)
                    else -> newExpr = ElPropertyRef(ctx.elVariableId()!!.text)
                }
            }
        }
        pushElExpression (newExpr, "visitElInstantiableRef: PUSH $newExpr")
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElScopedFeatureRef(ctx: BmmlParser.ElScopedFeatureRefContext) {
        // after visiting children here, we should have any scopers on the ElExpression stack, and
        // potentially a BmmType, if that was present - these will all be under the root BareRef!
        visitChildren(ctx)

        // so first we take off the root bareRef
        check (elExpression.peek() is ElFeatureRef)
        val rootBareRef: ElFeatureRef = elExpression.peek() as ElFeatureRef
        popElExpression("visitElScopedFeatureRef: POP root bareRef")

        // then scoop up the scopers, then we put the scoped expr back on the stack
        val scoperList = mutableListOf<ElValueGenerator>()
        for (i in 1..ctx.elScoper().elBareRef().size) {
            val elExpr = elExpression.peek()
            check (elExpr is ElValueGenerator)
            scoperList.add(elExpr)
            popElExpression("visitElScopedFeatureRef: POP scoper")
        }

        // Now add this scoper chain to the root Expr
        var csr: ElValueGenerator = rootBareRef
        scoperList.forEach { it ->
            check (csr is ElFeatureRef)
                csr.scoper = it
            csr = it
        }

        // there could be a leading class name, e.g. a ref like StatisticalCalc.stdDev()
        if (ctx.elScoper().typeId() != null) {
            check (csr is ElFeatureRef)
            csr.scoper = ElTypeRef(bmmType.peek().typeName, bmmType.peek())
            
            popBmmType("visitElScopedFeatureRef(2): POP BmmType ${bmmType.peek()}")
        }

        // Now we put the scoped expr back on the stack
        pushElExpression (rootBareRef,
            "visitElInstantiableRef: PUSH scoped expr back $rootBareRef")
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElScoper(ctx: BmmlParser.ElScoperContext) {
        visitChildren(ctx)
    }

    /**
     * TODO
     */
    override fun visitElBoundVariableId(ctx: BmmlParser.ElBoundVariableIdContext) {
        visitChildren(ctx)
    }

    /**
     * TODO
     */
    override fun visitElVariableId(ctx: BmmlParser.ElVariableIdContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElConstantId(ctx: BmmlParser.ElConstantIdContext) {
            pushElExpression(ElStaticRef(ctx.UC_ID().text),
                "visitElValueGenerator: PUSH ${ctx.UC_ID().text}")
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElFunctionCall(ctx: BmmlParser.ElFunctionCallContext) {
        val funcCall = ElFunctionCall(ctx.elLcId().text, ElFunctionAgent(ctx.elLcId().text))
        pushElExpression(funcCall,
            "visitElFunctionCall: PUSH blank func call for ${ctx.text}")

        // after visiting the children, all the arguments expressions will be on the stack, in reverse order
        visitChildren(ctx)

        // gather the arguments into the call object
        val argsListCtx = ctx.elArgsList()
        if (argsListCtx != null) {
            val argsTupleList =  mutableListOf<ElTupleItem>()
            argsListCtx.elExpression().forEach { exp ->
                Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElFunctionCall: ARG expr :${exp.text}:" }

                argsTupleList.add(0, ElTupleItem(elExpression.peek()))
                popElExpression("visitElFunctionCall: POP arg")
            }
            funcCall.agent.closedArgs = ElTuple(argsTupleList)
        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmProcedureCall(ctx: BmmlParser.BmmProcedureCallContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElArgsList(ctx: BmmlParser.ElArgsListContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlDecisionTable(ctx: BmmlParser.DlDecisionTableContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlCaseTable(ctx: BmmlParser.DlCaseTableContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlConditionTable(ctx: BmmlParser.DlConditionTableContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlConditionBranch(ctx: BmmlParser.DlConditionBranchContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlConditionDefaultBranch(ctx: BmmlParser.DlConditionDefaultBranchContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlGeneralCaseTable(ctx: BmmlParser.DlGeneralCaseTableContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlGeneralCaseBranch(ctx: BmmlParser.DlGeneralCaseBranchContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlGeneralCaseDefaultBranch(ctx: BmmlParser.DlGeneralCaseDefaultBranchContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlSimpleCaseTable(ctx: BmmlParser.DlSimpleCaseTableContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlSimpleCaseBranch(ctx: BmmlParser.DlSimpleCaseBranchContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDlSimpleCaseDefaultBranch(ctx: BmmlParser.DlSimpleCaseDefaultBranchContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCComplexObject(ctx: BmmlParser.CComplexObjectContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitNodeId(ctx: BmmlParser.NodeIdContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitNodeIdCode(ctx: BmmlParser.NodeIdCodeContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCAttributes(ctx: BmmlParser.CAttributesContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCAttribute(ctx: BmmlParser.CAttributeContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCAttributeDef(ctx: BmmlParser.CAttributeDefContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCRegularObjectOrdered(ctx: BmmlParser.CRegularObjectOrderedContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitSiblingOrder(ctx: BmmlParser.SiblingOrderContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCRegularObject(ctx: BmmlParser.CRegularObjectContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCArchetypeRoot(ctx: BmmlParser.CArchetypeRootContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCComplexObjectProxy(ctx: BmmlParser.CComplexObjectProxyContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCRegularPrimitiveObject(ctx: BmmlParser.CRegularPrimitiveObjectContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitArchetypeSlot(ctx: BmmlParser.ArchetypeSlotContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCIncludes(ctx: BmmlParser.CIncludesContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCExcludes(ctx: BmmlParser.CExcludesContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitArchetypeIdConstraint(ctx: BmmlParser.ArchetypeIdConstraintContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCAttributeTuple(ctx: BmmlParser.CAttributeTupleContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCAttributeTupleAttrs(ctx: BmmlParser.CAttributeTupleAttrsContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCPrimitiveTuples(ctx: BmmlParser.CPrimitiveTuplesContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCPrimitiveTuple(ctx: BmmlParser.CPrimitiveTupleContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCExistence(ctx: BmmlParser.CExistenceContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitExistence(ctx: BmmlParser.ExistenceContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCCardinality(ctx: BmmlParser.CCardinalityContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCardinality(ctx: BmmlParser.CardinalityContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCOccurrences(ctx: BmmlParser.COccurrencesContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitMultiplicity(ctx: BmmlParser.MultiplicityContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitMultiplicityMod(ctx: BmmlParser.MultiplicityModContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitOrderingMod(ctx: BmmlParser.OrderingModContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitUniqueMod(ctx: BmmlParser.UniqueModContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitRmTypeId(ctx: BmmlParser.RmTypeIdContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitRmAttributeId(ctx: BmmlParser.RmAttributeIdContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitPrimitiveObject(ctx: BmmlParser.PrimitiveObjectContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitPrimitiveValue(ctx: BmmlParser.PrimitiveValueContext) {
        visitChildren(ctx)
    }

    /**
     * Process the list from the rule; primitiveValues contains the actual values
     *      primitiveList: '(' primitiveValues? ')' ;
     */
    override fun visitPrimitiveList(ctx: BmmlParser.PrimitiveListContext) {
        // the following will populate primitiveValues if the list is not empty
        visitChildren(ctx)

        val newList = BmmContainerValue(ctx.text)
        primitiveValues.forEach { it ->
            newList.addItem(it)
        }
        pushElExpression(ElLiteral(newList), "visitPrimitiveList: PUSH ${newList}")
    }
    override fun visitPrimitiveArray(ctx: BmmlParser.PrimitiveArrayContext) {
        visitChildren(ctx)
        val newList = BmmContainerValue(ctx.text)
        primitiveValues.forEach { it ->
            newList.addItem(it)
        }
        pushElExpression(ElLiteral(newList), "visitPrimitiveArray: PUSH ${newList}")

    }
    override fun visitPrimitiveSet(ctx: BmmlParser.PrimitiveSetContext) {
        visitChildren(ctx)
        val newList = BmmContainerValue(ctx.text)
        primitiveValues.forEach { it ->
            newList.addItem(it)
        }
        pushElExpression(ElLiteral(newList), "visitPrimitiveSet: PUSH ${newList}")
    }

    /**
     * The following processes the AST for the rules:
     *
     *      primitiveMap: '{' primitiveMapEntry ( ',' primitiveMapEntry )* '}' ;
     *
     *      primitiveMapEntry: primitiveMapKey ':' primitiveObject ;
     *
     *      primitiveMapKey: stringValue | integerValue | realValue ;
     *
     */
    override fun visitPrimitiveMap(ctx: BmmlParser.PrimitiveMapContext) {
        // the following will result in all entries of the map being on the stack,
        // last one on top (i.e. reverse order).
        visitChildren(ctx)

        // now iterate through the primitiveMapEntries
        val mapEntries = mutableListOf<Pair<ElTupleItem, ElTupleItem>>()
        for (i in 1..ctx.primitiveMapEntry().size) {
            val elExpr = elExpression.peek()
            if (elExpr is ElTuple) {
                // add entries at front, since on the stack it's reverse order
                mapEntries.add(0, Pair(elExpr.items[0], elExpr.items[1]))
                popElExpression("visitPrimitiveMap: POP map entry tuple")
            }
            else
                reportError (ctx, "item on Expression stack should be an ElTuple containing a key, value pair for a map")
        }

        // create a Bmm Map literal
        val newMap = BmmIndexedContainerValue(ctx.text)

        // now convert the tuples list to map entries
        mapEntries.forEach { mapEntry ->
            val keyLiteral = mapEntry.first.item
            val valLiteral = mapEntry.second.item
            if (keyLiteral is ElLiteral && valLiteral is ElLiteral) {
                if (keyLiteral.value is BmmPrimitiveValue)
                    newMap.addItem(keyLiteral.value as BmmPrimitiveValue, valLiteral.value)
                else
                    reportError (ctx,
                        "In ${bmmClassBuildCtx.bmmClass.name}, map tuple items are not of types {BmmPrimitiveValue, BmmLiteralValue}"
                    )
            }
        }

        // now put the map object on the stack
        pushElExpression (ElLiteral(newMap),
            "visitPrimitiveMap: PUSH ElLiteral containing BmmIndexedContainerValue (map) ${ctx.text}")
    }

    override fun visitPrimitiveMapEntry(ctx: BmmlParser.PrimitiveMapEntryContext) {
        // the following will result in a key & a value on the stack
        visitChildren(ctx)

        // Here we make a new entry in the map
        val mapEntryTuple =  mutableListOf<ElTupleItem>()

        // add the value
        val elTupleItem = ElTupleItem(elExpression.peek())
        mapEntryTuple.add(elTupleItem)
        popElExpression("visitPrimitiveMapEntry: POP Map entry value")

        // insert the key first
        val elTupleKey = ElTupleItem(elExpression.peek())
        mapEntryTuple.add(0, elTupleKey)
        popElExpression("visitPrimitiveMapEntry: POP Map entry key")

        // now put the key/value pair tuple on the stack
        pushElExpression (ElTuple(mapEntryTuple),
            "visitPrimitiveMapEntry: PUSH ElTuple (map entry key/val pair) ${ctx.text}")
    }

    /**
     * use the default behaviour here to get a key on the stack
     */
    override fun visitPrimitiveMapKey(ctx: BmmlParser.PrimitiveMapKeyContext) {
        visitChildren(ctx)
    }

    /**
     * Pick up items in a List etc, from sub-rules of the form:
     *     stringValue ( ',' stringValue )*
     *
     * Note however, the form of this rule is:
     *
     *    primitiveValues :
     *       stringValues
     *     | integerValues
     *     | realValues
     *     | booleanValues
     *     | characterValues
     *     | termCodeListValue
     *     | dateValues
     *     | timeValues
     *     | dateTimeValues
     *     | durationValues
     *     ;
     *
     * So the 'children' are not the list members, but the parser alternatives.
     * So unfortunately, we have to handle each typed list individually.
     *
     * Note also that for an empty List, Set set, this will not be visited.
     */
    override fun visitPrimitiveValues(ctx: BmmlParser.PrimitiveValuesContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitPrimitiveInterval(ctx: BmmlParser.PrimitiveIntervalContext) {
        visitChildren(ctx)
    }

    override fun visitStringValue(ctx: BmmlParser.StringValueContext) {
        val str = ctx.text
        var newVal = BmmStringValue("")
        if (ctx.STRING_LIT() != null)
            newVal = BmmStringValue(ctx.text.substring(3, ctx.text.length - 3), true)
        else
            newVal = BmmStringValue(ctx.text.substring(1, ctx.text.length - 1))

        pushElExpression(ElLiteral(newVal),
            "visitStringValue: PUSH string ${ctx.text}")
    }

    /**
     * Process AST of
     *     stringValue ( ',' stringValue )*
     * and create a List<BmmLiteralValue> in primitiveValues
     */
    override fun visitStringValues(ctx: BmmlParser.StringValuesContext) {
        // the following will put a bunch of ElLiteral objects on the stack; if there is
        // nothing, the object will be empty
        visitChildren(ctx)

        primitiveValues.clear()
        for (i in 1..ctx.stringValue().size) {
            val elExpr = elExpression.peek()
            if (elExpr is ElLiteral && elExpr.value is BmmStringValue) {
                primitiveValues.add(elExpr.value as BmmPrimitiveValue)
                popElExpression("visitStringValues: POP item")
            }
            else
                reportError (ctx, "item on Expression stack should be an ElLiteral item in a list")
        }
    }

    override fun visitIntegerValue(ctx: BmmlParser.IntegerValueContext) {
        pushElExpression(ElLiteral(BmmIntegerValue(ctx.text)),
            "visitIntegerValue: PUSH integer ${ctx.text}")
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitIntegerValues(ctx: BmmlParser.IntegerValuesContext) {
        // the following will put a bunch of ElLiteral objects on the stack; if there is
        // nothing, the object will be empty
        visitChildren(ctx)

        primitiveValues.clear()
        for (i in 1..ctx.integerValue().size) {
            val elExpr = elExpression.peek()
            if (elExpr is ElLiteral && elExpr.value is BmmIntegerValue) {
                primitiveValues.add(elExpr.value as BmmPrimitiveValue)
                popElExpression("visitIntegerValues: POP item")
            }
            else
                reportError (ctx, "item on Expression stack should be an ElLiteral item in a list")
        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitIntegerInterval(ctx: BmmlParser.IntegerIntervalContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitIntegerIntervalRange(ctx: BmmlParser.IntegerIntervalRangeContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitIntegerIntervals(ctx: BmmlParser.IntegerIntervalsContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitRealValue(ctx: BmmlParser.RealValueContext) {
        pushElExpression(ElLiteral(BmmDecimalValue(ctx.text)),
            "visitRealValue: PUSH decimal ${ctx.text}")
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitRealValues(ctx: BmmlParser.RealValuesContext) {
        visitChildren(ctx)

        primitiveValues.clear()
        for (i in 1..ctx.realValue().size) {
            val elExpr = elExpression.peek()
            if (elExpr is ElLiteral && elExpr.value is BmmDecimalValue) {
                primitiveValues.add(elExpr.value as BmmPrimitiveValue)
                popElExpression("visitRealValues: POP item")
            }
            else
                reportError (ctx, "item on Expression stack should be an ElLiteral item in a list")
        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitRealInterval(ctx: BmmlParser.RealIntervalContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitRealIntervalRange(ctx: BmmlParser.RealIntervalRangeContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitRealIntervals(ctx: BmmlParser.RealIntervalsContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBooleanValue(ctx: BmmlParser.BooleanValueContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBooleanValues(ctx: BmmlParser.BooleanValuesContext) {
        visitChildren(ctx)

        primitiveValues.clear()
        for (i in 1..ctx.booleanValue().size) {
            val elExpr = elExpression.peek()
            if (elExpr is ElLiteral && elExpr.value is BmmBooleanValue) {
                primitiveValues.add(elExpr.value as BmmPrimitiveValue)
                popElExpression("visitBooleanValues: POP item")
            }
            else
                reportError (ctx, "item on Expression stack should be an ElLiteral item in a list")
        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCharacterValue(ctx: BmmlParser.CharacterValueContext) {
        pushElExpression(ElLiteral(BmmCharacterValue(ctx.text)),
            "visitCharacterValue: PUSH character ${ctx.text}")
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCharacterValues(ctx: BmmlParser.CharacterValuesContext) {
        visitChildren(ctx)

        primitiveValues.clear()
        for (i in 1..ctx.characterValue().size) {
            val elExpr = elExpression.peek()
            if (elExpr is ElLiteral && elExpr.value is BmmCharacterValue) {
                primitiveValues.add(elExpr.value as BmmPrimitiveValue)
                popElExpression("visitCharacterValues: POP item")
            }
            else
                reportError (ctx, "item on Expression stack should be an ElLiteral item in a list")
        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateValue(ctx: BmmlParser.DateValueContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateValues(ctx: BmmlParser.DateValuesContext) {
        visitChildren(ctx)

//        primitiveValues.clear()
//        for (i in 1..ctx.dateValue().size) {
//            val elExpr = elExpression.peek()
//            if (elExpr is ElLiteral && elExpr.value is BmmDateValue) {
//                primitiveValues.add(elExpr.value as BmmPrimitiveValue)
//                popElExpression("visitDateValues: POP item")
//            }
//            else
//                reportError("item on Expression stack should be an ElLiteral item in a list")
//        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateInterval(ctx: BmmlParser.DateIntervalContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateIntervalRange(ctx: BmmlParser.DateIntervalRangeContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateIntervals(ctx: BmmlParser.DateIntervalsContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTimeValue(ctx: BmmlParser.TimeValueContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTimeValues(ctx: BmmlParser.TimeValuesContext) {
        visitChildren(ctx)

        primitiveValues.clear()
//        for (i in 1..ctx.timeValue().size) {
//            val elExpr = elExpression.peek()
//            if (elExpr is ElLiteral && elExpr.value is BmmTimeValue) {
//                primitiveValues.add(elExpr.value as BmmPrimitiveValue)
//                popElExpression("visitTimeValues: POP item")
//            }
//            else
//                reportError("item on Expression stack should be an ElLiteral item in a list")
//        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTimeInterval(ctx: BmmlParser.TimeIntervalContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTimeIntervalRange(ctx: BmmlParser.TimeIntervalRangeContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTimeIntervals(ctx: BmmlParser.TimeIntervalsContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateTimeValue(ctx: BmmlParser.DateTimeValueContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateTimeValues(ctx: BmmlParser.DateTimeValuesContext) {
        visitChildren(ctx)

        primitiveValues.clear()
//        for (i in 1..ctx.dateTimeValue().size) {
//            val elExpr = elExpression.peek()
//            if (elExpr is ElLiteral && elExpr.value is BmmDateTimeValue) {
//                primitiveValues.add(elExpr.value as BmmPrimitiveValue)
//                popElExpression("visitDateTimeValues: POP item")
//            }
//            else
//                reportError("item on Expression stack should be an ElLiteral item in a list")
//        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateTimeInterval(ctx: BmmlParser.DateTimeIntervalContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateTimeIntervalRange(ctx: BmmlParser.DateTimeIntervalRangeContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateTimeIntervals(ctx: BmmlParser.DateTimeIntervalsContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDurationValue(ctx: BmmlParser.DurationValueContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDurationValues(ctx: BmmlParser.DurationValuesContext) {
        visitChildren(ctx)

        primitiveValues.clear()
//        for (i in 1..ctx.durationValue().size) {
//            val elExpr = elExpression.peek()
//            if (elExpr is ElLiteral && elExpr.value is BmmDurationValue) {
//                primitiveValues.add(elExpr.value as BmmPrimitiveValue)
//                popElExpression("visitDurationValues: POP item")
//            }
//            else
//                reportError("item on Expression stack should be an ElLiteral item in a list")
//        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDurationInterval(ctx: BmmlParser.DurationIntervalContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDurationIntervalRange(ctx: BmmlParser.DurationIntervalRangeContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDurationIntervals(ctx: BmmlParser.DurationIntervalsContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTermCodeValue(ctx: BmmlParser.TermCodeValueContext) {
        visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTermCodeListValue(ctx: BmmlParser.TermCodeListValueContext) {
        visitChildren(ctx)
    }

    
    private lateinit var bmmClassBuildCtx: BmmClassBuildContext
    private lateinit var bmmEnumBuildCtx: BmmEnumerationBuildContext

    private lateinit var featGroupName: String

    private var bmmRoutine: BmmRoutine? = null
    private val bmmFunction: BmmFunction
        get() = bmmRoutine as BmmFunction

    private val bmmProcedure: BmmProcedure
        get() = bmmRoutine as BmmProcedure

    private var buildingPrecond: Boolean = true
    private var bmmRoutineTaggedExpr: BmmTaggedExpression? = null
    private var bmmInvariantTaggedExpression: BmmTaggedExpression? = null

    private var primitiveValues: MutableList<BmmPrimitiveValue> = mutableListOf()

    private var abstractFlag: Boolean = false

    // use a stack for type because it is recursive within generic types
    private val bmmType: Stack<BmmType> = Stack<BmmType>()
    private val bmmRoutineType: Stack<BmmRoutineType> = Stack<BmmRoutineType>()

    var inNestedContainer: Boolean = false

    private lateinit var bmmAnyType: BmmSimpleType

    private val elExpression: Stack<ElExpression> = Stack<ElExpression>()

    /**
     * pre-built set of BmmClass & BmmEnumeration, from first pass
     */
    private val bmmModelBuildContext: BmmModelBuildContext = bmmModelBuildContext

    private fun isIndexedContainerType (typeId: BmmlParser.TypeIdContext): Boolean {
        val genTypeId = typeId.genericTypeId()
        return genTypeId != null &&
            genTypeId.simpleTypeName().text.equals(BmmBuiltins.BUILTIN_MAP_TYPE_NAME)
    }

    private fun isContainerType (typeId: BmmlParser.TypeIdContext): Boolean {
        val genTypeId = typeId.genericTypeId()
        return genTypeId != null &&
            BmmBuiltins.builtinContainerTypes.contains(genTypeId.simpleTypeName().text)
    }

    override fun defaultResult() { }

    private var bmmTypeStackDebugIndent: Int = 0
    private var elExpressionStackDebugIndent: Int = 0

    private fun pushBmmType (aType: BmmType, msg: String) {
        bmmType.push(aType)
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + msg }
        bmmTypeStackDebugIndent += 1
    }
    
    private fun popBmmType(msg: String) {
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + msg }
        bmmTypeStackDebugIndent -= 1
        bmmType.pop()
    }
    
    private fun popElExpression (msg: String) {
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "${msg}: ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()
    }
    
    private fun pushElExpression (expr: ElExpression, msg: String) {
        elExpression.push (expr)
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + msg }
        elExpressionStackDebugIndent += 1
    }
    
    /**
     * Source line on which [ctx] starts, or 0 if unknown.
     */
    private fun sourceLine(ctx: ParserRuleContext): Int = ctx.start?.line ?: 0

    fun reportError (ctx: ParserRuleContext, msg: String) {
        val line: Int = if (ctx.start != null) ctx.start!!.line else -1
        bmmModelBuildContext.errorReporter.reportError(bmmClassBuildCtx.bmmClass, line, msg)
    }

    fun reportWarning (ctx: ParserRuleContext, msg: String) {
        val line: Int = if (ctx.start != null) ctx.start!!.line else -1
        bmmModelBuildContext.errorReporter.reportWarning(bmmClassBuildCtx.bmmClass, line, msg)
    }
}