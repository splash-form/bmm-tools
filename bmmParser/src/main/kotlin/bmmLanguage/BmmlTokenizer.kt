package org.splashform.bmmLanguage

import org.antlr.v4.kotlinruntime.CharStreams
import org.antlr.v4.kotlinruntime.Token
import org.splashform.bmmParser.generated.BmmlLexer
import org.splashform.bmmParser.generated.BmmlLexer.Tokens as BmmlTokens

// ---- Tokens ----

/**
 * What a span of BMML text is, for display (e.g. colouring): the categories follow those of the
 * BMML IntelliJ plugin's syntax highlighter, so that the text looks the same in both.
 */
enum class BmmlTokenCategory {
    KEYWORD,
    /** A type name used (a class, or a generic parameter). */
    TYPE,
    /** The name of the class declared by the file. */
    CLASS_NAME_DECL,
    /** The name of a feature, where it is declared. */
    FEATURE_NAME_DECL,
    /** Any other identifier, e.g. a feature referred to. */
    IDENTIFIER,
    STRING,
    /** A number, date, time or other literal value (but not a string). */
    NUMBER,
    /** The name of a feature group, in `feature_group ("name")`. */
    FEATURE_GROUP_NAME,
    /** A comment: a `|` block comment (documentation), or a `||` line comment. */
    COMMENT,
    /** The header block at the top of a file (between `+-----` lines). */
    NOTICE,
    OPERATOR,
    /** Brackets, braces, `;`, `,`, `.`, `:` and the delimiters of `when` tables. */
    PUNCTUATION,
    /** Text the lexer did not recognise. */
    BAD_CHARACTER
}

/**
 * A span of BMML text from [start] up to (not including) [end], counted in chars of the text
 * (i.e. UTF-16 units, as in a Kotlin [String]); [type] is its lexer token type (see [BmmlLexer]),
 * or [Token.INVALID_TYPE] if [category] is [BmmlTokenCategory.BAD_CHARACTER].
 */
data class BmmlToken(val start: Int, val end: Int, val type: Int, val category: BmmlTokenCategory) {

    val range: IntRange
        get() = start until end
}

/**
 * The lexical structure of BMML text, as seen by the BMML compiler's own lexer ([BmmlLexer]), so
 * that whatever is shown follows the language as compiled. Any text can be tokenised, including
 * the incomplete or wrong text met while editing: characters the lexer does not recognise
 * become [BmmlTokenCategory.BAD_CHARACTER] tokens. White space is left out.
 */
object BmmlTokenizer {

    /** The tokens of [text], in order, not overlapping; without white space. */
    fun tokens(text: String): List<BmmlToken> {
        val lexer = BmmlLexer(CharStreams.fromString(text))
        // the lexer recovers from errors by itself; they are not to be reported, just shown
        lexer.removeErrorListeners()
        val antlrTokens = lexer.allTokens
        val charIndex = charIndexOf(text)

        val result = mutableListOf<BmmlToken>()
        var previousEnd = 0
        var previous: Token? = null
        var beforePrevious: Token? = null
        antlrTokens.forEach { token ->
            val start = charIndex(token.startIndex)
            val end = charIndex(token.stopIndex + 1)
            // anything skipped by the lexer is a character it did not recognise
            if (start > previousEnd)
                result.add(BmmlToken(previousEnd, start, Token.INVALID_TYPE, BmmlTokenCategory.BAD_CHARACTER))
            if (end > start && token.channel != Token.HIDDEN_CHANNEL)
                result.add(BmmlToken(start, end, token.type, category(token, previous, beforePrevious)))
            previousEnd = maxOf(previousEnd, end)
            if (token.channel == Token.DEFAULT_CHANNEL) {
                beforePrevious = previous
                previous = token
            }
        }
        if (text.length > previousEnd)
            result.add(BmmlToken(previousEnd, text.length, Token.INVALID_TYPE, BmmlTokenCategory.BAD_CHARACTER))
        return result
    }

    /** The keywords of BMML (including those of its expression language), sorted. */
    val keywords: List<String> by lazy {
        val vocabulary = BmmlLexer(CharStreams.fromString("")).vocabulary
        (1..vocabulary.maxTokenType)
            .mapNotNull { it -> vocabulary.getLiteralName(it)?.trim('\'') }
            .filter { it -> it.isNotEmpty() && it.all { ch -> ch.isLetter() || ch == '_' } }
            .distinct()
            .sorted()
    }

    // ---- Categories ----

    /**
     * Category of [token], given the two tokens of the default channel before it (if any), which
     * tell declared names from those used.
     */
    private fun category(token: Token, previous: Token?, beforePrevious: Token?): BmmlTokenCategory =
        when {
            // the rows of `when` tables are on the comment channel, but are part of the table
            token.type == BmmlTokens.BLOCK_ROW -> BmmlTokenCategory.PUNCTUATION
            token.channel == BmmlLexer.Channels.NOTICE -> BmmlTokenCategory.NOTICE
            token.channel == BmmlLexer.Channels.COMMENT -> BmmlTokenCategory.COMMENT
            token.type == BmmlTokens.UC_ID && previous?.type in CLASS_DECL_KEYWORDS -> BmmlTokenCategory.CLASS_NAME_DECL
            token.type == BmmlTokens.UC_ID -> BmmlTokenCategory.TYPE
            (token.type == BmmlTokens.LC_ID || token.type == BmmlTokens.SYM_ALIAS) && previous?.type in FEATURE_DECL_KEYWORDS ->
                BmmlTokenCategory.FEATURE_NAME_DECL
            token.type in STRING_TYPES && previous?.type == BmmlTokens.SYM_LPAREN && beforePrevious?.type == BmmlTokens.SYM_FEATURE_GROUP ->
                BmmlTokenCategory.FEATURE_GROUP_NAME
            token.type in STRING_TYPES -> BmmlTokenCategory.STRING
            token.type in NUMBER_TYPES -> BmmlTokenCategory.NUMBER
            token.type in PUNCTUATION_TYPES -> BmmlTokenCategory.PUNCTUATION
            isSymbol(token.type) -> when {
                token.text?.firstOrNull()?.isLetter() == true -> BmmlTokenCategory.KEYWORD
                else -> BmmlTokenCategory.OPERATOR
            }
            else -> BmmlTokenCategory.IDENTIFIER
        }

    private val symbolicNames: Array<String?> by lazy {
        val vocabulary = BmmlLexer(CharStreams.fromString("")).vocabulary
        Array(vocabulary.maxTokenType + 1) { it -> vocabulary.getSymbolicName(it) }
    }

    /** True if [type] is that of a keyword or operator token (named `SYM_...` in the grammars). */
    private fun isSymbol(type: Int): Boolean = symbolicNames.getOrNull(type)?.startsWith(SYMBOL_PREFIX) == true

    /**
     * Function from the indexes of the lexer (counted in code points) to those of [text]: the
     * same, unless [text] has characters outside the Basic Multilingual Plane (e.g. emoji).
     */
    private fun charIndexOf(text: String): (Int) -> Int {
        val codePointCount = text.codePointCount(0, text.length)
        if (codePointCount == text.length)
            return { it -> it }
        val offsets = IntArray(codePointCount + 1)
        var charIndex = 0
        (0 until codePointCount).forEach { it ->
            offsets[it] = charIndex
            charIndex += Character.charCount(text.codePointAt(charIndex))
        }
        offsets[codePointCount] = text.length
        return { it -> offsets[it.coerceIn(0, codePointCount)] }
    }

    private const val SYMBOL_PREFIX: String = "SYM_"

    private val CLASS_DECL_KEYWORDS: Set<Int> = setOf(BmmlTokens.SYM_CLASS, BmmlTokens.SYM_ENUMERATION)

    private val FEATURE_DECL_KEYWORDS: Set<Int> = setOf(
        BmmlTokens.SYM_PROPERTY, BmmlTokens.SYM_REF, BmmlTokens.SYM_FUNCTION, BmmlTokens.SYM_PROCEDURE,
        BmmlTokens.SYM_CONSTANT, BmmlTokens.SYM_SINGLETON, BmmlTokens.SYM_ABSTRACT
    )

    private val STRING_TYPES: Set<Int> = setOf(BmmlTokens.STRING, BmmlTokens.STRING_LIT, BmmlTokens.CHARACTER, BmmlTokens.DELIMITED_REGEX)

    private val NUMBER_TYPES: Set<Int> = setOf(
        BmmlTokens.INTEGER, BmmlTokens.REAL, BmmlTokens.REAL_PERCENT, BmmlTokens.SCI_INTEGER, BmmlTokens.SCI_REAL,
        BmmlTokens.ISO8601_DATE_AUGMENTED, BmmlTokens.ISO8601_TIME_AUGMENTED, BmmlTokens.ISO8601_DATE_TIME_AUGMENTED,
        BmmlTokens.ISO8601_DURATION, BmmlTokens.DATE_CONSTRAINT_PATTERN, BmmlTokens.TIME_CONSTRAINT_PATTERN,
        BmmlTokens.DATE_TIME_CONSTRAINT_PATTERN, BmmlTokens.DURATION_CONSTRAINT_PATTERN, BmmlTokens.GUID, BmmlTokens.UUID
    )

    private val PUNCTUATION_TYPES: Set<Int> = setOf(
        BmmlTokens.SYM_SEMI_COLON, BmmlTokens.SYM_COMMA, BmmlTokens.SYM_DOT, BmmlTokens.SYM_COLON,
        BmmlTokens.SYM_NULLABLE_TYPE_DECL, BmmlTokens.SYM_LPAREN, BmmlTokens.SYM_RPAREN, BmmlTokens.SYM_LBRACKET,
        BmmlTokens.SYM_RBRACKET, BmmlTokens.SYM_LCURLY, BmmlTokens.SYM_RCURLY, BmmlTokens.BLOCK_DELIM, BmmlTokens.BLOCK_ROW
    )
}
