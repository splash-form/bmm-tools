package org.splashform.bmmLanguage

import org.antlr.v4.kotlinruntime.CharStreams
import org.antlr.v4.kotlinruntime.CommonTokenStream
import org.antlr.v4.kotlinruntime.ParserRuleContext
import org.antlr.v4.kotlinruntime.tree.ParseTree
import org.splashform.bmmParser.generated.BmmlLexer
import org.splashform.bmmParser.generated.BmmlParser

/**
 * The declaration of the feature [name] in a BMML text: the span of its name ([nameStart] up to
 * [nameEnd]), and that removed by a removal of the feature ([removeStart] up to [removeEnd]: its
 * documentation comment, the declaration and its `;`, its line end, and a blank line after it if
 * one is before it; the whole feature group if it is its only feature, since a group has at least
 * one).
 */
data class FeatureDeclaration(val name: String, val nameStart: Int, val nameEnd: Int, val removeStart: Int, val removeEnd: Int)

object BmmlFeatureDeclarations {

    /** The declarations of the features of the BMML [text]; null if it has syntax errors (the spans would not be sure). */
    fun of(text: String): List<FeatureDeclaration>? {
        val lexer = BmmlLexer(CharStreams.fromString(text))
        lexer.removeErrorListeners()
        val parser = BmmlParser(CommonTokenStream(lexer))
        parser.removeErrorListeners()
        val module = parser.bmmModuleDef()
        if (parser.numberOfSyntaxErrors > 0)
            return null
        val charIndex = charIndexOf(text)
        val tokens = BmmlTokenizer.tokens(text)
        val result = mutableListOf<FeatureDeclaration>()
        descendants(module).filterIsInstance<BmmlParser.BmmFeatureGroupContext>().forEach { group ->
            val decls = group.bmmFeatureDecl()
            val semicolons = group.SYM_SEMI_COLON()
            decls.forEachIndexed { index, decl ->
                val nameContext = featureNameContext(decl) ?: return@forEachIndexed
                val nameStart = charIndex(nameContext.start!!.startIndex)
                val nameEnd = charIndex(nameContext.stop!!.stopIndex + 1)
                val (removeStart, removeEnd) = when (decls.size) {
                    1 -> lineSpan(text, tokens, charIndex(group.start!!.startIndex), charIndex(group.stop!!.stopIndex + 1))
                    else -> lineSpan(text, tokens, charIndex(decl.start!!.startIndex), charIndex(semicolons[index].symbol.stopIndex + 1))
                }
                result.add(FeatureDeclaration(text.substring(nameStart, nameEnd), nameStart, nameEnd, removeStart, removeEnd))
            }
        }
        return result
    }
}

/** The context of the name of the feature declared by [decl]. */
private fun featureNameContext(decl: BmmlParser.BmmFeatureDeclContext): ParserRuleContext? =
    decl.bmmPropertyDecl()?.bmmFeatureName()
        ?: decl.bmmAbstractProperty()?.bmmFeatureName()
        ?: decl.bmmRoutineDecl()?.let { it -> it.bmmFunctionDecl()?.bmmFeatureName() ?: it.bmmProcedureDecl()?.bmmFeatureName() }
        ?: decl.bmmConstantDecl()?.bmmStaticId()
        ?: decl.bmmSingletonDecl()?.bmmStaticId()

/** All the nodes below [tree], depth first. */
private fun descendants(tree: ParseTree): Sequence<ParseTree> = sequence {
    (0 until tree.childCount).forEach { it ->
        val child = tree.getChild(it)!!
        yield(child)
        yieldAll(descendants(child))
    }
}

/**
 * The span removing the text from [start] up to [end] of [text] as whole lines: with the
 * comments just before it, each on a line of its own (its documentation), from the start of the
 * first line to the end of the last (its line end included); and a blank line after it if the
 * line before it is blank too, so that no two blank lines are left.
 */
private fun lineSpan(text: String, tokens: List<BmmlToken>, start: Int, end: Int): Pair<Int, Int> {
    fun lineStartOf(index: Int): Int = text.lastIndexOf('\n', index - 1) + 1
    fun startsLine(index: Int): Boolean = text.substring(lineStartOf(index), index).isBlank()

    val first = tokens.filter { it -> it.end <= start }.asReversed()
        .takeWhile { it -> it.category == BmmlTokenCategory.COMMENT && startsLine(it.start) }
        .lastOrNull()?.start ?: start
    val spanStart = if (startsLine(first)) lineStartOf(first) else first
    val spanEnd = text.indexOf('\n', end).let { it -> if (it >= 0 && text.substring(end, it).isBlank()) it + 1 else end }
    val isBlankBefore = spanStart > 0 && text[spanStart - 1] == '\n' && text.substring(lineStartOf(spanStart - 1), spanStart - 1).isBlank()
    val nextLineEnd = text.indexOf('\n', spanEnd)
    val isBlankAfter = spanEnd > 0 && text[spanEnd - 1] == '\n' && nextLineEnd >= 0 && text.substring(spanEnd, nextLineEnd).isBlank()
    return spanStart to (if (isBlankBefore && isBlankAfter) nextLineEnd + 1 else spanEnd)
}

/** Function from the indexes of the lexer (in code points) to those of [text] (in chars). */
private fun charIndexOf(text: String): (Int) -> Int {
    if (text.codePointCount(0, text.length) == text.length)
        return { it -> it }
    return { it -> text.offsetByCodePoints(0, it) }
}
