package org.splashform.bmmCompiler

import org.antlr.v4.kotlinruntime.ParserRuleContext
import org.antlr.v4.kotlinruntime.misc.Interval
import org.antlr.v4.kotlinruntime.tree.TerminalNode
import org.splashform.bmmModel.definitions.BasicDefinitions
import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.feature.BmmProcedure
import org.splashform.bmmModel.metaModel.feature.BmmRoutine
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaModel.metaClass.BmmSimpleClass
import org.splashform.bmmModel.metaModel.metaClass.BmmSourceArtifact
import org.splashform.bmmModel.metaModel.metaClass.BmmValueSetSpec
import org.splashform.bmmModel.metaModel.type.BmmContainerType
import org.splashform.bmmModel.metaModel.type.BmmFunctionType
import org.splashform.bmmModel.metaModel.type.BmmGenericType
import org.splashform.bmmModel.metaModel.type.BmmIndexedContainerType
import org.splashform.bmmModel.metaModel.type.BmmModelType
import org.splashform.bmmModel.metaModel.type.BmmParameterType
import org.splashform.bmmModel.metaModel.type.BmmProcedureType
import org.splashform.bmmModel.metaModel.type.BmmRoutineType
import org.splashform.bmmModel.metaModel.type.BmmSimpleType
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.bmmModel.metaModel.type.BmmUnitaryType
import org.splashform.bmmModel.metaModel.value.BmmBooleanValue
import org.splashform.bmmParser.generated.BmmlParser
import org.splashform.bmmParser.generated.BmmlParserBaseVisitor
import org.splashform.elModel.expression.ElExpression
import org.splashform.elModel.expression.ElLiteral
import org.splashform.grammarUtils.Logger
import org.splashform.grammarUtils.logger.CompileStatusReporter
import java.util.Stack

/**
 * The common part of the visitors that build a BMM model from the parse trees of its classes, in
 * two passes: [BmmClassBuilderVisitor] (pass 1, the structure: classes, features and types) and
 * [BmmExpressionBuilderVisitor] (pass 2, the expressions and statements). Both build types from type
 * ids ([visitTypeId], leaving each on the [bmmType] stack), and work in a class
 * ([bmmClassBuildCtx]) and routine ([bmmRoutine]).
 */
abstract class BmmTypeBuilderVisitor(bmmModelBuildContext: BmmModelBuildContext, errorReporter: CompileStatusReporter) :
    BmmlParserBaseVisitor<Unit>()
{
    /**
     * pre-built set of BmmClass & BmmEnumeration, from first pass
     */
    protected val bmmModelBuildContext: BmmModelBuildContext = bmmModelBuildContext

    val errorReporter: CompileStatusReporter = errorReporter

    // ---- Building context ----

    protected lateinit var bmmClassBuildCtx: BmmClassBuildContext

    protected var bmmRoutine: BmmRoutine? = null

    protected val bmmFunction: BmmFunction
        get() = bmmRoutine as BmmFunction

    protected val bmmProcedure: BmmProcedure
        get() = bmmRoutine as BmmProcedure

    /**
     * The placeholder of an expression created by pass 1 and built by pass 2 (e.g. the generator of
     * a constant, which has to have one).
     */
    protected fun pendingExpression(): ElExpression = ElLiteral(BmmBooleanValue(BmmBuiltins.BOOLEAN_FALSE_VALUE))

    // ---- Types ----

    /**
     * functionalTypeId: '(' functionalParamTypeId ( ',' functionalParamTypeId )* ')' SYM_ARROW functionalResultTypeId;
     */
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
     * typeId: simpleTypeName | genericTypeId ; a type without a value constraint, e.g. that of a
     * parameter, of a generic parameter, or tested by `is_a`.
     */
    override fun visitTypeId(ctx: BmmlParser.TypeIdContext) {
        bmmTypeStackDebugIndent += 1
        val simpleTypeName = ctx.simpleTypeName()
        when {
            simpleTypeName != null -> buildSimpleType(simpleTypeName)
            else -> visitChildren(ctx)
        }
        bmmTypeStackDebugIndent -= 1
    }

    /**
     * typeDecl: simpleTypeDecl | genericTypeId ; the declared type of a feature, of which a simple
     * type may have a value constraint.
     */
    override fun visitTypeDecl(ctx: BmmlParser.TypeDeclContext) {
        bmmTypeStackDebugIndent += 1
        visitChildren(ctx)
        bmmTypeStackDebugIndent -= 1
    }

    /**
     * simpleTypeDecl: simpleTypeName typeValueConstraint? ; the simple type, with its constraint if
     * any.
     */
    override fun visitSimpleTypeDecl(ctx: BmmlParser.SimpleTypeDeclContext) {
        buildSimpleType(ctx.simpleTypeName())
        ctx.typeValueConstraint()?.let { it -> visitTypeValueConstraint(it) }
    }

    /**
     * Push the simple type named by [ctx]: of a simple class of the model, or a generic parameter
     * of the current class (a single letter, e.g. 'T'); else, reported, a placeholder.
     */
    private fun buildSimpleType(ctx: BmmlParser.SimpleTypeNameContext) {
        val simpleTypeName = ctx.text
        if (simpleTypeName.length > 1) {
            val bmmClass: BmmClass? = bmmModelBuildContext.bmmClass(simpleTypeName)
            when {
                (bmmClass == null) ->
                    reportUnknownClassType(ctx, simpleTypeName, "no class found for type ${simpleTypeName} - missing import?")

                (bmmClass !is BmmSimpleClass) ->
                    reportUnknownClassType(ctx, simpleTypeName, "class found for type ${simpleTypeName} should be BmmSimpleClass, or else declaration should be generic")

                else -> {
                    val newTYpe = BmmSimpleType(bmmClass)
                    pushBmmType (newTYpe, "buildSimpleType(1): PUSH  ${newTYpe.typeName}")
                    bmmModelBuildContext.addType(bmmType.peek())
                }
            }
        } else {
            // this has to be a generic parameter of the current class, e.g. 'T' in 'class C<T>':
            // its own parameter type (with its constraint), from the class's genericParameters
            val bmmClass: BmmClass = bmmClassBuildCtx.bmmClass
            val paramType = (bmmClass as? BmmGenericClass)?.genericParameters?.get(simpleTypeName)
            when {
                (bmmClass !is BmmGenericClass) ->
                    reportUnknownParameterType(ctx, simpleTypeName, "type ${simpleTypeName} is not a class, and class ${bmmClass.name} is not generic")

                (paramType == null) ->
                    reportUnknownParameterType(ctx, simpleTypeName, "type ${simpleTypeName} is not a generic parameter of class ${bmmClass.name}")

                else ->
                    pushBmmType(paramType, "buildSimpleType(2): PUSH  ${paramType.typeName}")
            }
        }
    }

    /**
     * Report [errorText] for [typeName] at [ctx], a type id that should be a generic parameter of
     * the current class but is not; then push a placeholder parameter type of that name
     * (unconstrained, not one of the class). The placeholder is needed because the enclosing
     * visitors (e.g. of a generic type such as 'List<T>', or of a property or routine) pop the type
     * of each type id they visit: with nothing pushed, they would fail on an empty stack, and the
     * whole repository would fail to compile instead of this error being reported for this class.
     */
    private fun reportUnknownParameterType(ctx: ParserRuleContext, typeName: String, errorText: String) {
        reportError (ctx, errorText)
        val placeholder = BmmParameterType(typeName)
        pushBmmType(placeholder, "buildSimpleType(3): PUSH placeholder ${placeholder.typeName}")
    }

    /**
     * Report [errorText] for [typeName] at [ctx], a type id that is not that of a simple class of
     * the model (not found, or generic); then push a placeholder type of that name, of a class
     * of its own, not in the model, without features, for the same reason as
     * [reportUnknownParameterType]: the enclosing visitors pop the type of each type id they visit.
     */
    private fun reportUnknownClassType(ctx: ParserRuleContext, typeName: String, errorText: String) {
        reportError (ctx, errorText)
        val placeholder = BmmSimpleType(BmmSimpleClass(BmmSourceArtifact(PLACEHOLDER_SOURCE), typeName, "", false))
        placeholderTypes.add(placeholder)
        pushBmmType(placeholder, "buildSimpleType(4): PUSH placeholder ${placeholder.typeName}")
    }

    /**
     * True if [type] is a placeholder for a type id that is not that of a class
     * ([reportUnknownClassType]).
     */
    protected fun isPlaceholder(type: BmmType): Boolean = placeholderTypes.any { it -> it === type }

    private val placeholderTypes: MutableList<BmmType> = mutableListOf()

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

    // use a stack for type because it is recursive within generic types
    protected val bmmType: Stack<BmmType> = Stack<BmmType>()
    private val bmmRoutineType: Stack<BmmRoutineType> = Stack<BmmRoutineType>()

    private var inNestedContainer: Boolean = false

    override fun defaultResult() { }

    protected var bmmTypeStackDebugIndent: Int = 0

    protected fun pushBmmType (aType: BmmType, msg: String) {
        bmmType.push(aType)
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + msg }
        bmmTypeStackDebugIndent += 1
    }

    protected fun popBmmType(msg: String) {
        Logger.debug { "  ".repeat(bmmTypeStackDebugIndent) + msg }
        bmmTypeStackDebugIndent -= 1
        bmmType.pop()
    }

    // ---- Source ----

    /**
     * Source line on which [ctx] starts, or 0 if unknown.
     */
    protected fun sourceLine(ctx: ParserRuleContext): Int = ctx.start?.line ?: 0

    /**
     * The text of [ctx] as written in the source (with its original spacing and line breaks,
     * which ctx.text drops); ctx.text if not available.
     */
    protected fun sourceText(ctx: ParserRuleContext): String {
        val start = ctx.start
        val stop = ctx.stop
        val input = start?.inputStream
        return when {
            start == null || stop == null || input == null || stop.stopIndex < start.startIndex -> ctx.text
            else -> input.getText(Interval.of(start.startIndex, stop.stopIndex))
        }
    }

    // ---- Reporting ----

    fun reportError (ctx: ParserRuleContext, msg: String) {
        val line: Int = if (ctx.start != null) ctx.start!!.line else -1
        errorReporter.reportError(bmmClassBuildCtx.bmmClass.metaTypeName, bmmClassBuildCtx.bmmClass.name, line, msg)
    }

    fun reportWarning (ctx: ParserRuleContext, msg: String) {
        val line: Int = if (ctx.start != null) ctx.start!!.line else -1
        errorReporter.reportWarning(bmmClassBuildCtx.bmmClass.metaTypeName, bmmClassBuildCtx.bmmClass.name, line, msg)
    }

    fun reportWarning (node: TerminalNode, msg: String) {
        errorReporter.reportWarning(bmmClassBuildCtx.bmmClass.metaTypeName, bmmClassBuildCtx.bmmClass.name, node.symbol.line, msg)
    }

    fun reportError (node: TerminalNode, msg: String) {
        errorReporter.reportError(bmmClassBuildCtx.bmmClass.metaTypeName, bmmClassBuildCtx.bmmClass.name, node.symbol.line, msg)
    }

    companion object {
        /** The source of the classes of placeholder types (see [reportUnknownClassType]). */
        private const val PLACEHOLDER_SOURCE: String = "placeholder"
    }
}
