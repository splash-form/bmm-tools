package org.splashform.bmmCompiler

import org.splashform.elModel.expression.ElTerminal
import org.splashform.elModel.decision.ElConditionalExpression
import org.splashform.elModel.decision.ElConditionChain
import elModel.metaModel.reference.ElForAll
import elModel.metaModel.reference.ElThereExists
import org.antlr.v4.kotlinruntime.ParserRuleContext
import org.antlr.v4.kotlinruntime.tree.TerminalNode
import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.feature.BmmAbstractProperty
import org.splashform.bmmModel.metaModel.feature.BmmConstant
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.feature.BmmLocal
import org.splashform.bmmModel.metaModel.feature.BmmProperty
import org.splashform.bmmModel.metaModel.feature.BmmSelf
import org.splashform.bmmModel.metaModel.feature.BmmStatic
import org.splashform.bmmModel.metaModel.feature.BmmSuper
import org.splashform.bmmModel.metaModel.feature.BmmVariable
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaModel.metaClass.BmmSimpleClass
import org.splashform.bmmModel.metaModel.type.BmmContainerType
import org.splashform.bmmModel.metaModel.type.BmmGenericType
import org.splashform.bmmModel.metaModel.type.BmmIndexedContainerType
import org.splashform.bmmModel.metaModel.feature.BmmOperator
import org.splashform.bmmModel.metaModel.feature.BmmRoutine
import org.splashform.bmmModel.metaModel.feature.BmmTaggedExpression
import org.splashform.bmmModel.metaModel.statement.BmmAssignment
import org.splashform.bmmModel.metaModel.statement.BmmFunctionExpression
import org.splashform.bmmModel.metaModel.statement.BmmRoutineDefinition
import org.splashform.bmmModel.metaModel.type.BmmModelType
import org.splashform.bmmModel.metaModel.type.BmmParameterType
import org.splashform.bmmModel.metaModel.type.BmmProcedureType
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.bmmModel.metaModel.value.BmmBooleanValue
import org.splashform.bmmModel.metaModel.value.BmmCharacterValue
import org.splashform.bmmModel.metaModel.value.BmmArrayValue
import org.splashform.bmmModel.metaModel.value.BmmContainerValue
import org.splashform.bmmModel.metaModel.value.BmmListValue
import org.splashform.bmmModel.metaModel.value.BmmSetValue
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
import org.splashform.elModel.expression.ElSimple
import org.splashform.elModel.expression.ElIsA
import org.splashform.elModel.expression.ElMatches
import org.splashform.elModel.expression.ElOperator
import org.splashform.elModel.expression.ElPredicate
import org.splashform.elModel.expression.ElTuple
import org.splashform.elModel.expression.ElTupleItem
import org.splashform.elModel.expression.ElUnaryOperator
import org.splashform.elModel.expression.ElValueGenerator
import org.splashform.elModel.reference.ElLambdaCall
import org.splashform.elModel.reference.ElReadonlyVariableRef
import org.splashform.elModel.reference.ElTypeRef
import org.splashform.elModel.reference.ElVariableRef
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
        classFeatures = bmmClassBuildCtx.bmmClass.type.flatFeatures
        ctx.bmmFeatureGroup().forEach { it -> visitBmmFeatureGroup(it) }
        ctx.bmmInvariantDecl()?.let { it -> visitBmmInvariantDecl(it) }
    }

    /**
     * bmmEnumDecl: SYM_ENUMERATION classNameDecl bmmEnumBaseDecl bmmEnumValueGroup bmmFeatureGroup* ;
     * the features after its values.
     */
    override fun visitBmmEnumDecl(ctx: BmmlParser.BmmEnumDeclContext) {
        bmmClassBuildCtx = bmmModelBuildContext.bmmEnumAstContext(ctx.classNameDecl().simpleTypeName().text)!!.classBuildCtx
        classFeatures = bmmClassBuildCtx.bmmClass.type.flatFeatures
        ctx.bmmFeatureGroup().forEach { it -> visitBmmFeatureGroup(it) }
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
        narrowings.clear()
        visitChildren(ctx)
        bmmFunction.definition = BmmFunctionExpression(elExpression.peek())
        popElExpression("visitBmmFunctionExpr")
    }

    // ---- Assertions ----

    /**
     * bmmPrecondBlock: SYM_PRECOND bmmRoutineAssertion+ ; `Result` is not valid in a pre-condition.
     */
    override fun visitBmmPrecondBlock(ctx: BmmlParser.BmmPrecondBlockContext) {
        inPrecondition = true
        visitChildren(ctx)
        inPrecondition = false
    }

    /**
     * bmmRoutineAssertion: LC_ID ':' elExpression ';' ; the expression of the pre- or post-condition
     * created in pass 1.
     */
    override fun visitBmmRoutineAssertion(ctx: BmmlParser.BmmRoutineAssertionContext) {
        narrowings.clear()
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
        narrowings.clear()
        visitChildren(ctx)
        bmmInvariantTaggedExpression!!.expression = elExpression.peek()
        bmmInvariantTaggedExpression = null

        popElExpression("visitBmmClassAssertion: POP")

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitBmmClassAssertion: EXIT" }
    }

    // ---- Statements and expressions ----

    /**
     * bmmStatementBlock: SYM_DO bmmStatement+ ; the body of the routine, a [BmmRoutineDefinition]
     * of the statements built (so far, the assignments: see [visitBmmAssignment]).
     */
    override fun visitBmmStatementBlock(ctx: BmmlParser.BmmStatementBlockContext) {
        val routine = bmmRoutine
        routineDefinition = routine?.let { it -> BmmRoutineDefinition().also { definition -> it.definition = definition } }
        visitChildren(ctx)
        routineDefinition = null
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
     * bmmAssignment: elValueGenerator SYM_ASSIGNMENT elExpression ';' ; a [BmmAssignment] of the
     * expression (source) to the value generator (target), both built on the stack, added to the
     * body of the routine ([routineDefinition]).
     */
    override fun visitBmmAssignment(ctx: BmmlParser.BmmAssignmentContext) {
        // each of the target and the source pushes one expression, unless it has a part not built yet
        val depth = elExpression.size
        visit(ctx.elValueGenerator())
        val target = if (elExpression.size == depth + 1) elExpression.peek() as? ElValueGenerator else null
        val sourceDepth = elExpression.size
        visit(ctx.elExpression())
        val source = if (elExpression.size == sourceDepth + 1) elExpression.peek() else null
        while (elExpression.size > depth)
            popElExpression("visitBmmAssignment")
        val definition = routineDefinition ?: return
        when {
            target == null || source == null ->
                Logger.debug { "assignment not built (a part of it is not built yet): ${ctx.text}" }
            else -> definition.body.add(BmmAssignment().also { it ->
                it.target = target
                it.source = source
            })
        }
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
        foldBinaryOperands(opSymbol, methodTag)
    }

    /**
     * The logical operators `∧`, `∨`/`⊻` and `⇒`, as [visitElExprBinaryOp], each of whose [operands]
     * is built assuming what the operands before it tell of the types of value generators, where
     * it is evaluated only if they do ([assumeTypeTests]); the assumptions end with the operator.
     */
    private fun visitElExprLogicalOp(operands: List<ParserRuleContext>, opSymbol: List<TerminalNode>, methodTag: String) {
        val enclosing = narrowings.toMap()
        operands.forEachIndexed { i, operand ->
            visit(operand)
            if (i < opSymbol.size)
                assumeTypeTests(opSymbol[i], i, elExpression.peek(), enclosing)
        }
        narrowings.clear()
        narrowings.putAll(enclosing)
        foldBinaryOperands(opSymbol, methodTag)
    }

    /**
     * Add to [narrowings] the types the operand after [operator], the [index]th operator, may
     * assume of value generators, from [operand], the one before it (with those before it, the
     * operators folding left): after `∧`, the type tests true if [operand] is; after `∨`, those
     * true if it is false (`¬(x is_a T) ∨ x.f`); after the first `⇒`, those true if its antecedent
     * is. After `⊻`, or a second `⇒` (`(a ⇒ b) ⇒ c`), only those of the [enclosing] expression.
     */
    private fun assumeTypeTests(operator: TerminalNode, index: Int, operand: ElExpression, enclosing: Map<String, BmmType>) {
        when {
            isOperator(operator.text, ElDefinitions.SYM_AND_SYMBOL) -> narrowings.putAll(typeTestsIfTrue(operand))
            isOperator(operator.text, ElDefinitions.SYM_OR_SYMBOL) -> narrowings.putAll(typeTestsIfFalse(operand))
            isOperator(operator.text, ElDefinitions.SYM_IMPLIES_SYMBOL) && index == 0 -> narrowings.putAll(typeTestsIfTrue(operand))
            else -> {
                narrowings.clear()
                narrowings.putAll(enclosing)
            }
        }
    }

    /**
     * The types of value generators that hold if [expr] is true, by reference form: that of a
     * type test ([ElIsA]) whose type is known, and those of the operands of a conjunction, or
     * those that hold if the operand of a negation is false.
     */
    private fun typeTestsIfTrue(expr: ElExpression): Map<String, BmmType> = when {
        expr is ElIsA && expr.operand.isResolved && !isPlaceholder(expr.testedType) -> mapOf(expr.operand.reference() to expr.testedType)
        expr is ElBinaryOperator && isOperator(expr, ElDefinitions.SYM_AND_SYMBOL) -> typeTestsIfTrue(expr.leftOperand) + typeTestsIfTrue(expr.rightOperand)
        expr is ElUnaryOperator && isOperator(expr, ElDefinitions.SYM_NOT_SYMBOL) -> typeTestsIfFalse(expr.operand)
        else -> emptyMap()
    }

    /**
     * The types of value generators that hold if [expr] is false: those that hold if the operand
     * of a negation is true, and those of the operands of a disjunction.
     */
    private fun typeTestsIfFalse(expr: ElExpression): Map<String, BmmType> = when {
        expr is ElUnaryOperator && isOperator(expr, ElDefinitions.SYM_NOT_SYMBOL) -> typeTestsIfTrue(expr.operand)
        expr is ElBinaryOperator && isOperator(expr, ElDefinitions.SYM_OR_SYMBOL) -> typeTestsIfFalse(expr.leftOperand) + typeTestsIfFalse(expr.rightOperand)
        else -> emptyMap()
    }

    /** True if [operator] is spelt as any spelling of [symbol]. */
    private fun isOperator(operator: ElOperator, symbol: String): Boolean =
        operator.operator.symbols.any { it -> isOperator(it, symbol) }

    /** True if [spelling] is a spelling of the operator [symbol]. */
    private fun isOperator(spelling: String, symbol: String): Boolean = spelling in ElDefinitions.operatorSpellings(symbol)

    /**
     * Fold the operands of the operators [opSymbol], on the stack, into a binary operator
     * expression ([visitElExprBinaryOp]).
     */
    private fun foldBinaryOperands(opSymbol: List<TerminalNode>, methodTag: String) {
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
            accumulator = binaryOperator(opSymbol[i], accumulator, operands[i + 1])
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
            val newElUnop = unaryOperator(symNot, elExpression.peek())
            popElExpression("visitElExprNot(1): POP operand")

            // push the new expr for subsequent use
            pushElExpression(newElUnop, "visitElExprNot(2): PUSH unop ${newElUnop.operator}")

            Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElExprNot(3): EXIT - built ${elExpression.peek()}" }
        }
    }

    override fun visitElExprAnd(ctx: BmmlParser.ElExprAndContext) =
        visitElExprLogicalOp(ctx.elExprEquality(), ctx.SYM_AND(), "visitElExprAnd")

    override fun visitElExprOr(ctx: BmmlParser.ElExprOrContext) =
        visitElExprLogicalOp(ctx.elExprAnd(), ctx.elOrBinop().map { ctx -> ctx.getChild(0) as TerminalNode }, "visitElExprOr")

    override fun visitElExprImplies(ctx: BmmlParser.ElExprImpliesContext) =
        visitElExprLogicalOp(ctx.elExprOr(), ctx.SYM_IMPLIES(), "visitElExprImplies")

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
     * elExprMatches: elValueGenerator SYM_MATCHES '{' cInlinePrimitiveObject '}' ; built as an
     * [ElMatches] of the value generator (a Boolean); the constraint is not built yet.
     */
    override fun visitElExprMatches(ctx: BmmlParser.ElExprMatchesContext) {
        val matches = ElMatches(buildValueGenerator(ctx.elValueGenerator()))
        pushElExpression(matches, "visitElExprMatches: PUSH ${matches.operand.reference()} matches")
    }

    /**
     * elExprIsA: elValueGenerator SYM_INHERIT typeId ; built as an [ElIsA] of the value generator
     * (a Boolean). The operands evaluated only if the test passes may assume the value generator
     * to be of the type tested ([visitElExprLogicalOp]): references to it there (of the same
     * [ElValueGenerator.reference] form, e.g. `function` in
     * `function is_a DV_CODED_TEXT ⇒ … function.defining_code`) are of that type ([narrowings]). A
     * type unrelated to the value generator's type is reported (the test is always false); a type
     * not found (reported by the type visitor) is tested, but not assumed.
     */
    override fun visitElExprIsA(ctx: BmmlParser.ElExprIsAContext) {
        val operand = buildValueGenerator(ctx.elValueGenerator())
        val testedType = buildType { visitTypeId(ctx.typeId()) } ?: BmmBuiltins.anyType
        val isA = ElIsA(operand, testedType)
        if (!isPlaceholder(testedType))
            checkTypeTest(ctx, isA)
        pushElExpression(isA, "visitElExprIsA: PUSH $isA")
    }

    /**
     * Report the type tested by [isA] if unrelated by inheritance to the type of its operand (if
     * known).
     */
    private fun checkTypeTest(ctx: ParserRuleContext, isA: ElIsA) {
        val operandType = isA.operand.knownType() ?: return
        val operandClass = classOf(operandType)
        val testedClass = classOf(isA.testedType)
        val related = operandClass == null || testedClass == null || operandClass.name == testedClass.name ||
            testedClass.hasAncestor(operandClass.name) || operandClass.hasAncestor(testedClass.name)
        if (!related)
            reportWarning(ctx, "'${isA.operand.reference()}' is of type ${operandType.typeName}, unrelated to ${isA.testedType.typeName}; the test is always false")
    }

    /**
     * The class of [type], or of the effective type of a parameter type; null for another type.
     */
    private fun classOf(type: BmmType): BmmClass? = when (type) {
        is BmmParameterType -> (type.effectiveType as? BmmModelType)?.definingClass
        is BmmModelType -> type.definingClass
        else -> null
    }

    /**
     * [ref] with the type of a type test of it earlier in the expression ([narrowings]), if any.
     */
    private fun narrowed(ref: ElValueGenerator): ElValueGenerator {
        if (ref.isResolved)
            narrowings[ref.reference()]?.let { it -> ref.narrowedType = it }
        return ref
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
     * built operator's precedence (if an operator) as explicitly overridden (mirrors the old elBooleanLeafParen /
     * elArithmeticLeafParen behaviour).
     */
    override fun visitElExprParen(ctx: BmmlParser.ElExprParenContext) {
        visitChildren(ctx)

        // on another expression, e.g. a type test `¬(x is_a T)`, the parentheses change nothing
        (elExpression.peek() as? ElOperator)?.precedenceOverridden = true
    }

    /**
     * Build a unary operator expression representing ∃expr
     */
    override fun visitElExprVoidComparison(ctx: BmmlParser.ElExprVoidComparisonContext) {
        visitChildren(ctx)

        val newElUnop = unaryOperator(ctx.SYM_THERE_EXISTS()!!, elExpression.peek())
        popElExpression("visitElVoidComparison(1): POP operand")

        // push the new expr for subsequent use
        pushElExpression(newElUnop, "visitElVoidComparison(2): PUSH unop ${newElUnop.operator}")

        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "visitElVoidComparison(3): EXIT - built ${elExpression.peek()}" }
    }

    /**
     * Parsed form:
     *
     *     SYM_FOR_ALL elVariableId ':' elValueGenerator '¦' elExpression
     *
     * built as `elValueGenerator.for_all (agent elExpression)`.
     */
    override fun visitElExprForAll(ctx: BmmlParser.ElExprForAllContext) {
        val funcCall = ElForAll(ElFunctionAgent(ElDefinitions.SYM_FOR_ALL_TEXT))
        buildQuantifier(funcCall, ctx.elVariableId(), ctx.elValueGenerator(), ctx.elExpression())
        pushElExpression(funcCall, "visitElExprForAll: PUSH ${funcCall.name}")
    }

    /**
     * Parsed form:
     *
     *     SYM_THERE_EXISTS elVariableId ':' elValueGenerator '¦' elExpression
     *
     * built as `elValueGenerator.there_exists (agent elExpression)`.
     */
    override fun visitElExprThereExists(ctx: BmmlParser.ElExprThereExistsContext) {
        val funcCall = ElThereExists(ElFunctionAgent(ElDefinitions.SYM_THERE_EXISTS_TEXT))
        buildQuantifier(funcCall, ctx.elVariableId(), ctx.elValueGenerator(), ctx.elExpression())
        pushElExpression(funcCall, "visitElExprThereExists: PUSH ${funcCall.name}")
    }

    /**
     * Builds the `∀`/`∃` [funcCall]: first its scoper, the container ([containerCtx]), then its
     * body ([bodyCtx]), in which the variable ([varCtx]) is in scope, bound to the item type of the
     * container. Its agent is bound to the container's function of the same name (`for_all`,
     * `there_exists`), if it has one.
     */
    private fun buildQuantifier(funcCall: ElFunctionCall, varCtx: BmmlParser.ElVariableIdContext,
                                containerCtx: BmmlParser.ElValueGeneratorContext, bodyCtx: BmmlParser.ElExpressionContext) {
        val container = buildValueGenerator(containerCtx)
        funcCall.scoper = container

        val containerType = typeOf(container)
        val itemType = containerType?.let { it -> itemTypeOf(it) }
        if (containerType != null) {
            if (itemType == null)
                reportError(containerCtx, "${funcCall.name} over '${container.reference()}', of type ${containerType.typeName}, not a container")
            (featuresOf(containerType)[funcCall.name] as? BmmFunction)?.let { it -> funcCall.agent.definition = it }
        }

        val varName = varCtx.text
        boundVariables.addLast(Pair(varName, itemType?.let { it -> BmmLocal(varName, it) }))
        visitElExpression(bodyCtx)
        boundVariables.removeLast()

        funcCall.agent.closedArgs = ElTuple(listOf(ElTupleItem(elExpression.peek())))
        funcCall.agent.openArgs.add(varName)
        popElExpression("buildQuantifier: POP ${funcCall.name} body")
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

    // ---- Operators: bound to the functions they alias ----

    private fun binaryOperator(token: TerminalNode, left: ElExpression, right: ElExpression): ElBinaryOperator {
        val operator = ElBinaryOperator(BmmOperator(listOf(token.text)), left, right)
        bindOperator(token, operator, left, listOf(right))
        return operator
    }

    private fun unaryOperator(token: TerminalNode, operand: ElExpression): ElUnaryOperator {
        val operator = ElUnaryOperator(BmmOperator(listOf(token.text)), operand)
        bindOperator(token, operator, operand, emptyList())
        return operator
    }

    /**
     * Binds [operator], spelt [token], to the function of the type of [target] (its left operand,
     * or only one) aliased by any spelling of the token, with as many parameters as [args] (none
     * for a prefix operator, which tells unary from binary `-`), called on [target] with [args];
     * else to the built-in function of that alias ([BmmBuiltinOperators]: `=`, `≠`, `∃`), valid
     * whatever the type of [target]. Not bound, and warned, if neither has one and the type of
     * [target] is known; silently if not known.
     */
    private fun bindOperator(token: TerminalNode, operator: ElOperator, target: ElExpression, args: List<ElExpression>) {
        val symbol = token.text
        val targetType = typeOf(target)
        val function = targetType?.let { it -> operatorFunction(it, symbol, args.size) }
            ?: bmmModelBuildContext.builtinOperators.function(symbol, args.size)
        when {
            function != null -> {
                val call = ElFunctionCall(function.name, ElFunctionAgent(function.name))
                call.agent.definition = function
                call.agent.closedArgs = ElTuple(args.map { it -> ElTupleItem(it) })
                operator.call = call
            }
            targetType != null -> {
                val position = if (args.isEmpty()) "prefix" else "infix"
                reportError(token, "no $position operator '$symbol' in type ${targetType.typeName}")
            }
        }
    }

    /**
     * The function of [type] aliased by any spelling of the operator [symbol], with [arity]
     * parameters, if any.
     */
    private fun operatorFunction(type: BmmType, symbol: String, arity: Int): BmmFunction? {
        val index = operatorIndexes.getOrPut(type.typeName) {
            featuresOf(type).values.filterIsInstance<BmmFunction>().flatMap { function ->
                function.operatorDefinition?.symbols?.map { it -> Pair(Pair(it, function.parameters.size), function) } ?: emptyList()
            }.toMap()
        }
        return ElDefinitions.operatorSpellings(symbol).firstNotNullOfOrNull { it -> index[Pair(it, arity)] }
    }

    /**
     * The model's type for the type of a [literal], a [BmmBuiltins] placeholder (a featureless
     * class, not in the model), if the model has a class of that name, or of one of its other
     * names ([LITERAL_TYPE_NAMES]: openEHR's `Real`, `Iso8601_date` etc.). A container literal
     * (its items already typed) is of the model's container class of its kind (e.g. `Set<V>`)
     * if there is one, else of the placeholder's, over the type of its items: `Set<String>`.
     */
    private fun modelTyped(literal: ElLiteral) {
        when (val value = literal.value) {
            is BmmPrimitiveValue -> {
                val names = LITERAL_TYPE_NAMES[value.bmmType.typeName] ?: listOf(value.bmmType.typeName)
                val modelClass = names.firstNotNullOfOrNull { it -> bmmModelBuildContext.bmmClass(it) } as? BmmSimpleClass
                modelClass?.let { it -> value.bmmType = it.type }
            }
            is BmmContainerValue -> {
                val placeholderClass = value.bmmType.containerClass
                val modelClass = bmmModelBuildContext.bmmClass(placeholderClass.name) as? BmmGenericClass
                value.typeOver(modelClass ?: placeholderClass)
            }
            else -> {}
        }
    }

    // ---- References: built resolved, in the scope of the expression ----

    /**
     * elValueGenerator: SYM_SELF | elBareRef | elScopedFeatureRef ; leaves the reference built on
     * the elExpression stack.
     */
    override fun visitElValueGenerator(ctx: BmmlParser.ElValueGeneratorContext) {
        val ref = buildValueGenerator(ctx)
        pushElExpression(ref, "visitElValueGenerator: PUSH $ref")
    }

    override fun visitElBareRef(ctx: BmmlParser.ElBareRefContext) {
        val ref = buildBareRef(ctx, null)
        pushElExpression(ref, "visitElBareRef: PUSH $ref")
    }

    /**
     * Also reached directly from a local declaration (bmmVariableDecl).
     */
    override fun visitElInstantiableRef(ctx: BmmlParser.ElInstantiableRefContext) {
        val ref = buildInstantiableRef(ctx, null)
        pushElExpression(ref, "visitElInstantiableRef: PUSH $ref")
    }

    override fun visitElScopedFeatureRef(ctx: BmmlParser.ElScopedFeatureRefContext) {
        val ref = buildScopedRef(ctx)
        pushElExpression(ref, "visitElScopedFeatureRef: PUSH $ref")
    }

    private fun buildValueGenerator(ctx: BmmlParser.ElValueGeneratorContext): ElValueGenerator = when {
        ctx.SYM_SELF() != null -> selfRef()
        ctx.elScopedFeatureRef() != null -> buildScopedRef(ctx.elScopedFeatureRef()!!)
        else -> buildBareRef(ctx.elBareRef()!!, null)
    }

    /**
     * elScopedFeatureRef: elScopedFeatureRef '.' elBareRef | elTopScoper '.' elBareRef ;
     * recursively: the reference to the left, the scoper, is built first, then the name on the
     * right is looked up in the features of the scoper's type. A chain headed by `super`
     * (`super.type_signature`) refers to the features of an ancestor of the class ([superRef]).
     */
    private fun buildScopedRef(ctx: BmmlParser.ElScopedFeatureRefContext): ElValueGenerator {
        val topScoper = ctx.elTopScoper()
        val scoper = when {
            topScoper == null -> buildScopedRef(ctx.elScopedFeatureRef()!!)
            isSuperScoper(topScoper) -> superRef(topScoper, bareRefName(ctx.elBareRef()))
            else -> buildScoper(topScoper)
        }
        return buildBareRef(ctx.elBareRef(), scoper)
    }

    /**
     * True if [ctx] is `super`, not a variable or feature of that name.
     */
    private fun isSuperScoper(ctx: BmmlParser.ElTopScoperContext): Boolean =
        ctx.elInstantiableRef()?.elVariableId()?.text == SUPER_CALL && variableRef(SUPER_CALL) == null && SUPER_CALL !in classFeatures

    /** The name of the feature of [ctx]. */
    private fun bareRefName(ctx: BmmlParser.ElBareRefContext): String =
        ctx.elFunctionCall()?.elLcId()?.text ?: ctx.elConstantId()?.text ?: ctx.elInstantiableRef()!!.text

    /**
     * `super` heading a chain: the current object as an instance of the (flat) ancestor of the
     * class that has [featureName], else of its first ancestor; an error if it has none.
     */
    private fun superRef(ctx: ParserRuleContext, featureName: String): ElValueGenerator {
        val ref = ElReadonlyVariableRef(SUPER_CALL)
        val bmmClass = bmmClassBuildCtx.bmmClass
        val parents = bmmClass.inheritanceParents.values
        val parent = parents.firstOrNull { it -> featureName in it.flatFeatures } ?: parents.firstOrNull()
        when (parent) {
            null -> reportError(ctx, "'$SUPER_CALL' in class ${bmmClass.name}, which has no ancestors")
            else -> ref.definition = BmmSuper(parent)
        }
        return ref
    }

    /**
     * elTopScoper: elInstantiableRef | elFunctionCall | simpleTypeNameOrConstantId | genericTypeId
     * | primitiveStructure ; the head of a chain: a reference in the scope of the expression, a
     * class or constant (`PROPORTION_KIND.pk_ratio`, `Terminology_id_openehr.value`), a generic
     * type (`List<String>.x`), or a literal structure (`{"a", "b"}.has(x)`).
     */
    private fun buildScoper(ctx: BmmlParser.ElTopScoperContext): ElSimple = when {
        ctx.simpleTypeNameOrConstantId() != null -> buildTypeNameOrConstantRef(ctx.simpleTypeNameOrConstantId()!!)
        ctx.genericTypeId() != null -> buildGenericTypeRef(ctx.genericTypeId()!!)
        ctx.primitiveStructure() != null -> buildLiteral(ctx.primitiveStructure()!!)
        ctx.elFunctionCall() != null -> buildFunctionCall(ctx.elFunctionCall()!!, null)
        else -> buildInstantiableRef(ctx.elInstantiableRef()!!, null)
    }

    /**
     * simpleTypeNameOrConstantId: UC_ID ; a name heading a chain, which is a class of the model if
     * one has that name (the classes are all known by now), else a constant in the scope of the
     * expression.
     */
    private fun buildTypeNameOrConstantRef(ctx: BmmlParser.SimpleTypeNameOrConstantIdContext): ElValueGenerator {
        val name = ctx.text
        val bmmClass = bmmModelBuildContext.bmmClass(name)
        return when {
            bmmClass != null -> ElTypeRef(bmmClass.type.typeName, bmmClass.type)
            else -> buildNameRef(ctx, name, null, true)
        }
    }

    /**
     * The literal of [ctx], built by its visitor on the elExpression stack, from which it is taken.
     */
    private fun buildLiteral(ctx: BmmlParser.PrimitiveStructureContext): ElSimple {
        visit(ctx)
        val literal = elExpression.peek() as ElSimple
        popElExpression("buildLiteral: POP $literal")
        return literal
    }

    /**
     * A generic type as the head of a chain; if not a type (reported by [visitGenericTypeId],
     * which builds a placeholder), an unresolved reference.
     */
    private fun buildGenericTypeRef(ctx: BmmlParser.GenericTypeIdContext): ElValueGenerator {
        val type = buildType { visitGenericTypeId(ctx) }
        return when {
            type != null && !isPlaceholder(type) -> ElTypeRef(type.typeName, type)
            else -> ElStaticRef(ctx.text)
        }
    }

    /**
     * The type built on the type stack by [visitType], a visit of a type id, taken from it: a
     * placeholder ([isPlaceholder]) if not a type of the model (reported by the type visitor).
     */
    private fun buildType(visitType: () -> Unit): BmmType? {
        val depth = bmmType.size
        visitType()
        val type = if (bmmType.size > depth) bmmType.peek().also { it -> popBmmType("buildType: POP ${it.typeName}") } else null
        return type
    }

    /**
     * elBareRef: elInstantiableRef | elFunctionCall | elConstantId ; [scoper] is the reference to
     * its left in a chain, null if unscoped.
     */
    private fun buildBareRef(ctx: BmmlParser.ElBareRefContext, scoper: ElSimple?): ElValueGenerator = when {
        ctx.elFunctionCall() != null -> buildFunctionCall(ctx.elFunctionCall()!!, scoper)
        ctx.elConstantId() != null -> buildNameRef(ctx, ctx.elConstantId()!!.text, scoper, true)
        else -> buildInstantiableRef(ctx.elInstantiableRef()!!, scoper)
    }

    /**
     * elInstantiableRef: SYM_RESULT | elBoundVariableId | elVariableId ;
     */
    private fun buildInstantiableRef(ctx: BmmlParser.ElInstantiableRefContext, scoper: ElSimple?): ElValueGenerator = when {
        ctx.SYM_RESULT() != null -> resultRef(ctx, scoper)
        // a variable bound to a data source ($xxx): not resolved yet
        ctx.elBoundVariableId() != null -> ElWritableVariableRef(ctx.elBoundVariableId()!!.text)
        else -> buildNameRef(ctx, ctx.elVariableId()!!.text, scoper, false)
    }

    /**
     * A name without arguments. Unscoped: a `∀`/`∃` variable, a parameter or local of the routine,
     * or a feature of the flat class; scoped: a feature of the scoper's type. Built as the kind
     * of reference the name resolves to, with its definition: a function of no arguments written
     * without brackets is a call (uniform access); a lower-case constant is a static reference.
     * In a function, `super`, not a feature, is a call of its precursor with no arguments (see
     * [superCall]). `self`, not a feature, is taken as `Self`, with a warning. A name not resolved is warned (unless its scoper is itself not
     * resolved), and built unresolved: a static reference for a [isConstantId], else a property
     * reference.
     */
    private fun buildNameRef(ctx: ParserRuleContext, name: String, scoper: ElSimple?, isConstantId: Boolean): ElValueGenerator =
        narrowed(resolveNameRef(ctx, name, scoper, isConstantId))

    private fun resolveNameRef(ctx: ParserRuleContext, name: String, scoper: ElSimple?, isConstantId: Boolean): ElValueGenerator {
        if (scoper == null)
            variableRef(name)?.let { it -> return it }

        val scope = lookupScope(scoper) ?: return unresolvedRef(name, scoper, isConstantId)
        val feature = scope.features[name]
        return when {
            feature != null -> featureRef(ctx, name, feature, scoper, scope)
            scoper == null && name == SUPER_CALL && bmmRoutine is BmmFunction ->
                superCall(ctx, ElTuple(listOf()), scope)
            scoper == null && name == SELF_LOWER_CASE -> {
                reportWarning(ctx, "'$SELF_LOWER_CASE' is not a feature of ${scope.description}; did you mean '$SYM_SELF'?")
                selfRef()
            }
            scoper == null && name == RESULT_LOWER_CASE -> {
                reportWarning(ctx, "'$RESULT_LOWER_CASE' is not a feature of ${scope.description}; did you mean '$SYM_RESULT'?")
                selfRef()
            }
            else -> {
                reportError(ctx, "no feature '$name' in ${scope.description}")
                unresolvedRef(name, scoper, isConstantId)
            }
        }
    }

    /**
     * The reference to [feature], found for [name] in [scope] (scoped by [scoper]): a property, a
     * constant or singleton, or a call of a function of no arguments.
     */
    private fun featureRef(ctx: ParserRuleContext, name: String, feature: BmmFeature, scoper: ElSimple?, scope: FeatureScope): ElValueGenerator {
        val ref: ElFeatureRef = when (feature) {
            is BmmProperty, is BmmAbstractProperty -> ElPropertyRef(name).also { it -> it.definition = feature }
            is BmmStatic -> ElStaticRef(name).also { it -> it.definition = feature }
            is BmmFunction -> functionCall(ctx, name, feature, ElTuple(listOf()), scope)
            else -> {
                reportWarning(ctx, "'$name' in ${scope.description} is a procedure, not valid in an expression")
                ElPropertyRef(name)
            }
        }
        ref.scoper = scoper
        return ref
    }

    /**
     * elFunctionCall: elLcId '(' elArgsList? ')' ; the arguments are built in the scope of the
     * expression (not in that of [scoper]), then the function is looked up in the features of
     * the scope. A routine parameter or local (or bound variable) of the name, of function type,
     * is called instead ([lambdaCall]). In a function, `super (…)`, not a feature, is a call of
     * its precursor (see [superCall]).
     */
    private fun buildFunctionCall(ctx: BmmlParser.ElFunctionCallContext, scoper: ElSimple?): ElValueGenerator =
        narrowed(resolveFunctionCall(ctx, scoper))

    private fun resolveFunctionCall(ctx: BmmlParser.ElFunctionCallContext, scoper: ElSimple?): ElValueGenerator {
        val name = ctx.elLcId().text
        val args = buildArgs(ctx.elArgsList())
        if (scoper == null)
            (variableRef(name) as? ElVariableRef)?.let { it -> return lambdaCall(ctx, it, args) }

        val scope = lookupScope(scoper)
        val feature = scope?.features?.get(name)
        val funcCall = when {
            scope == null -> unresolvedCall(name, args)
            feature == null && scoper == null && name == SUPER_CALL && bmmRoutine is BmmFunction ->
                superCall(ctx, args, scope)
            feature == null -> {
                reportError(ctx, "no function '$name' in ${scope.description}")
                unresolvedCall(name, args)
            }
            feature !is BmmFunction -> {
                reportWarning(ctx, "'$name' in ${scope.description} is not a function")
                unresolvedCall(name, args)
            }
            else -> functionCall(ctx, name, feature, args, scope)
        }
        funcCall.scoper = scoper
        return funcCall
    }

    /**
     * A call of the lambda held by [variable] (`rmcc (a, b)`, of a parameter `rmcc: (String,
     * String) -> Boolean`), with [args]: an error if the variable is not of function type, or the
     * number of arguments is not that of the signature.
     */
    private fun lambdaCall(ctx: ParserRuleContext, variable: ElVariableRef, args: ElTuple): ElValueGenerator {
        val call = ElLambdaCall(variable, args)
        val variableType = variable.evalType()
        val signature = call.signature
        when {
            variableType is BmmProcedureType ->
                reportWarning(ctx, "'${variable.name}' is of procedure type ${variableType.typeName}, not valid in an expression")
            signature == null ->
                reportError(ctx, "'${variable.name}' is of type ${variableType.typeName}, not a function type")
            else -> {
                val paramCount = signature.argumentTypes?.itemTypes?.size ?: 0
                if (paramCount != args.items.size)
                    reportError(ctx, "lambda '${variable.name}' of type ${signature.typeName} takes $paramCount argument(s), not ${args.items.size}")
            }
        }
        return call
    }

    /**
     * `super (…)`, or `super` with no arguments, in a function: a call of its precursor, bound to
     * the function itself (of the same signature).
     */
    private fun superCall(ctx: ParserRuleContext, args: ElTuple, scope: FeatureScope): ElFunctionCall =
        functionCall(ctx, SUPER_CALL, bmmRoutine as BmmFunction, args, scope)

    /**
     * A call of [function], with [args], warned if their number is not that of its parameters.
     */
    private fun functionCall(ctx: ParserRuleContext, name: String, function: BmmFunction, args: ElTuple, scope: FeatureScope): ElFunctionCall {
        if (function.parameters.size != args.items.size)
            reportError(ctx, "function '$name' in ${scope.description} takes ${function.parameters.size} argument(s), not ${args.items.size}")
        val funcCall = unresolvedCall(name, args)
        funcCall.agent.definition = function
        return funcCall
    }

    private fun unresolvedCall(name: String, args: ElTuple): ElFunctionCall {
        val funcCall = ElFunctionCall(name, ElFunctionAgent(name))
        funcCall.agent.closedArgs = args
        return funcCall
    }

    private fun unresolvedRef(name: String, scoper: ElSimple?, isConstantId: Boolean): ElFeatureRef {
        val ref: ElFeatureRef = if (isConstantId) ElStaticRef(name) else ElPropertyRef(name)
        ref.scoper = scoper
        return ref
    }

    private fun buildArgs(ctx: BmmlParser.ElArgsListContext?): ElTuple {
        val items = (ctx?.elExpression() ?: emptyList()).map { it ->
            visitElExpression(it)
            val item = ElTupleItem(elExpression.peek())
            popElExpression("buildArgs: POP arg")
            item
        }
        return ElTuple(items)
    }

    /**
     * `Result`: valid in a function, but not in its pre-conditions.
     */
    private fun resultRef(ctx: ParserRuleContext, scoper: ElSimple?): ElValueGenerator {
        val ref = ElWritableVariableRef(SYM_RESULT)
        val function = bmmRoutine as? BmmFunction
        when {
            scoper != null ->
                reportError(ctx, "'$SYM_RESULT' cannot be scoped")
            function == null || inPrecondition ->
                reportError(ctx, "'$SYM_RESULT' is only valid in a function, outside its pre-conditions")
            else ->
                ref.definition = function.result
        }
        return ref
    }

    private fun selfRef(): ElValueGenerator {
        val ref = ElReadonlyVariableRef(SYM_SELF)
        ref.definition = BmmSelf(bmmClassBuildCtx.bmmClass.type)
        return ref
    }

    /**
     * The reference to a `∀`/`∃` variable (innermost first), or to a parameter or local of the
     * routine, named [name]; null if none. A `∀`/`∃` variable over a container whose type is not
     * known is built unresolved.
     */
    private fun variableRef(name: String): ElValueGenerator? {
        val bound = boundVariables.lastOrNull { it -> it.first == name }
        val routine = bmmRoutine
        return when {
            bound != null -> ElReadonlyVariableRef(name).also { it -> bound.second?.let { variable -> it.definition = variable } }
            routine == null -> null
            routine.parameters.containsKey(name) -> ElReadonlyVariableRef(name).also { it -> it.definition = routine.parameters[name]!! }
            routine.locals.containsKey(name) -> ElWritableVariableRef(name).also { it -> it.definition = routine.locals[name]!! }
            else -> null
        }
    }

    // ---- Name resolution: scopes and types ----

    companion object {
        /** The lower-case form of `Self` and 'result', sometimes appears in models, but not a token of the lexer. */
        private const val SELF_LOWER_CASE = "self"
        private const val RESULT_LOWER_CASE = "result"

        /** The call of the precursor of a routine, i.e. its inherited version. */
        private const val SUPER_CALL = "super"

        /**
         * The names of the classes of the types of literals, by the name of their [BmmBuiltins]
         * placeholder, in the Splash models, then openEHR's.
         */
        private val LITERAL_TYPE_NAMES: Map<String, List<String>> = mapOf(
            BmmBuiltins.DECIMAL_TYPE_NAME to listOf(BmmBuiltins.DECIMAL_TYPE_NAME, "Real"),
            BmmBuiltins.DATE_TYPE_NAME to listOf(BmmBuiltins.DATE_TYPE_NAME, "Iso8601_date"),
            BmmBuiltins.TIME_TYPE_NAME to listOf(BmmBuiltins.TIME_TYPE_NAME, "Iso8601_time"),
            BmmBuiltins.DATE_TIME_TYPE_NAME to listOf("Date_time", BmmBuiltins.DATE_TIME_TYPE_NAME, "Iso8601_date_time"),
            BmmBuiltins.DURATION_TYPE_NAME to listOf(BmmBuiltins.DURATION_TYPE_NAME, "Iso8601_duration")
        )
    }

    /**
     * The features in which a name is looked up, and how to describe them in a warning.
     */
    private data class FeatureScope(val features: Map<String, BmmFeature>, val description: String)

    /**
     * The scope of a name: the flat class if unscoped; else the features of the type of
     * [scoper], or null if that is not known (the scoper is not resolved).
     */
    private fun lookupScope(scoper: ElSimple?): FeatureScope? = when (scoper) {
        null -> FeatureScope(classFeatures, "class ${bmmClassBuildCtx.bmmClass.name}")
        else -> typeOf(scoper)?.let { it -> FeatureScope(featuresOf(it), "type ${it.typeName}") }
    }

    /**
     * The type of [expr], if known ([knownType]); a predicate is of the model's `Boolean`.
     */
    private fun typeOf(expr: ElExpression): BmmType? = when (expr) {
        is ElPredicate -> bmmModelBuildContext.builtinOperators.booleanType
        else -> expr.knownType()
    }

    /**
     * The features of [type], for a reference: for a container type, those of its container class,
     * with its generic parameters bound (`contacts.is_empty()`), not those of its item type, which
     * [BmmType.flatFeatures] gives (for property paths).
     */
    private fun featuresOf(type: BmmType): Map<String, BmmFeature> = when (type) {
        is BmmContainerType -> containerGenericType(type).flatFeatures
        else -> type.flatFeatures
    }

    private fun containerGenericType(type: BmmContainerType): BmmGenericType {
        val result = BmmGenericType(type.containerClass)
        if (type is BmmIndexedContainerType && type.containerClass.genericParameters.size > 1)
            result.genericParameters.add(type.indexType)
        result.genericParameters.add(type.itemType)
        return result
    }

    /**
     * The item type of a container [type], for a `∀`/`∃` variable; null if not a container.
     */
    private fun itemTypeOf(type: BmmType): BmmType? = when {
        type is BmmContainerType -> type.itemType
        type is BmmGenericType && isContainerClass(type.definingClass) -> type.genericParameters.lastOrNull()
        else -> null
    }

    private fun isContainerClass(bmmClass: BmmClass): Boolean =
        bmmClass.name in BmmBuiltins.builtinContainerTypes || bmmClass.name == BmmBuiltins.BUILTIN_CONTAINER_TYPE_NAME ||
            bmmClass.hasAncestor(BmmBuiltins.BUILTIN_CONTAINER_TYPE_NAME)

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
     * dlConditionTable: SYM_WHEN BLOCK_DELIM ( dlConditionBranch ',' )+ ( dlConditionBranch | dlConditionDefaultBranch ) BLOCK_DELIM ;
     * an [ElConditionChain] of its branches (each pushing its condition and result, the default
     * branch its result), pushed in their place; left as they are if it cannot be built (no
     * default branch, a result not a terminal, a condition not Boolean).
     */
    override fun visitDlConditionTable(ctx: BmmlParser.DlConditionTableContext) {
        val depth = elExpression.size
        visitChildren(ctx)
        val items = elExpression.subList(depth, elExpression.size).toList()
        val branchCount = ctx.dlConditionBranch().size
        val chain = runCatching {
            check(ctx.dlConditionDefaultBranch() != null && items.size == 2 * branchCount + 1) { "unexpected branches" }
            val branches = (0 until branchCount).map { it -> ElConditionalExpression(items[2 * it], items[2 * it + 1] as ElTerminal) }
            ElConditionChain(branches, items.last() as ElTerminal)
        }.getOrNull() ?: return
        while (elExpression.size > depth)
            popElExpression("visitDlConditionTable: branch")
        pushElExpression(chain, "visitDlConditionTable: PUSH $chain")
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

        val newList = BmmListValue(ctx.text)
        primitiveValues.forEach { it ->
            newList.addItem(it)
        }
        pushElExpression(ElLiteral(newList), "visitPrimitiveList: PUSH ${newList}")
    }

    override fun visitPrimitiveArray(ctx: BmmlParser.PrimitiveArrayContext) {
        primitiveValues.clear()
        visitChildren(ctx)
        val newArray = BmmArrayValue(ctx.text)
        primitiveValues.forEach { it ->
            newArray.addItem(it)
        }
        pushElExpression(ElLiteral(newArray), "visitPrimitiveArray: PUSH ${newArray}")

    }

    override fun visitPrimitiveSet(ctx: BmmlParser.PrimitiveSetContext) {
        primitiveValues.clear()
        visitChildren(ctx)
        val newSet = BmmSetValue(ctx.text)
        primitiveValues.forEach { it ->
            newSet.addItem(it)
        }
        pushElExpression(ElLiteral(newSet), "visitPrimitiveSet: PUSH ${newSet}")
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

    /** The flat features of the class, the scope of unscoped names. */
    private var classFeatures: Map<String, BmmFeature> = emptyMap()

    /** The variables of the enclosing `∀`/`∃`, innermost last; untyped if their container's type is not known. */
    private val boundVariables: ArrayDeque<Pair<String, BmmVariable?>> = ArrayDeque()

    private var inPrecondition: Boolean = false

    /**
     * The types that may be assumed of value generators, by their reference form, in the operand
     * being built: those tested by `is_a` in operands evaluated before it only if it holds
     * ([visitElExprLogicalOp]).
     */
    private val narrowings: MutableMap<String, BmmType> = mutableMapOf()

    /** The functions aliased by operators of each type met, by alias and number of parameters, by type name. */
    private val operatorIndexes: MutableMap<String, Map<Pair<String, Int>, BmmFunction>> = mutableMapOf()

    private var primitiveValues: MutableList<BmmPrimitiveValue> = mutableListOf()

    private val elExpression: Stack<ElExpression> = Stack<ElExpression>()

    /** The body of the routine whose statement block is being built; null outside one. */
    private var routineDefinition: BmmRoutineDefinition? = null

    private var elExpressionStackDebugIndent: Int = 0

    private fun popElExpression (msg: String) {
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + "${msg}: ${elExpression.peek()}" }
        elExpressionStackDebugIndent -= 1
        elExpression.pop()
    }

    /**
     * Pushes [expr], a literal typed by the model's type ([modelTyped]).
     */
    private fun pushElExpression (expr: ElExpression, msg: String) {
        if (expr is ElLiteral)
            modelTyped(expr)
        elExpression.push (expr)
        Logger.debug { "  ".repeat(elExpressionStackDebugIndent) + msg }
        elExpressionStackDebugIndent += 1
    }
}
