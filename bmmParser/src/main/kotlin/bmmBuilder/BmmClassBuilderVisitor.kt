// Generated from /home/thomas/Splash/splashform/bmm-tools/bmmParser/src/main/antlr/BmmlParser.g4 by ANTLR 4.13.1
package bmmBuilder

import bmmModel.BasicDefinitions
import definitions.BmmBuiltins
import bmmModel.feature.BmmConstant
import bmmModel.feature.BmmContainerProperty
import bmmModel.feature.BmmFunction
import bmmModel.feature.BmmIndexedContainerProperty
import bmmModel.feature.BmmOperator
import bmmModel.feature.BmmParameter
import bmmModel.feature.BmmProcedure
import bmmModel.feature.BmmProperty
import bmmModel.feature.BmmRoutine
import bmmModel.feature.BmmTaggedExpression
import bmmModel.feature.BmmSingleton
import bmmModel.feature.BmmUnitaryProperty
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumerationInteger
import bmmModel.metaClass.BmmEnumerationString
import bmmModel.metaClass.BmmGenericClass
import bmmModel.metaClass.BmmSimpleClass
import bmmModel.metaClass.BmmValueSetSpec
import bmmModel.metaType.BmmFunctionType
import bmmModel.metaType.BmmProcedureType
import bmmModel.metaType.BmmRoutineType
import bmmModel.type.BmmContainerType
import bmmModel.type.BmmEffectiveType
import bmmModel.type.BmmGenericType
import bmmModel.type.BmmIndexedContainerType
import bmmModel.type.BmmModelType
import bmmModel.type.BmmParameterType
import bmmModel.type.BmmSimpleType
import bmmModel.type.BmmType
import bmmModel.type.BmmUnitaryType
import bmmModel.value.BmmBooleanValue
import bmmModel.value.BmmCharacterValue
import bmmModel.value.BmmDecimalValue
import bmmModel.value.BmmIntegerValue
import bmmModel.value.BmmStringValue
import definitions.ElDefinitions
import definitions.ElDefinitions.SYM_RESULT
import definitions.ElDefinitions.SYM_SELF
import elModel.ElFeatureRef
import elModel.ElFunctionCall
import elModel.ElPropertyRef
import elModel.ElStaticRef
import elModel.agent.ElFunctionAgent
import elModel.expression.ElBinaryOperator
import elModel.expression.ElExpression
import elModel.expression.ElLiteral
import elModel.expression.ElOperator
import elModel.expression.ElTuple
import elModel.expression.ElTupleItem
import elModel.expression.ElUnaryOperator
import elModel.expression.ElValueGenerator
import elModel.reference.ElReadonlyVariableRef
import elModel.reference.ElTypeRef
import elModel.reference.ElWritableVariableRef
import org.splashform.bmmBuilder.BmmClassBuildContext
import org.splashform.bmmBuilder.BmmEnumerationBuildContext
import org.splashform.bmmBuilder.BmmModelBuildContext
import org.splashform.bmmParser.generated.BmmlParser
import org.splashform.bmmParser.generated.BmmlParserBaseVisitor
import org.splashform.bmmParser.generated.BmmlParserVisitor
import org.splashform.util.BmmBuilderException
import org.splashform.utils.Logger
import java.util.Stack
import kotlin.collections.contains

/**
 * This class is an implementation of [BmmlParserVisitor], that is used to build BmmClass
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
        bmmClassBuildCtx  = bmmModelBuildContext.bmmClassAstContext(ctx.classNameDecl().simpleTypeName().text)!!
        if (bmmModelBuildContext.bmmTypes.containsKey(BasicDefinitions.ANY_TYPE_NAME)) {
            val anyType: BmmType = bmmModelBuildContext.bmmTypes[BasicDefinitions.ANY_TYPE_NAME]!!
            if (anyType !is BmmSimpleType)
                throw BmmBuilderException(
                    "Found ${BasicDefinitions.ANY_TYPE_NAME} but is not BmmSimpleType"
                )
            else
                bmmAnyType = anyType
        } else
            throw BmmBuilderException("Could not find ${BasicDefinitions.ANY_TYPE_NAME} type")

        this.visitChildren(ctx)
    }

    override fun visitClassGenParmsDecl(ctx: BmmlParser.ClassGenParmsDeclContext) {
        this.visitChildren(ctx)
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
                if (!bmmClassBuildCtx.bmmClass.hasInheritanceParent((bmmType.peek() as BmmModelType).definingClass.name))
                    bmmClassBuildCtx.bmmClass.addInheritanceParent(bmmType.peek() as BmmModelType)
                else
                    throw BmmBuilderException(
                        "Error: adding type ${(bmmType.peek() as BmmModelType).definingClass.name} as ancestor of ${bmmClassBuildCtx.bmmClass.name} will create a cycle"
                    )
            } else
                throw BmmBuilderException("Error: could not create type for inherited type ${inhTypeIdCtx.text}")

            Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitBmmClassInheritDecl(1): POP" }
            bmmTypeStackDebugIndent -= 1

            bmmType.pop()

        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmEnumDecl(ctx: BmmlParser.BmmEnumDeclContext) {
        bmmEnumBuildCtx = bmmModelBuildContext.bmmEnumAstContext(ctx.classNameDecl().simpleTypeName().text)!!
        this.visitChildren(ctx)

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
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmEnumValueDecl(ctx: BmmlParser.BmmEnumValueDeclContext) {
        this.visitChildren(ctx)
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
            BmmStringValue(ctx.STRING().text),
            bmmEnumBuildCtx.featureDoc[featureName]!!)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmFeatureGroup(ctx: BmmlParser.BmmFeatureGroupContext) {
        featGroupName = ctx.bmmFeatureGroupDecl().STRING().text.removePrefix("\"").removeSuffix("\"")
        bmmClassBuildCtx.bmmClass.addFeatureGroup(featGroupName)
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmFeatureGroupDecl(ctx: BmmlParser.BmmFeatureGroupDeclContext) {}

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

        // visit the type, which will generate its structural form
        this.visitChildren(ctx)

        bmmClassBuildCtx.bmmClass.addFeature(featGroupName, BmmConstant(
            featureName, bmmClassBuildCtx.featureDoc[featureName]!!, bmmType.peek())
        )
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmSingletonDecl(ctx: BmmlParser.BmmSingletonDeclContext) {
        val featureName = ctx.bmmStaticId().text

        // Create type in bmmType
        this.visitChildren(ctx)
        bmmClassBuildCtx.bmmClass.addFeature(featGroupName, BmmSingleton(
            featureName,
            bmmClassBuildCtx.featureDoc[featureName]!!,
            bmmType.peek())
        )
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmPropertyDecl(ctx: BmmlParser.BmmPropertyDeclContext) {
        val featureName = ctx.bmmFeatureName().text
        // Create type in bmmType stack
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitBmmPropertyDecl: ENTER $featureName" }

        this.visitChildren(ctx)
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

        // If the property represents a reference, set the appropriate flag
        if (ctx.SYM_REF() != null)
            (bmmClassBuildCtx.bmmClass.featureWithName(featureName) as BmmProperty).isReference = true

        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitBmmPropertyDecl(1): POP" }
        bmmTypeStackDebugIndent -= 1
        bmmType.pop()

    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmRoutineDecl(ctx: BmmlParser.BmmRoutineDeclContext) {
        abstractFlag = ctx.SYM_ABSTRACT() != null
        this.visitChildren(ctx)
        bmmRoutine = null
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmProcedureDecl(ctx: BmmlParser.BmmProcedureDeclContext) {
        val procName = ctx.bmmFeatureName().text

        // create the proc def
        bmmRoutine = BmmProcedure(procName, bmmClassBuildCtx.featureDoc[procName]!!, abstractFlag)

        // gather parameters
        this.visitChildren(ctx)

        bmmClassBuildCtx.bmmClass.addFeature(featGroupName, bmmProcedure)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmFunctionDecl(ctx: BmmlParser.BmmFunctionDeclContext) {
        val funcName = ctx.bmmFeatureName().text
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitBmmFunctionDecl: ENTER" }

        // Creates type in bmmType
        visitTypeId(ctx.typeId())
        bmmRoutine = BmmFunction(
            funcName, bmmClassBuildCtx.featureDoc[funcName]!!, bmmType.peek(), abstractFlag)
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitBmmFunctionDecl(1): POP" }
        bmmTypeStackDebugIndent -= 1
        bmmType.pop()

        if (ctx.bmmParamsDecl() != null)
            visitBmmParamsDecl(ctx.bmmParamsDecl()!!)

        if (ctx.bmmAliasBlock() != null)
            visitBmmAliasBlock(ctx.bmmAliasBlock()!!)

        bmmClassBuildCtx.bmmClass.addFeature(featGroupName, bmmFunction)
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
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitBmmParamDecl: ENTER" }

        this.visitChildren(ctx)
        bmmRoutine!!.addParameter(BmmParameter(ctx.bmmVarId().text, bmmType.peek()))
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitBmmParamDecl(1): POP" }
        bmmTypeStackDebugIndent -= 1
        bmmType.pop()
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

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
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

        this.visitChildren(ctx)

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmPrecondBlock: EXIT" }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmPostcondBlock(ctx: BmmlParser.BmmPostcondBlockContext) {
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmPostcondBlock: ENTER ${ctx.text}" }

        buildingPrecond = false

        this.visitChildren(ctx)

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmPostcondBlock: EXIT" }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmStatementBlock(ctx: BmmlParser.BmmStatementBlockContext) {
        this.visitChildren(ctx)
    }

    override fun visitFunctionalTypeId(ctx: BmmlParser.FunctionalTypeIdContext) {
        if (ctx.functionalResultTypeId().text == BasicDefinitions.UNIT_TYPE_NAME)
            bmmRoutineType.push(BmmProcedureType())
        else
            bmmRoutineType.push(BmmFunctionType(BmmBuiltins.anyType))

        this.visitChildren(ctx)

        // grab the built functional type, put it on the main type stack, and pop off the
        // functional type stack
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitFunctionalTypeId(1): PUSH" }
        bmmTypeStackDebugIndent += 1
        bmmType.push(bmmRoutineType.peek())

        bmmRoutineType.pop()
    }

    override fun visitFunctionalParamTypeId(ctx: BmmlParser.FunctionalParamTypeIdContext) {
        // get one param type
        this.visitChildren(ctx)
        bmmRoutineType.peek().addArgumentType(bmmType.peek())

        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitFunctionalParamTypeId(1): POP" }
        bmmTypeStackDebugIndent -= 1
        bmmType.pop()
    }

    override fun visitFunctionalResultTypeId(ctx: BmmlParser.FunctionalResultTypeIdContext) {
        // if it's a function, get result type
        if (bmmRoutineType.peek() is BmmFunctionType) {
            this.visitChildren(ctx)
            (bmmRoutineType.peek() as BmmFunctionType).resultType = bmmType.peek()

            Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitFunctionalResultTypeId(1): POP" }
            bmmTypeStackDebugIndent -= 1
            bmmType.pop()
        }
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
    override fun visitClassGenParmDecl(ctx: BmmlParser.ClassGenParmDeclContext) {
        this.visitChildren(ctx)
        if (bmmClassBuildCtx.bmmClass is BmmGenericClass) {
            val bmmGenClass: BmmGenericClass = bmmClassBuildCtx.bmmClass as BmmGenericClass
            if (ctx.typeId() != null) {
                bmmGenClass.addGenericParameter(
                    BmmParameterType(ctx.simpleTypeName().text,
                        bmmType.peek() as BmmEffectiveType,
                        bmmAnyType))

                Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitClassGenParmDecl(2): POP" }
                bmmTypeStackDebugIndent -= 1
                bmmType.pop()
            } else
                bmmGenClass.addGenericParameter(
                    BmmParameterType(ctx.simpleTypeName().text, bmmAnyType))
        }
        else
            throw BmmBuilderException("Class ${bmmClassBuildCtx.bmmClass.name} should be BmmGenericClass but is not")
    }

    /**
     * TODO
     */
    override fun visitBmmInvariantDecl(ctx: BmmlParser.BmmInvariantDeclContext) {
        this.visitChildren(ctx)
    }

    /**
     * TODO
     */
    override fun visitBmmStatement(ctx: BmmlParser.BmmStatementContext) {
        this.visitChildren(ctx)
    }

    /**
     * TODO
     */
    override fun visitBmmVariableDecl(ctx: BmmlParser.BmmVariableDeclContext) {
        this.visitChildren(ctx)
    }

    /**
     * TODO
     */
    override fun visitBmmAssignment(ctx: BmmlParser.BmmAssignmentContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmRoutineAssertion(ctx: BmmlParser.BmmRoutineAssertionContext) {
        // create a bmmRoutineTaggedExpression object to represent the assertion function
        bmmRoutineTaggedExpr = BmmTaggedExpression(ctx.LC_ID().text)

        this.visitChildren(ctx)

        bmmRoutineTaggedExpr!!.expression = elExpression.peek()

        if (buildingPrecond)
            bmmRoutine!!.addPreCondition(bmmRoutineTaggedExpr!!)
        else
            bmmRoutine!!.addPostCondition(bmmRoutineTaggedExpr!!)

        bmmRoutineTaggedExpr = null

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmRoutineAssertion: POP" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()
    }

    override fun visitBmmClassAssertion(ctx: BmmlParser.BmmClassAssertionContext) {
        // create a bmmInvariantTaggedExpression object to represent the assertion function
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmClassAssertion: ENTER ${ctx.text}" }

        bmmInvariantTaggedExpression = BmmTaggedExpression(ctx.LC_ID().text)

        this.visitChildren(ctx)

        // get the built expression
        bmmInvariantTaggedExpression!!.expression = elExpression.peek()
        bmmClassBuildCtx.bmmClass.addInvariant(bmmInvariantTaggedExpression!!)
        bmmInvariantTaggedExpression = null

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmClassAssertion: POP" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmClassAssertion: EXIT" }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmAssertionStatement(ctx: BmmlParser.BmmAssertionStatementContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTypeId(ctx: BmmlParser.TypeIdContext) {
        bmmTypeStackDebugIndent += 1
        this.visitChildren(ctx)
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
                    throw BmmBuilderException("No class found for type ${simpleTypeName}")

                (bmmClass !is BmmSimpleClass) ->
                    throw BmmBuilderException("Class found for type ${simpleTypeName} should be BmmSimpleClass, or else declaration should be generic")

                else -> {
                    bmmType.push (BmmSimpleType(bmmClass))

                    Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitSimpleTypeId(1): PUSH  ${bmmType.peek().typeName}" }
                    bmmTypeStackDebugIndent += 1

                    bmmModelBuildContext.addType(bmmType.peek())
                }
            }
        } else {
            bmmType.push(BmmParameterType(simpleTypeName))
            Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitSimpleTypeId(2): PUSH  ${bmmType.peek().typeName}" }
            bmmTypeStackDebugIndent += 1
        }

        // process any constraint
        this.visitChildren(ctx)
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
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitGenericTypeId(ctx: BmmlParser.GenericTypeIdContext) {
        val simpleTypeName = ctx.simpleTypeName().text
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitGenericTypeId: ENTER ${ctx.text}" }

        val bmmClass: BmmClass? = bmmModelBuildContext.bmmClass(simpleTypeName)
        if (bmmClass == null)
            throw BmmBuilderException("No class found for type $simpleTypeName in generic type ${ctx.text}")

        when {
            // type is Map<String, Thing>, Map<String, Thing<T>> or similar
            (simpleTypeName.equals(BmmBuiltins.BUILTIN_MAP_TYPE_NAME)) -> {
                when {
                    (bmmClass !is BmmGenericClass) ->
                        throw BmmBuilderException("Class $simpleTypeName should be generic")

                    (ctx.typeId().size != 2) ->
                        throw BmmBuilderException("Class $simpleTypeName should have two parameters")

                    else -> {
                        val indexTypeName = ctx.typeId(0)!!.text
                        val bmmIndexClass: BmmSimpleClass? =
                            bmmModelBuildContext.bmmClass(indexTypeName) as BmmSimpleClass?

                        if (bmmIndexClass != null) {
                            val bmmIndexType = BmmSimpleType(bmmIndexClass)

                            // Construct the item type, which could be anything
                            visitTypeId(ctx.typeId(1)!!)
                            val bmmItemType: BmmUnitaryType = bmmType.peek() as BmmUnitaryType
                            bmmModelBuildContext.addType(bmmItemType)
                            Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitGenericTypeId(2): POP" }
                            bmmTypeStackDebugIndent -= 1
                            bmmType.pop()

                            bmmType.push(BmmIndexedContainerType(bmmItemType, bmmIndexType, bmmClass))
                            Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitGenericTypeId(2): PUSH ${bmmType.peek().typeName}" }
                            bmmTypeStackDebugIndent += 1

                            bmmModelBuildContext.addType(bmmIndexType)
                            bmmModelBuildContext.addType(bmmType.peek())
                        } else
                            throw BmmBuilderException("Index type param $indexTypeName of class Map<> doesn't exist")
                    }
                }
            }

            // type is List<String> or Set<> or Array<>
            (BmmBuiltins.builtinContainerTypes.contains(simpleTypeName)) -> {
                when {
                    (bmmClass !is BmmGenericClass) ->
                        throw BmmBuilderException("Class $simpleTypeName should be generic")

                    (ctx.typeId().size != 1) ->
                        throw BmmBuilderException("Class $simpleTypeName should have one parameter")

                    else -> {
                        visitTypeId(ctx.typeId(0)!!)
                        val itemType: BmmUnitaryType = bmmType.peek() as BmmUnitaryType
                        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitGenericTypeId(3): POP" }
                        bmmTypeStackDebugIndent -= 1
                        bmmType.pop()

                        bmmType.push(BmmContainerType(itemType, bmmClass))
                        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitGenericTypeId(3): PUSH ${bmmType.peek().typeName}" }
                        bmmTypeStackDebugIndent += 1

                        bmmModelBuildContext.addType(bmmType.peek())
                    }
                }
            }

            // it's not a built-in container type - treat as normal generic type
            else -> {
                if (bmmClass is BmmGenericClass) {
                    val genType = BmmGenericType( bmmClass)

                    // now do all the parameters
                    ctx.typeId().forEach { paramTypeId ->
                        visitTypeId(paramTypeId)
                        val parmType = bmmType.peek()

                        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitGenericTypeId(3): POP" }
                        bmmTypeStackDebugIndent -= 1
                        bmmType.pop()
                        if (parmType is BmmUnitaryType)
                            genType.addGenericParameter(parmType)
                        else
                            throw BmmBuilderException("FIXME: class $simpleTypeName has non-Unitary paramater type ${parmType.typeName}")
                    }
                    bmmType.push(genType)
                    Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitGenericTypeId(4): PUSH ${bmmType.peek().typeName}" }
                    bmmTypeStackDebugIndent += 1

                    bmmModelBuildContext.addType(bmmType.peek())
                }
                else
                    throw BmmBuilderException("Class $simpleTypeName should be generic but is not")
            }
        }

    }

    /**
     * Adds expression to elExpression stack.
     */
    override fun visitElExpression(ctx: BmmlParser.ElExpressionContext) {
        this.visitChildren(ctx)
    }

    /**
     * Adds expression to elExpression stack.
     */
    override fun visitElOperatorExpr(ctx: BmmlParser.ElOperatorExprContext) {
        this.visitChildren(ctx)
    }

    /**
     * Adds expression to elExpression stack.
     */
    override fun visitElBooleanExpr(ctx: BmmlParser.ElBooleanExprContext) {
        when {
            // leaf will get processed below, and left on stack
            ctx.elBooleanLeaf() != null -> this.visitChildren(ctx)

            // unary operator, create with a default expression, just the Boolean 'false' value
            ctx.SYM_NOT() != null -> {
                val newElUnop = ElUnaryOperator(BmmOperator(listOf<String>(ctx.SYM_NOT()!!.text)),
                    ElLiteral(BmmBooleanValue(BmmBuiltins.BOOLEAN_FALSE_VALUE)))


                this.visitChildren(ctx)

                newElUnop.operand = elExpression.peek()
                Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElBooleanExpr(1): POP operand ${elExpression.peek()}" }
                elExpressionStackDebugIndent -= 1
                elExpression.pop()

                // push the new expr for subsequent use
                elExpression.push(newElUnop)
                Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElBooleanExpr(2): PUSH unop ${newElUnop.operator}" }
                elExpressionStackDebugIndent += 1
            }

            // binary operator, create with a default expression, just the Boolean 'false' value
            else -> {
                var binOpSymbol = ""
                when {
                    ctx.SYM_AND() != null       -> binOpSymbol = ctx.SYM_AND()!!.text
                    ctx.SYM_XOR() != null       -> binOpSymbol = ctx.SYM_XOR()!!.text
                    ctx.SYM_OR() != null        -> binOpSymbol = ctx.SYM_OR()!!.text
                    ctx.SYM_IMPLIES() != null   -> binOpSymbol = ctx.SYM_IMPLIES()!!.text
                    ctx.SYM_EQ() != null        -> binOpSymbol = ctx.SYM_EQ()!!.text
                }
                val newElBinop = ElBinaryOperator(
                    BmmOperator(listOf<String>(binOpSymbol)),
                    ElLiteral(BmmBooleanValue(BmmBuiltins.BOOLEAN_FALSE_VALUE)),
                    ElLiteral(BmmBooleanValue(BmmBuiltins.BOOLEAN_FALSE_VALUE))
                )

                this.visitChildren(ctx)

                newElBinop.rightOperand = elExpression.peek()
                Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElBooleanExpr(3): POP RHS ${elExpression.peek()}" }
                elExpressionStackDebugIndent -= 1
                elExpression.pop()

                newElBinop.leftOperand = elExpression.peek()
                Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElBooleanExpr(4): POP LHS ${elExpression.peek()}" }
                elExpressionStackDebugIndent -= 1
                elExpression.pop()

                // push the new expr for subsequent use
                elExpression.push(newElBinop)
                Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElBooleanExpr(5): PUSH binop ${newElBinop.operator}" }
                elExpressionStackDebugIndent += 1
            }
        }
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElBooleanExpr(6): EXIT - built ${elExpression.peek()}" }

    }

    /**
     * Adds expression to elExpression stack.
     */
    override fun visitElBooleanLeaf(ctx: BmmlParser.ElBooleanLeafContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElBooleanLeafParen(ctx: BmmlParser.ElBooleanLeafParenContext) {
        this.visitChildren(ctx)

        require (elExpression.peek() is ElOperator) {
            "Class ${bmmClassBuildCtx.bmmClass.name}: Parentheses only available on operators (expr = ${elExpression.peek()})"
        }
        (elExpression.peek() as ElOperator).precedenceOverridden = true
    }

    /**
     * Build a unary operator expression representing ∃expr
     */
    override fun visitElVoidComparison(ctx: BmmlParser.ElVoidComparisonContext) {
        val newElUnop = ElUnaryOperator(BmmOperator(listOf<String>(ctx.SYM_THERE_EXISTS()!!.text)),
            ElLiteral(BmmBooleanValue(BmmBuiltins.BOOLEAN_FALSE_VALUE)))

        this.visitChildren(ctx)

        newElUnop.operand = elExpression.peek()
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElVoidComparison(1): POP operand ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        // push the new expr for subsequent use
        elExpression.push(newElUnop)
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElVoidComparison(2): PUSH unop ${newElUnop.operator}" }
        elExpressionStackDebugIndent += 1

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElVoidComparison(3): EXIT - built ${elExpression.peek()}" }
    }

    /**
     * Parsed form:
     *
     *     SYM_FOR_ALL elVariableId ':' elValueGenerator '¦' elBooleanExpr
     *
     * We convert this to a BMM structure for:
     *
     *     elValueGenerator.for_all (agent elBooleanExpr)
     */
    override fun visitElForAllExpr(ctx: BmmlParser.ElForAllExprContext) {
        // first, create the function call object
        val funcCall = ElFunctionCall(ElDefinitions.SYM_FOR_ALL_TEXT, ElFunctionAgent(ElDefinitions.SYM_FOR_ALL_TEXT))

        // visit the valueGenerator, this will leave an ElExpression on the stack, which we take
        this.visitChildren (ctx.elValueGenerator())
        check (elExpression.peek() is ElValueGenerator)
        funcCall.scoper = (elExpression.peek() as ElValueGenerator)

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElForAllExpr(1): POP scoper ${funcCall.scoper}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        // Set the function call argument - the call agent - up, with the elBooleanExpr.
        // To do that, we visit the elBooleanExpr first, and take it off the stack
        this.visitChildren (ctx.elBooleanExpr())
        val argsTupleList =  mutableListOf<ElTupleItem>()
        argsTupleList.add(0, ElTupleItem(elExpression.peek()))
        funcCall.agent.closedArgs = ElTuple(argsTupleList)

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElForAllExpr(2): POP for_all expr arg ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        // Now we put the for_all function call (scoped by the elValueGenerator, and with its argument)
        // on the stack - it is the final object
        elExpression.push(funcCall)
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElForAllExpr(3): PUSH for_all func call for ${funcCall.name}" }
        elExpressionStackDebugIndent += 1

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElForAllExpr(4): EXIT - built ${elExpression.peek()}" }
    }

    /**
     * Parsed form:
     *
     *     SYM_THERE_EXISTS elVariableId ':' elValueGenerator '¦' elBooleanExpr
     *
     * We convert this to a BMM structure for:
     *
     *     elValueGenerator.there_exists (agent elBooleanExpr)
     */
    override fun visitElThereExistsExpr(ctx: BmmlParser.ElThereExistsExprContext) {
        // first, create the function call object
        val funcCall = ElFunctionCall(ElDefinitions.SYM_THERE_EXISTS_TEXT, ElFunctionAgent(ElDefinitions.SYM_THERE_EXISTS_TEXT))

        // visit the valueGenerator, this will leave an ElExpression on the stack, which we take
        this.visitChildren (ctx.elValueGenerator())
        check (elExpression.peek() is ElValueGenerator)
        funcCall.scoper = (elExpression.peek() as ElValueGenerator)

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElThereExistsExpr(1): POP scoper ${funcCall.scoper}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        // Set the function call argument - the call agent - up, with the elBooleanExpr.
        // To do that, we visit the elBooleanExpr first, and take it off the stack
        this.visitChildren (ctx.elBooleanExpr())
        val argsTupleList =  mutableListOf<ElTupleItem>()
        argsTupleList.add(0, ElTupleItem(elExpression.peek()))
        funcCall.agent.closedArgs = ElTuple(argsTupleList)

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElThereExistsExpr(2): POP there_exists expr arg ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        // Now we put the there_exists function call (scoped by the elValueGenerator, and with its argument)
        // on the stack - it is the final object
        elExpression.push(funcCall)
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElThereExistsExpr(3): PUSH there_exists func call for ${funcCall.name}" }
        elExpressionStackDebugIndent += 1

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElThereExistsExpr(4): EXIT - built ${elExpression.peek()}" }
    }

    /**
     * TODO
     */
    override fun visitElArithmeticConstraintExpr(ctx: BmmlParser.ElArithmeticConstraintExprContext) {
        this.visitChildren(ctx)
    }

    /**
     * TODO
     */
    override fun visitElGeneralConstraintExpr(ctx: BmmlParser.ElGeneralConstraintExprContext) {
        this.visitChildren(ctx)
    }

    /**
     * Syntax rule:
     *
     *     elArithmeticExpr elComparisonBinop elArithmeticExpr
     */
    override fun visitElArithmeticComparisonExpr(ctx: BmmlParser.ElArithmeticComparisonExprContext) {

        val newElBinop = ElBinaryOperator(
            BmmOperator(listOf<String>(ctx.elComparisonBinop().text)),
            ElLiteral(BmmIntegerValue("0")),
            ElLiteral(BmmIntegerValue("0"))
        )

        this.visitChildren(ctx)

        newElBinop.rightOperand = elExpression.peek()
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticComparisonExpr(1): POP RHS ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        newElBinop.leftOperand = elExpression.peek()
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticComparisonExpr(2): POP LHS ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        // put the new expression on the stack for subsequent consumption
        elExpression.push(newElBinop)
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticComparisonExpr(3): PUSH binop ${newElBinop.operator}" }
        elExpressionStackDebugIndent += 1

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticComparisonExpr(5): EXIT - built ${elExpression.peek()}" }
    }

    override fun visitElComparisonBinop(ctx: BmmlParser.ElComparisonBinopContext) { }

    /**
     * Will put an expression on elExpression stack.
     */
    override fun visitElArithmeticExprLeaf(ctx: BmmlParser.ElArithmeticExprLeafContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElArithmeticExprExp(ctx: BmmlParser.ElArithmeticExprExpContext) {

        val newElBinop = ElBinaryOperator(
            BmmOperator(listOf<String>(ctx.SYM_CARET().text)),
            ElLiteral(BmmIntegerValue("0")),
            ElLiteral(BmmIntegerValue("0"))
        )

        this.visitChildren(ctx)

        newElBinop.rightOperand = elExpression.peek()
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticExprExp(1): POP RHS ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        newElBinop.leftOperand = elExpression.peek()
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticExprExp(2): POP LHS ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        // put new expr on stack for subsequent consumption
        elExpression.push(newElBinop)
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticExprExp(3): PUSH binop ${newElBinop.operator}" }
        elExpressionStackDebugIndent += 1

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticExprExp(4): EXIT - built ${elExpression.peek()}" }
    }

    override fun visitElArithmeticExprAddSub(ctx: BmmlParser.ElArithmeticExprAddSubContext) {
        var binOpSymbol = ""

        when {
            ctx.SYM_PLUS() != null   -> binOpSymbol = ctx.SYM_PLUS()!!.text
            ctx.SYM_MINUS() != null   -> binOpSymbol = ctx.SYM_MINUS()!!.text
        }

        val newElBinop = ElBinaryOperator(
            BmmOperator(listOf<String>(binOpSymbol)),
            ElLiteral(BmmIntegerValue("0")),
            ElLiteral(BmmIntegerValue("0"))
        )

        this.visitChildren(ctx)

        newElBinop.rightOperand = elExpression.peek()
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticExprAddSub(1): POP RHS ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        newElBinop.leftOperand = elExpression.peek()
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticExprAddSub(2): POP LHS ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        // put new expr on stack for subsequent consumption
        elExpression.push(newElBinop)
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticExprAddSub(3): PUSH binop ${newElBinop.operator}" }
        elExpressionStackDebugIndent += 1

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticExprAddSub(4): EXIT - built ${elExpression.peek()}" }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElArithmeticExprMultDiv(ctx: BmmlParser.ElArithmeticExprMultDivContext) {
        var binOpSymbol = ""

        when {
            ctx.SYM_SLASH() != null   -> binOpSymbol = ctx.SYM_SLASH()!!.text
            ctx.SYM_PERCENT() != null   -> binOpSymbol = ctx.SYM_PERCENT()!!.text
            ctx.SYM_ASTERISK() != null   -> binOpSymbol = ctx.SYM_ASTERISK()!!.text
        }

        val newElBinop = ElBinaryOperator(
            BmmOperator(listOf<String>(binOpSymbol)),
            ElLiteral(BmmIntegerValue("0")),
            ElLiteral(BmmIntegerValue("0"))
        )

        this.visitChildren(ctx)

        newElBinop.rightOperand = elExpression.peek()
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticExprMultDiv(1): POP RHS ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        newElBinop.leftOperand = elExpression.peek()
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticExprMultDiv(2): POP LHS ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        // put new expr on stack for subsequent consumption
        elExpression.push(newElBinop)
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticExprMultDiv(3): PUSH binop ${newElBinop.operator}" }
        elExpressionStackDebugIndent += 1

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElArithmeticExprMultDiv(4): EXIT - built ${elExpression.peek()}" }
    }

    /**
     * Will put an expression on elExpressions stack.
     */
    override fun visitElArithmeticLeaf(ctx: BmmlParser.ElArithmeticLeafContext) {
        this.visitChildren(ctx)
    }

    /**
     * Modifes what is on the stack by setting precedenceOverridden
     */
    override fun visitElArithmeticLeafParen(ctx: BmmlParser.ElArithmeticLeafParenContext) {
        this.visitChildren(ctx)

        require (elExpression.peek() is ElOperator) {
            "Class ${bmmClassBuildCtx.bmmClass.name}: Parentheses only available on operators (expr = ${elExpression.peek()})"
        }
        (elExpression.peek() as ElOperator).precedenceOverridden = true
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
        var binOpSymbol = ""

        when {
            ctx.elEqualityBinop().SYM_EQ() != null   -> binOpSymbol = ctx.elEqualityBinop().SYM_EQ()!!.text
            ctx.elEqualityBinop().SYM_NE() != null   -> binOpSymbol = ctx.elEqualityBinop().SYM_NE()!!.text
        }

        val newElBinop = ElBinaryOperator(
            BmmOperator(listOf<String>(binOpSymbol)),
            ElLiteral(BmmIntegerValue("0")),
            ElLiteral(BmmIntegerValue("0"))
        )

        this.visitChildren(ctx)

        newElBinop.rightOperand = elExpression.peek()
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElObjectComparisonExpr(1): POP RHS ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        newElBinop.leftOperand = elExpression.peek()
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElObjectComparisonExpr(2): POP LHS ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        // put new expr on stack for subsequent consumption
        elExpression.push(newElBinop)
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElObjectComparisonExpr(3): PUSH binop ${ctx.text}" }
        elExpressionStackDebugIndent += 1

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElObjectComparisonExpr(4): EXIT - built ${elExpression.peek()}" }
    }

    /**
     * Nothing needed.
     */
    override fun visitElEqualityBinop(ctx: BmmlParser.ElEqualityBinopContext) {    }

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
     * This will leave a new ElExpression on the elExpression stack.
     */
    override fun visitElValueGenerator(ctx: BmmlParser.ElValueGeneratorContext) {
        if (ctx.SYM_SELF() != null) {
            elExpression.push(ElReadonlyVariableRef(SYM_SELF))
            Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElValueGenerator: PUSH Self" }
            elExpressionStackDebugIndent += 1
        }
        else
            this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElBareRef(ctx: BmmlParser.ElBareRefContext) {
        this.visitChildren(ctx)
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
        if (bmmInvariantTaggedExpression != null) {
            elExpression.push (ElPropertyRef(ctx.elVariableId()!!.text))
        } else {
            check (bmmRoutine != null)
            when {
                ctx.SYM_RESULT() != null-> elExpression.push (ElWritableVariableRef(SYM_RESULT))
                ctx.elBoundVariableId() != null-> elExpression.push (ElWritableVariableRef(ctx.elBoundVariableId()!!.text))
                ctx.elVariableId() != null-> when {
                    bmmRoutine!!.parameters.containsKey(ctx.elVariableId()!!.text) -> elExpression.push (ElReadonlyVariableRef(ctx.elVariableId()!!.text))
                    bmmRoutine!!.locals.containsKey(ctx.elVariableId()!!.text) -> elExpression.push (ElWritableVariableRef(ctx.elVariableId()!!.text))
                    else -> elExpression.push (ElPropertyRef(ctx.elVariableId()!!.text))
                }
            }
        }

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElInstantiableRef: PUSH ${elExpression.peek()}" }
        elExpressionStackDebugIndent += 1
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElScopedFeatureRef(ctx: BmmlParser.ElScopedFeatureRefContext) {
        // after visiting children here, we should have any scopers on the ElExpression stack, and
        // potentially a BmmType, if that was present - these will all be under the root BareRef!
        this.visitChildren(ctx)

        // so first we take off the root bareRef
        check (elExpression.peek() is ElFeatureRef)
        val rootBareRef: ElFeatureRef = elExpression.peek() as ElFeatureRef
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElScopedFeatureRef: POP root bareRef ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()

        // then scoop up the scopers, then we put the scoped expr back on the stack
        val scoperList = mutableListOf<ElValueGenerator>()
        for (i in 1..ctx.elScoper().elBareRef().size) {
            check (elExpression.peek() is ElValueGenerator)
            scoperList.add(elExpression.peek() as ElValueGenerator)

            Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElScopedFeatureRef: POP scoper ${elExpression.peek()}" }
            elExpressionStackDebugIndent -= 1
            elExpression.pop()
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

            Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitElScopedFeatureRef(2): POP BmmType ${bmmType.peek()}" }
            bmmTypeStackDebugIndent -= 1
            bmmType.pop()
        }

        // Now we put the scoped expr back on the stack
        elExpression.push (rootBareRef)
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElInstantiableRef: PUSH scoped expr back ${elExpression.peek()}" }
        elExpressionStackDebugIndent += 1
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElScoper(ctx: BmmlParser.ElScoperContext) {
        this.visitChildren(ctx)
    }

    /**
     * TODO
     */
    override fun visitElBoundVariableId(ctx: BmmlParser.ElBoundVariableIdContext) {
        this.visitChildren(ctx)
    }

    /**
     * TODO
     */
    override fun visitElVariableId(ctx: BmmlParser.ElVariableIdContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElConstantId(ctx: BmmlParser.ElConstantIdContext) {
            elExpression.push(ElStaticRef(ctx.UC_ID().text))
            Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElValueGenerator: PUSH ${ctx.UC_ID().text}" }
            elExpressionStackDebugIndent += 1
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElFunctionCall(ctx: BmmlParser.ElFunctionCallContext) {
        val funcCall = ElFunctionCall(ctx.elLcId().text, ElFunctionAgent(ctx.elLcId().text))
        elExpression.push(funcCall)
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElFunctionCall: PUSH blank func call for ${ctx.text}" }
        elExpressionStackDebugIndent += 1

        // after visiting the children, all the arguments expressions will be on the stack, in reverse order
        this.visitChildren(ctx)

        // gather the arguments into the call object
        val argsListCtx = ctx.elArgsList()
        if (argsListCtx != null) {
            val argsTupleList =  mutableListOf<ElTupleItem>()
            argsListCtx.elExpression().forEach { exp ->
                Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElFunctionCall: ARG expr :${exp.text}:" }

                argsTupleList.add(0, ElTupleItem(elExpression.peek()))

                Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElFunctionCall: POP arg ${elExpression.peek()}" }
                elExpressionStackDebugIndent -= 1
                elExpression.pop()
            }
            funcCall.agent.closedArgs = ElTuple(argsTupleList)
        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBmmProcedureCall(ctx: BmmlParser.BmmProcedureCallContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitElArgsList(ctx: BmmlParser.ElArgsListContext) {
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

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitPrimitiveObject(ctx: BmmlParser.PrimitiveObjectContext) {
        this.visitChildren(ctx)
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitPrimitiveValue(ctx: BmmlParser.PrimitiveValueContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitPrimitiveList(ctx: BmmlParser.PrimitiveListContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitPrimitiveArray(ctx: BmmlParser.PrimitiveArrayContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitPrimitiveSet(ctx: BmmlParser.PrimitiveSetContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitPrimitiveValues(ctx: BmmlParser.PrimitiveValuesContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitPrimitiveInterval(ctx: BmmlParser.PrimitiveIntervalContext) {
        this.visitChildren(ctx)
    }

    override fun visitStringValue(ctx: BmmlParser.StringValueContext) {
        elExpression.push(ElLiteral(BmmStringValue(ctx.text)))

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitStringValue: PUSH string ${ctx.text}" }
        elExpressionStackDebugIndent += 1
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitStringValues(ctx: BmmlParser.StringValuesContext) {
        this.visitChildren(ctx)
    }

    override fun visitIntegerValue(ctx: BmmlParser.IntegerValueContext) {
        elExpression.push(ElLiteral(BmmIntegerValue(ctx.text)))

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitIntegerValue: PUSH integer ${ctx.text}" }
        elExpressionStackDebugIndent += 1
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitIntegerValues(ctx: BmmlParser.IntegerValuesContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitIntegerInterval(ctx: BmmlParser.IntegerIntervalContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitIntegerIntervalRange(ctx: BmmlParser.IntegerIntervalRangeContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitIntegerIntervals(ctx: BmmlParser.IntegerIntervalsContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitRealValue(ctx: BmmlParser.RealValueContext) {
        elExpression.push(ElLiteral(BmmDecimalValue(ctx.text)))

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitRealValue: PUSH decimal ${ctx.text}" }
        elExpressionStackDebugIndent += 1
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitRealValues(ctx: BmmlParser.RealValuesContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitRealInterval(ctx: BmmlParser.RealIntervalContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitRealIntervalRange(ctx: BmmlParser.RealIntervalRangeContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitRealIntervals(ctx: BmmlParser.RealIntervalsContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBooleanValue(ctx: BmmlParser.BooleanValueContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitBooleanValues(ctx: BmmlParser.BooleanValuesContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCharacterValue(ctx: BmmlParser.CharacterValueContext) {
        elExpression.push(ElLiteral(BmmCharacterValue(ctx.text)))

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitCharacterValue: PUSH character ${ctx.text}" }
        elExpressionStackDebugIndent += 1
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitCharacterValues(ctx: BmmlParser.CharacterValuesContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateValue(ctx: BmmlParser.DateValueContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateValues(ctx: BmmlParser.DateValuesContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateInterval(ctx: BmmlParser.DateIntervalContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateIntervalRange(ctx: BmmlParser.DateIntervalRangeContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateIntervals(ctx: BmmlParser.DateIntervalsContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTimeValue(ctx: BmmlParser.TimeValueContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTimeValues(ctx: BmmlParser.TimeValuesContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTimeInterval(ctx: BmmlParser.TimeIntervalContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTimeIntervalRange(ctx: BmmlParser.TimeIntervalRangeContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTimeIntervals(ctx: BmmlParser.TimeIntervalsContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateTimeValue(ctx: BmmlParser.DateTimeValueContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateTimeValues(ctx: BmmlParser.DateTimeValuesContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateTimeInterval(ctx: BmmlParser.DateTimeIntervalContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateTimeIntervalRange(ctx: BmmlParser.DateTimeIntervalRangeContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateTimeIntervals(ctx: BmmlParser.DateTimeIntervalsContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDurationValue(ctx: BmmlParser.DurationValueContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDurationValues(ctx: BmmlParser.DurationValuesContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDurationInterval(ctx: BmmlParser.DurationIntervalContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDurationIntervalRange(ctx: BmmlParser.DurationIntervalRangeContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDurationIntervals(ctx: BmmlParser.DurationIntervalsContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTermCodeValue(ctx: BmmlParser.TermCodeValueContext) {
        this.visitChildren(ctx)
    }
    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTermCodeListValue(ctx: BmmlParser.TermCodeListValueContext) {
        this.visitChildren(ctx)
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


    private var abstractFlag: Boolean = false

    // use a stack for type because it is recursive within generic types
    private val bmmType: Stack<BmmType> = Stack<BmmType>()
    private val bmmRoutineType: Stack<BmmRoutineType> = Stack<BmmRoutineType>()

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

}