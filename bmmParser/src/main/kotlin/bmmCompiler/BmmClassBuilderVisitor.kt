// Generated from /home/thomas/Splash/splashform/bmm-tools/bmmParser/src/main/antlr/BmmlParser.g4 by ANTLR 4.13.1
package org.splashform.bmmCompiler

import org.splashform.bmmModel.definitions.BasicDefinitions
import org.antlr.v4.kotlinruntime.ParserRuleContext
import org.splashform.elModel.expression.ElLiteral
import org.splashform.bmmModel.metaModel.value.BmmPrimitiveValue
import org.splashform.bmmModel.metaModel.type.BmmGenericType
import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmConstant
import org.splashform.bmmModel.metaModel.feature.BmmContainerProperty
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.feature.BmmIndexedContainerProperty
import org.splashform.bmmModel.metaModel.feature.BmmOperator
import org.splashform.bmmModel.metaModel.feature.BmmOperatorPosition
import org.splashform.bmmModel.metaModel.feature.BmmParameter
import org.splashform.bmmModel.metaModel.feature.BmmProcedure
import org.splashform.bmmModel.metaModel.feature.BmmProperty
import org.splashform.bmmModel.metaModel.feature.BmmTaggedExpression
import org.splashform.bmmModel.metaModel.feature.BmmSingleton
import org.splashform.bmmModel.metaModel.feature.BmmUnitaryProperty
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumerationInteger
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumerationString
import org.splashform.bmmModel.metaModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaModel.type.BmmContainerType
import org.splashform.bmmModel.metaModel.type.BmmEffectiveType
import org.splashform.bmmModel.metaModel.type.BmmIndexedContainerType
import org.splashform.bmmModel.metaModel.type.BmmModelType
import org.splashform.bmmModel.metaModel.type.BmmParameterType
import org.splashform.bmmModel.metaModel.type.BmmSimpleType
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.bmmModel.metaModel.type.BmmUnitaryType
import org.splashform.bmmModel.metaModel.value.BmmIntegerValue
import org.splashform.bmmModel.metaModel.value.BmmStringValue
import org.splashform.bmmModel.metaModel.feature.BmmAbstractProperty
import org.splashform.bmmParser.generated.BmmlParser
import org.splashform.bmmParser.generated.BmmlParserBaseVisitor
import org.splashform.grammarUtils.Logger
import org.splashform.grammarUtils.logger.CompileStatusReporter

/**
 * This class is an implementation of [BmmlParserBaseVisitor], that is used to build BmmClass
 * objects from their initial instantiated but empty state. This phase (pass 1) builds the structure
 * of a full BmmClass or BmmEnumeration: its features, types and the holders of its assertions, but
 * no expressions; those are built by pass 2 ([BmmExpressionBuilderVisitor]), once all the classes
 * are built.
 */
class BmmClassBuilderVisitor(bmmModelBuildContext: BmmModelBuildContext, errorReporter: CompileStatusReporter) :
    BmmTypeBuilderVisitor(bmmModelBuildContext, errorReporter)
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
     * bmmClassDecl: SYM_ABSTRACT? SYM_BUILTIN? SYM_CLASS classNameDecl bmmClassInheritDecl? bmmFeatureGroup* bmmInvariantDecl? ;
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

    /**
     * classGenParmsDecl: '<' classGenParmDecl ( ',' classGenParmDecl )* '>' ;
     */
    override fun visitClassGenParmsDecl(ctx: BmmlParser.ClassGenParmsDeclContext) {
        visitChildren(ctx)
    }

    /**
     * bmmClassInheritDecl: SYM_INHERIT typeId ( ',' typeId )* ;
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
     * bmmEnumDecl: SYM_ENUMERATION classNameDecl bmmEnumBaseDecl bmmEnumValueGroup bmmFeatureGroup*;
     */
    override fun visitBmmEnumDecl(ctx: BmmlParser.BmmEnumDeclContext) {
        bmmEnumBuildCtx = bmmModelBuildContext.bmmEnumAstContext(ctx.classNameDecl().simpleTypeName().text)!!
        // its features other than its values are built as those of a class
        bmmClassBuildCtx = bmmEnumBuildCtx.classBuildCtx
        bmmEnumBuildCtx.bmmEnumeration.sourceLine = sourceLine(ctx.classNameDecl())
        visitChildren(ctx)

        // add the type to the type table
        bmmModelBuildContext.addType(bmmEnumBuildCtx.bmmEnumeration.type)
    }

    /**
     * bmmEnumBaseDecl: SYM_BASE_TYPE simpleTypeName ;
     *
     * The base type (the model's `String` or `Integer`) is the base type of the enumeration and
     * its parent; so is the model's builtin `Enumeration<T>`, over the base type, if it has one.
     */
    override fun visitBmmEnumBaseDecl(ctx: BmmlParser.BmmEnumBaseDeclContext) {
        val enumeration = bmmEnumBuildCtx.bmmEnumeration
        val baseTypeName = ctx.simpleTypeName().text
        val expectedName = when (enumeration) {
            is BmmEnumerationString -> BmmEnumerationString.STRING_ENUM_TYPE_NAME
            else -> BmmEnumerationInteger.INTEGER_ENUM_TYPE_NAME
        }
        if (!baseTypeName.equals(expectedName, ignoreCase = true))
            reportError(ctx, "base type $baseTypeName of enumeration ${enumeration.name} not supported; " +
                "must be ${BmmEnumerationInteger.INTEGER_ENUM_TYPE_NAME} or ${BmmEnumerationString.STRING_ENUM_TYPE_NAME}")

        when (val baseType = bmmModelBuildContext.bmmClass(expectedName)?.type) {
            is BmmSimpleType -> {
                enumeration.baseType = baseType
                enumeration.addInheritanceParent(baseType, sourceLine(ctx.simpleTypeName()))
                (bmmModelBuildContext.bmmClass(BmmBuiltins.BUILTIN_ENUMERATION_TYPE_NAME) as? BmmGenericClass)?.let { it ->
                    val parent = BmmGenericType(it)
                    parent.genericParameters.add(baseType)
                    enumeration.addInheritanceParent(parent, sourceLine(ctx.simpleTypeName()))
                }
            }
            else -> reportError(ctx, "no class found for base type $expectedName of enumeration ${enumeration.name}")
        }
    }

    /**
     * bmmEnumValueGroup: ( SYM_VALUES | bmmFeatureGroupDecl ) bmmEnumValueDecl+ ;
     *
     * The values are constants of the enumeration, in its feature group `"values"`.
     */
    override fun visitBmmEnumValueGroup(ctx: BmmlParser.BmmEnumValueGroupContext) {
        ctx.bmmFeatureGroupDecl()?.let { it ->
            val groupName = it.STRING().text.removePrefix("\"").removeSuffix("\"")
            if (groupName != BmmSyntaxDefinitions.BMM_ENUM_VALUES_GROUP)
                reportError(it, "the values of enumeration ${bmmEnumBuildCtx.bmmEnumeration.name} are in feature group \"$groupName\"; " +
                    "use '${BmmSyntaxDefinitions.SYM_VALUES}'")
        }
        featGroupName = BmmSyntaxDefinitions.BMM_ENUM_VALUES_GROUP
        addFeatureGroup(ctx, featGroupName)
        visitChildren(ctx)
    }

    override fun visitBmmEnumValueDecl(ctx: BmmlParser.BmmEnumValueDeclContext) {
        visitChildren(ctx)
    }

    override fun visitBmmEnumIntegerValueDecl(ctx: BmmlParser.BmmEnumIntegerValueDeclContext) {
        addEnumerationValue(ctx, ctx.bmmVarId().text, BmmIntegerValue(ctx.INTEGER().text))
    }

    override fun visitBmmEnumStringValueDecl(ctx: BmmlParser.BmmEnumStringValueDeclContext) {
        addEnumerationValue(ctx, ctx.bmmVarId().text, BmmStringValue(ctx.STRING().text.substring(1, ctx.STRING().text.length - 1)))
    }

    /**
     * Adds the value [name] ([value]) to the enumeration being built: a constant of the
     * enumeration, generated by [value] (of the base type), in its feature group `"values"`;
     * unless the name or value is already that of a value, or [value] is not of the base type.
     */
    private fun addEnumerationValue(ctx: ParserRuleContext, name: String, value: BmmPrimitiveValue) {
        val enumeration = bmmEnumBuildCtx.bmmEnumeration
        val isOfBaseType = when (enumeration) {
            is BmmEnumerationString -> value is BmmStringValue
            else -> value is BmmIntegerValue
        }
        when {
            enumeration.hasFeatureWithName(name) ->
                reportError(ctx, "value $name of enumeration ${enumeration.name} already defined")
            !isOfBaseType ->
                reportError(ctx, "value $name ($value) of enumeration ${enumeration.name} is not of its base type ${enumeration.underlyingTypeName}")
            enumeration.primitiveValues.any { it -> it.valueLiteral == value.valueLiteral } ->
                reportError(ctx, "value $name ($value) of enumeration ${enumeration.name} is that of ${enumeration.nameMap[value.valueLiteral]}")
            else -> {
                value.bmmType = enumeration.baseType
                val constant = BmmConstant(name, bmmEnumBuildCtx.featureDoc[name] ?: "", enumeration.type, ElLiteral(value))
                constant.sourceLine = sourceLine(ctx)
                enumeration.addFeature(BmmSyntaxDefinitions.BMM_ENUM_VALUES_GROUP, constant)
            }
        }
    }

    override fun visitBmmFeatureGroup(ctx: BmmlParser.BmmFeatureGroupContext) {
        featGroupName = ctx.bmmFeatureGroupDecl().STRING().text.removePrefix("\"").removeSuffix("\"")
        addFeatureGroup(ctx.bmmFeatureGroupDecl(), featGroupName)
        visitChildren(ctx)
    }

    /**
     * Adds the feature group [groupName] to the class being built; an error if it has one of
     * that name already, the features that follow then being added to that group.
     */
    private fun addFeatureGroup(ctx: ParserRuleContext, groupName: String) {
        val bmmClass = bmmClassBuildCtx.bmmClass
        when {
            bmmClass.hasFeatureGroup(groupName) ->
                reportError(ctx, "feature group \"$groupName\" already declared in class ${bmmClass.name}")
            else -> bmmClass.addFeatureGroup(groupName)
        }
    }

    /**
     * Adds [feature] to the feature group being built, in the class being built; an error if the
     * class has a feature of that name already (in any of its groups), [feature] then not added.
     */
    private fun addFeature(ctx: ParserRuleContext, feature: BmmFeature) {
        val bmmClass = bmmClassBuildCtx.bmmClass
        when {
            bmmClass.hasFeatureWithName(feature.name) -> {
                val group = bmmClass.featureGroupOf(bmmClass.featureWithName(feature.name))?.name
                reportError(ctx, "feature '${feature.name}' already declared in class ${bmmClass.name}" +
                    (group?.let { it -> " (in feature group \"$it\")" } ?: ""))
            }
            else -> bmmClass.addFeature(featGroupName, feature)
        }
    }

    override fun visitBmmFeatureGroupDecl(ctx: BmmlParser.BmmFeatureGroupDeclContext) {}

    override fun visitBmmFeatureDecl(ctx: BmmlParser.BmmFeatureDeclContext) {
        visitChildren(ctx)
    }

    /**
     * Process AST of the following rule:
     *     bmmAbstractProperty: SYM_ABSTRACT bmmFeatureName ':' typeId ;
     */
    override fun visitBmmAbstractProperty(ctx: BmmlParser.BmmAbstractPropertyContext) {
        val featureName = ctx.bmmFeatureName().text
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitBmmAbstractProperty: ENTER $featureName" }

        // Create type in bmmType stack
        visitChildren(ctx)

        val featBmmType = when {
            bmmType.peek() is BmmIndexedContainerType -> bmmType.peek() as BmmIndexedContainerType
            bmmType.peek() is BmmContainerType -> bmmType.peek() as BmmContainerType
            else -> bmmType.peek() as BmmUnitaryType
        }

        addFeature(ctx, BmmAbstractProperty(
            featureName, bmmClassBuildCtx.featureDoc[featureName] ?: "",
            featBmmType))

        val bmmProperty = bmmClassBuildCtx.bmmClass.featureWithName(featureName) as BmmAbstractProperty
        bmmProperty.sourceLine = sourceLine(ctx.bmmFeatureName())

        popBmmType("visitBmmAbstractProperty(1): POP")
    }

    /**
     * Process AST of the following rule:
     *      bmmConstantDecl: SYM_CONSTANT bmmStaticId ':' typeId SYM_EQ elExpression ;
     */
    override fun visitBmmConstantDecl(ctx: BmmlParser.BmmConstantDeclContext) {
        val featureName = ctx.bmmStaticId().text

        // visit the type, which will generate its structural form
        visitTypeDecl(ctx.typeDecl())

        // the generator is built in pass 2 (BmmExpressionBuilderVisitor)
        val bmmConstant = BmmConstant(
            featureName,
            bmmClassBuildCtx.featureDoc[featureName] ?: "",
            bmmType.peek(),
            pendingExpression()
        )
        bmmConstant.sourceLine = sourceLine(ctx.bmmStaticId())
        addFeature(ctx, bmmConstant)
        bmmClassBuildCtx.features[ctx] = bmmConstant

        popBmmType("visitBmmConstantDecl: POP")
    }

    /**
     * Process AST of the rule:
     *      bmmSingletonDecl: SYM_SINGLETON bmmStaticId ':' typeId bmmStatementBlock? ;
     */
    override fun visitBmmSingletonDecl(ctx: BmmlParser.BmmSingletonDeclContext) {
        val featureName = ctx.bmmStaticId().text

        // Create type in bmmType (the statements are built in pass 2)
        visitTypeDecl(ctx.typeDecl())
        val bmmSingleton = BmmSingleton(
            featureName,
            bmmClassBuildCtx.featureDoc[featureName] ?: "",
            bmmType.peek()
        )
        bmmSingleton.sourceLine = sourceLine(ctx.bmmStaticId())
        addFeature(ctx, bmmSingleton)

        popBmmType("visitBmmSingletonDecl: POP bmmType")
    }

    /**
     * bmmPropertyDecl: (SYM_REF | SYM_PROPERTY) bmmFeatureName ( ':' | ':?' ) typeId ( SYM_ASSIGNMENT elExpression )? ;
     */
    override fun visitBmmPropertyDecl(ctx: BmmlParser.BmmPropertyDeclContext) {
        val featureName = ctx.bmmFeatureName().text
        // Create type in bmmType stack
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitBmmPropertyDecl: ENTER $featureName" }

        // the type only: the default value (an expression) is built in pass 2
        visitTypeDecl(ctx.typeDecl())
        when {
            // ------ BmmIndexedContainerType ------
            (bmmType.peek() is BmmIndexedContainerType) -> {
                addFeature(ctx, BmmIndexedContainerProperty(
                    featureName, bmmClassBuildCtx.featureDoc[featureName] ?: "",
                    bmmType.peek() as BmmIndexedContainerType,
                    ctx.SYM_NULLABLE_TYPE_DECL() != null)
                )
            }
            // ------ BmmContainerType ------
            (bmmType.peek() is BmmContainerType) -> {
                addFeature(ctx, BmmContainerProperty(
                    featureName, bmmClassBuildCtx.featureDoc[featureName] ?: "",
                    bmmType.peek() as BmmContainerType,
                    ctx.SYM_NULLABLE_TYPE_DECL() != null)
                )
            }
            // ------ BmmUnitaryType ------
            else -> {
                addFeature(ctx, BmmUnitaryProperty(
                    featureName, bmmClassBuildCtx.featureDoc[featureName] ?: "",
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
     * bmmRoutineDecl: SYM_ABSTRACT? ( bmmProcedureDecl | bmmFunctionDecl )  ;
     */
    override fun visitBmmRoutineDecl(ctx: BmmlParser.BmmRoutineDeclContext) {
        abstractFlag = ctx.SYM_ABSTRACT() != null
        visitChildren(ctx)
        bmmRoutine = null
    }

    /**
     * bmmProcedureDecl: SYM_PROCEDURE bmmFeatureName bmmParamsDecl? bmmRoutineBody ;
     */
    override fun visitBmmProcedureDecl(ctx: BmmlParser.BmmProcedureDeclContext) {
        val procName = ctx.bmmFeatureName().text

        // create the proc def
        bmmRoutine = BmmProcedure(procName, bmmClassBuildCtx.featureDoc[procName]!!, abstractFlag)
        bmmRoutine!!.sourceLine = sourceLine(ctx.bmmFeatureName())

        // gather the params and body
        visitChildren(ctx)

        addFeature(ctx, bmmProcedure)
        bmmClassBuildCtx.features[ctx] = bmmProcedure
    }

    /**
     * bmmFunctionDecl: SYM_FUNCTION bmmFeatureName bmmParamsDecl? ':' typeId bmmAliasBlock? ( bmmRoutineBody | bmmFunctionExpr ) ;
     */
    override fun visitBmmFunctionDecl(ctx: BmmlParser.BmmFunctionDeclContext) {
        val funcName = ctx.bmmFeatureName().text
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitBmmFunctionDecl: ENTER" }

        // Creates type in bmmType
        visitTypeDecl(ctx.typeDecl())
        bmmRoutine = BmmFunction(funcName, bmmClassBuildCtx.featureDoc[funcName]!!, bmmType.peek(), abstractFlag)
        bmmRoutine!!.sourceLine = sourceLine(ctx.bmmFeatureName())
        popBmmType("visitBmmFunctionDecl(1): POP")

        //
        // From here, we process the pieces separately rather than just visting all children
        //
        if (ctx.bmmParamsDecl() != null)
            visitBmmParamsDecl(ctx.bmmParamsDecl()!!)

        if (ctx.bmmAliasBlock() != null)
            visitBmmAliasBlock(ctx.bmmAliasBlock()!!)

        // the pre- and post-conditions (their expressions, and the bmmFunctionExpr, are built in pass 2)
        if (ctx.bmmRoutineBody() != null)
            visitBmmRoutineBody(ctx.bmmRoutineBody()!!)

        addFeature(ctx, bmmFunction)
        bmmClassBuildCtx.features[ctx] = bmmFunction
    }

    /**
     * bmmRoutineBody: bmmPrecondBlock? bmmStatementBlock? bmmPostcondBlock? ;
     */
    override fun visitBmmRoutineBody(ctx: BmmlParser.BmmRoutineBodyContext) {
        this.visitChildren(ctx)
    }

    override fun visitBmmFeatureName(ctx: BmmlParser.BmmFeatureNameContext) {
    }

    /**
     * bmmParamsDecl: '(' bmmParamDecl ( ',' bmmParamDecl )* ')' ;
     */
    override fun visitBmmParamsDecl(ctx: BmmlParser.BmmParamsDeclContext) {
        visitChildren(ctx)
    }

    /**
     * bmmParamDecl: bmmVarId ':' ( typeId | functionalTypeId ) ;
     */
    override fun visitBmmParamDecl(ctx: BmmlParser.BmmParamDeclContext) {
        // Create type in bmmType
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + "visitBmmParamDecl: ENTER" }

        visitChildren(ctx)
        bmmRoutine!!.addParameter(BmmParameter(ctx.bmmVarId().text, bmmType.peek()))
        popBmmType("visitBmmParamDecl(1): POP")
    }

    /**
     * bmmAliasBlock: SYM_ALIAS bmmAliasId ( ',' bmmAliasId )* ';' ;
     * The operator is prefix if the function has no parameters (`¬`, unary `-`), else infix.
     */
    override fun visitBmmAliasBlock(ctx: BmmlParser.BmmAliasBlockContext) {
        val symbols = ctx.bmmAliasId().map { bmmAliasId ->
            bmmAliasId.STRING().text.removePrefix("\"").removeSuffix("\"")
        }
        bmmFunction.operatorDefinition = BmmOperator (symbols).also { it ->
            it.position = if (bmmFunction.parameters.isEmpty()) BmmOperatorPosition.PREFIX else BmmOperatorPosition.INFIX
        }
    }

    override fun visitBmmAliasId(ctx: BmmlParser.BmmAliasIdContext) {
    }

    /**
     * bmmPrecondBlock: SYM_PRECOND bmmRoutineAssertion+ ;
     */
    override fun visitBmmPrecondBlock(ctx: BmmlParser.BmmPrecondBlockContext) {
        // following this call, there should be a routineAssertionFunction to add to the
        // current routine
        Logger.debug { "visitBmmPrecondBlock: ENTER ${ctx.text}" }

        buildingPrecond = true

        visitChildren(ctx)

        Logger.debug { "visitBmmPrecondBlock: EXIT" }
    }

    /**
     * bmmPostcondBlock: SYM_POSTCOND bmmRoutineAssertion+ ;
     */
    override fun visitBmmPostcondBlock(ctx: BmmlParser.BmmPostcondBlockContext) {
        Logger.debug { "visitBmmPostcondBlock: ENTER ${ctx.text}" }

        buildingPrecond = false

        visitChildren(ctx)

        Logger.debug { "visitBmmPostcondBlock: EXIT" }
    }

    /**
     * bmmStatementBlock: SYM_DO bmmStatement+ ; built in pass 2.
     */
    override fun visitBmmStatementBlock(ctx: BmmlParser.BmmStatementBlockContext) { }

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

    /**
     * classGenParmDecl: simpleTypeName ( ':' typeId )? ;
     */
    override fun visitClassGenParmDecl(ctx: BmmlParser.ClassGenParmDeclContext) {
        visitChildren(ctx)
        if (bmmClassBuildCtx.bmmClass is BmmGenericClass) {
            val bmmGenClass: BmmGenericClass = bmmClassBuildCtx.bmmClass as BmmGenericClass
            if (ctx.typeId() != null) {
                // don't allow constrainer to be Any
                if (ctx.typeId()!!.text == BasicDefinitions.ANY_TYPE_NAME)
                    reportError (ctx,"Class ${bmmClassBuildCtx.bmmClass.name} generic type parameter ${ctx.simpleTypeName().text} constrained to ${BasicDefinitions.ANY_TYPE_NAME} (remove)")
                else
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
     * bmmRoutineAssertion: LC_ID ':' elExpression ';' ; creates the pre- or post-condition, whose
     * expression is built in pass 2.
     */
    override fun visitBmmRoutineAssertion(ctx: BmmlParser.BmmRoutineAssertionContext) {
        val taggedExpression = BmmTaggedExpression(ctx.LC_ID().text).apply {
            sourceText = sourceText(ctx.elExpression())
            sourceLine = sourceLine(ctx)
        }

        if (buildingPrecond)
            bmmRoutine!!.addPreCondition(taggedExpression)
        else
            bmmRoutine!!.addPostCondition(taggedExpression)

        bmmClassBuildCtx.assertions[ctx] = taggedExpression
    }

    /**
     * bmmClassAssertion: LC_ID ':' elExpression ';' ; creates the invariant (which can only be
     * added before the class is built), whose expression is built in pass 2.
     */
    override fun visitBmmClassAssertion(ctx: BmmlParser.BmmClassAssertionContext) {
        val taggedExpression = BmmTaggedExpression(ctx.LC_ID().text).apply {
            sourceText = sourceText(ctx.elExpression())
            sourceLine = sourceLine(ctx)
        }
        bmmClassBuildCtx.bmmClass.addInvariant(taggedExpression)
        bmmClassBuildCtx.assertions[ctx] = taggedExpression
    }

    /**
     * Expressions are built in pass 2: not visited here, so that none of their parts (e.g. the
     * type of a type scoper, which would be left on the [bmmType] stack) is built in this pass.
     */
    override fun visitElExpression(ctx: BmmlParser.ElExpressionContext) { }

    private lateinit var bmmEnumBuildCtx: BmmEnumerationBuildContext

    private lateinit var featGroupName: String

    private var buildingPrecond: Boolean = true

    private var abstractFlag: Boolean = false

    private lateinit var bmmAnyType: BmmSimpleType
}
