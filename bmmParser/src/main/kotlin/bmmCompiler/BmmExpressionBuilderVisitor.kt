package org.splashform.bmmCompiler

import elModel.metaModel.reference.ElForAll
import elModel.metaModel.reference.ElThereExists
import org.antlr.v4.kotlinruntime.ParserRuleContext
import org.antlr.v4.kotlinruntime.tree.TerminalNode
import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.feature.BmmConstant
import org.splashform.bmmModel.metaModel.feature.BmmOperator
import org.splashform.bmmModel.metaModel.feature.BmmRoutine
import org.splashform.bmmModel.metaModel.feature.BmmTaggedExpression
import org.splashform.bmmModel.metaModel.statement.BmmFunctionExpression
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.bmmModel.metaModel.value.BmmBooleanValue
import org.splashform.bmmModel.metaModel.value.BmmCharacterValue
import org.splashform.bmmModel.metaModel.value.BmmContainerValue
import org.splashform.bmmModel.metaModel.value.BmmDateTimeValue
import org.splashform.bmmModel.metaModel.value.BmmDateValue
import org.splashform.bmmModel.metaModel.value.BmmDecimalValue
import org.splashform.bmmModel.metaModel.value.BmmDurationValue
import org.splashform.bmmModel.metaModel.value.BmmIndexedContainerValue
import org.splashform.bmmModel.metaModel.value.BmmIntegerValue
import org.splashform.bmmModel.metaModel.value.BmmPrimitiveValue
import org.splashform.bmmModel.metaModel.value.BmmStringValue
import org.splashform.bmmModel.metaModel.value.BmmTimeValue
import elModel.ElDefinitions
import elModel.ElDefinitions.SYM_RESULT
import elModel.ElDefinitions.SYM_SELF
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
import org.splashform.grammarUtils.Logger
import org.splashform.grammarUtils.logger.CompileStatusReporter
import java.util.Stack
import kotlin.collections.contains

/**
 * Pass 2 of the building of a BMM model: builds the expressions and statements of a class from its
 * parse tree, once all the classes, features and types of the model have been built by pass 1
 * ([BmmClassBuilderVisitor]) and the model finalised. Pass 1 has created the objects that hold the
 * expressions (the [BmmTaggedExpression]s of the invariants and of the pre- and post-conditions,
 * the [BmmConstant]s, the routines), recorded in the [BmmClassBuildContext] by parse-tree node; this
 * pass sets their expressions.
 */
class BmmExpressionBuilderVisitor(bmmModelBuildContext: BmmModelBuildContext, errorReporter: CompileStatusReporter) :
    BmmTypeBuilderVisitor(bmmModelBuildContext, errorReporter)
{
    // ---- Classes and features: only the parts with expressions ----

    /**
     * bmmClassDecl: SYM_ABSTRACT? SYM_BUILTIN? SYM_CLASS classNameDecl bmmClassInheritDecl? bmmFeatureGroup* bmmInvariantDecl? ;
     */
    override fun visitBmmClassDecl(ctx: BmmlParser.BmmClassDeclContext) {
        bmmClassBuildCtx = bmmModelBuildContext.bmmClassAstContext(ctx.classNameDecl().simpleTypeName().text)!!
        ctx.bmmFeatureGroup().forEach { it -> visitBmmFeatureGroup(it) }
        ctx.bmmInvariantDecl()?.let { it -> visitBmmInvariantDecl(it) }
    }

    override fun visitBmmFeatureGroup(ctx: BmmlParser.BmmFeatureGroupContext) {
        ctx.bmmFeatureDecl().forEach { it -> visitBmmFeatureDecl(it) }
    }

    override fun visitBmmAbstractProperty(ctx: BmmlParser.BmmAbstractPropertyContext) { }

    /**
     * bmmConstantDecl: SYM_CONSTANT bmmStaticId ':' typeId SYM_EQ elExpression ;
     */
    override fun visitBmmConstantDecl(ctx: BmmlParser.BmmConstantDeclContext) {
        visitElExpression(ctx.elExpression())
        (bmmClassBuildCtx.features[ctx] as BmmConstant).generator = elExpression.peek()
        popElExpression("visitBmmConstantDecl: POP")
    }

    /**
     * bmmSingletonDecl: SYM_SINGLETON bmmStaticId ':' typeId bmmStatementBlock? ;
     */
    override fun visitBmmSingletonDecl(ctx: BmmlParser.BmmSingletonDeclContext) {
        ctx.bmmStatementBlock()?.let { it -> visitBmmStatementBlock(it) }
    }

    /**
     * bmmPropertyDecl: (SYM_REF | SYM_PROPERTY) bmmFeatureName ( ':' | ':?' ) typeId ( SYM_ASSIGNMENT elExpression )? ;
     * The default value is built, but not yet kept.
     */
    override fun visitBmmPropertyDecl(ctx: BmmlParser.BmmPropertyDeclContext) {
        ctx.elExpression()?.let { it ->
            visitElExpression(it)
            popElExpression("visitBmmPropertyDecl: POP default value")
        }
    }

    /**
     * bmmRoutineDecl: SYM_ABSTRACT? ( bmmProcedureDecl | bmmFunctionDecl )  ;
     */
    override fun visitBmmRoutineDecl(ctx: BmmlParser.BmmRoutineDeclContext) {
        visitChildren(ctx)
        bmmRoutine = null
    }

    /**
     * bmmProcedureDecl: SYM_PROCEDURE bmmFeatureName bmmParamsDecl? bmmRoutineBody ;
     */
    override fun visitBmmProcedureDecl(ctx: BmmlParser.BmmProcedureDeclContext) {
        bmmRoutine = bmmClassBuildCtx.features[ctx] as BmmRoutine
        visitBmmRoutineBody(ctx.bmmRoutineBody())
    }

    /**
     * bmmFunctionDecl: SYM_FUNCTION bmmFeatureName bmmParamsDecl? ':' typeId bmmAliasBlock? ( bmmRoutineBody | bmmFunctionExpr ) ;
     */
    override fun visitBmmFunctionDecl(ctx: BmmlParser.BmmFunctionDeclContext) {
        bmmRoutine = bmmClassBuildCtx.features[ctx] as BmmRoutine
        ctx.bmmRoutineBody()?.let { it -> visitBmmRoutineBody(it) }
        ctx.bmmFunctionExpr()?.let { it -> visitBmmFunctionExpr(it) }
    }

    /**
     * bmmFunctionExpr: SYM_EQ elExpression ;
     */
    override fun visitBmmFunctionExpr(ctx: BmmlParser.BmmFunctionExprContext) {
        visitChildren(ctx)
        bmmFunction.definition = BmmFunctionExpression(elExpression.peek())
        popElExpression("visitBmmFunctionExpr")
    }

    // ---- Assertions ----

    /**
     * bmmRoutineAssertion: LC_ID ':' elExpression ';' ; the expression of the pre- or post-condition
     * created in pass 1.
     */
    override fun visitBmmRoutineAssertion(ctx: BmmlParser.BmmRoutineAssertionContext) {
        visitChildren(ctx)
        bmmClassBuildCtx.assertions[ctx]!!.expression = elExpression.peek()
        popElExpression("visitBmmRoutineAssertion: POP")
    }

    /**
     * bmmClassAssertion: LC_ID ':' elExpression ';' ; the expression of the invariant created in pass 1.
     */
    override fun visitBmmClassAssertion(ctx: BmmlParser.BmmClassAssertionContext) {
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmClassAssertion: ENTER ${ctx.text}" }

        bmmInvariantTaggedExpression = bmmClassBuildCtx.assertions[ctx]!!
        visitChildren(ctx)
        bmmInvariantTaggedExpression!!.expression = elExpression.peek()
        bmmInvariantTaggedExpression = null

        popElExpression("visitBmmClassAssertion: POP")

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmClassAssertion: EXIT" }
    }

    // ---- Statements and expressions ----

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
    override fun visitBmmAssertionStatement(ctx: BmmlParser.BmmAssertionStatementContext) {
        visitChildren(ctx)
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
        val funcCall = ElForAll(ElFunctionAgent(ElDefinitions.SYM_FOR_ALL_TEXT))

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
        funcCall.agent.openArgs.add(ctx.elVariableId().text)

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
        val funcCall = ElThereExists(ElFunctionAgent(ElDefinitions.SYM_THERE_EXISTS_TEXT))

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
        funcCall.agent.openArgs.add(ctx.elVariableId().text)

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
    override fun visitCardinality(ctx: BmmlParser.CardinalityContext) {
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
        // clear first: the nested primitiveValues rule (which repopulates this field) is not
        // visited at all for an empty list, so without this an empty '()' would silently pick up
        // whatever a previously-visited sibling list left behind.
        primitiveValues.clear()
        // the following will populate primitiveValues if the list is not empty
        visitChildren(ctx)

        val newList = BmmContainerValue(ctx.text)
        primitiveValues.forEach { it ->
            newList.addItem(it)
        }
        pushElExpression(ElLiteral(newList), "visitPrimitiveList: PUSH ${newList}")
    }

    override fun visitPrimitiveArray(ctx: BmmlParser.PrimitiveArrayContext) {
        primitiveValues.clear()
        visitChildren(ctx)
        val newList = BmmContainerValue(ctx.text)
        primitiveValues.forEach { it ->
            newList.addItem(it)
        }
        pushElExpression(ElLiteral(newList), "visitPrimitiveArray: PUSH ${newList}")

    }

    override fun visitPrimitiveSet(ctx: BmmlParser.PrimitiveSetContext) {
        primitiveValues.clear()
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
                // add at front, since on the stack it's reverse (last-pushed-first) order
                primitiveValues.add(0, elExpr.value as BmmPrimitiveValue)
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
     * the following will put a bunch of ElLiteral objects on the stack; if there is
     * nothing, the object will be empty
     */
    override fun visitIntegerValues(ctx: BmmlParser.IntegerValuesContext) {
        visitChildren(ctx)

        primitiveValues.clear()
        for (i in 1..ctx.integerValue().size) {
            val elExpr = elExpression.peek()
            if (elExpr is ElLiteral && elExpr.value is BmmIntegerValue) {
                // add at front, since on the stack it's reverse (last-pushed-first) order
                primitiveValues.add(0, elExpr.value as BmmPrimitiveValue)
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
                // add at front, since on the stack it's reverse (last-pushed-first) order
                primitiveValues.add(0, elExpr.value as BmmPrimitiveValue)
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

    override fun visitBooleanValue(ctx: BmmlParser.BooleanValueContext) {
        pushElExpression(ElLiteral(BmmBooleanValue(ctx.text)),
            "visitBooleanValue: PUSH boolean ${ctx.text}")
    }

    override fun visitBooleanValues(ctx: BmmlParser.BooleanValuesContext) {
        visitChildren(ctx)

        primitiveValues.clear()
        for (i in 1..ctx.booleanValue().size) {
            val elExpr = elExpression.peek()
            if (elExpr is ElLiteral && elExpr.value is BmmBooleanValue) {
                // add at front, since on the stack it's reverse (last-pushed-first) order
                primitiveValues.add(0, elExpr.value as BmmPrimitiveValue)
                popElExpression("visitBooleanValues: POP item")
            } else
                reportError (ctx, "item on Expression stack should be an ElLiteral item in a list")
        }
    }

    override fun visitCharacterValue(ctx: BmmlParser.CharacterValueContext) {
        pushElExpression(ElLiteral(BmmCharacterValue(ctx.text)),
            "visitCharacterValue: PUSH character ${ctx.text}")
    }

    override fun visitCharacterValues(ctx: BmmlParser.CharacterValuesContext) {
        visitChildren(ctx)

        primitiveValues.clear()
        for (i in 1..ctx.characterValue().size) {
            val elExpr = elExpression.peek()
            if (elExpr is ElLiteral && elExpr.value is BmmCharacterValue) {
                // add at front, since on the stack it's reverse (last-pushed-first) order
                primitiveValues.add(0, elExpr.value as BmmPrimitiveValue)
                popElExpression("visitCharacterValues: POP item")
            } else
                reportError (ctx, "item on Expression stack should be an ElLiteral item in a list")
        }
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateValue(ctx: BmmlParser.DateValueContext) {
        pushElExpression(ElLiteral(BmmDateValue(ctx.text)),
            "visitDateValue: PUSH date ${ctx.text}")
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateValues(ctx: BmmlParser.DateValuesContext) {
        visitChildren(ctx)

        primitiveValues.clear()
        for (i in 1..ctx.dateValue().size) {
            val elExpr = elExpression.peek()
            if (elExpr is ElLiteral && elExpr.value is BmmDateValue) {
                primitiveValues.add(0, elExpr.value as BmmPrimitiveValue)
                popElExpression("visitDateValues: POP item")
            }
            else
                reportError(ctx, "item on Expression stack should be an ElLiteral item in a list")
        }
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
        pushElExpression(ElLiteral(BmmTimeValue(ctx.text)),
            "visitTimeValue: PUSH time ${ctx.text}")
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitTimeValues(ctx: BmmlParser.TimeValuesContext) {
        visitChildren(ctx)

        primitiveValues.clear()
        for (i in 1..ctx.timeValue().size) {
            val elExpr = elExpression.peek()
            if (elExpr is ElLiteral && elExpr.value is BmmTimeValue) {
                primitiveValues.add(0, elExpr.value as BmmPrimitiveValue)
                popElExpression("visitTimeValues: POP item")
            } else
                reportError(ctx, "item on Expression stack should be an ElLiteral item in a list")
        }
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
        pushElExpression(ElLiteral(BmmDateTimeValue(ctx.text)),
            "visitDateTimeValue: PUSH datetime ${ctx.text}")
    }

    /**
     * The default implementation returns the result of calling [visitChildren] on [ctx].
     */
    override fun visitDateTimeValues(ctx: BmmlParser.DateTimeValuesContext) {
        visitChildren(ctx)

        primitiveValues.clear()
        for (i in 1..ctx.dateTimeValue().size) {
            val elExpr = elExpression.peek()
            if (elExpr is ElLiteral && elExpr.value is BmmDateTimeValue) {
                primitiveValues.add(0, elExpr.value as BmmPrimitiveValue)
                popElExpression("visitDateTimeValues: POP item")
            }
            else
                reportError(ctx, "item on Expression stack should be an ElLiteral item in a list")
        }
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
        for (i in 1..ctx.durationValue().size) {
            val elExpr = elExpression.peek()
            if (elExpr is ElLiteral && elExpr.value is BmmDurationValue) {
                primitiveValues.add(0, elExpr.value as BmmPrimitiveValue)
                popElExpression("visitDurationValues: POP item")
            }
            else
                reportError(ctx,"item on Expression stack should be an ElLiteral item in a list")
        }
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
    override fun visitTermCodeValues(ctx: BmmlParser.TermCodeValuesContext) {
        visitChildren(ctx)
    }

    // ---- Expression building state ----

    /** The invariant whose expression is being built; null in a routine. */
    private var bmmInvariantTaggedExpression: BmmTaggedExpression? = null

    private var primitiveValues: MutableList<BmmPrimitiveValue> = mutableListOf()

    private val elExpression: Stack<ElExpression> = Stack<ElExpression>()

    private var elExpressionStackDebugIndent: Int = 0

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
}
