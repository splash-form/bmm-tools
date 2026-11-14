package org.splashform.bmmLanguage

import org.splashform.bmmParser.generated.BmmlLexer
import org.splashform.bmmParser.generated.BmmlLexer.Tokens as BmmlTokens

// ---- Completion site ----

/** What kind of name can be completed at a point of BMML text (see [BmmlCompletion.site]). */
enum class BmmlCompletionContext {
    /** A type is expected: after the `:` of a declaration, `is_a`, `base_type`, or in a list of types or generic parameters. */
    TYPE,
    /** Anything else: a keyword, a feature, or a type (e.g. as the target of a call). */
    GENERAL,
    /** No completion: in a comment or string, or after `.` (whose target is not known). */
    NONE
}

/** Where a name is to be completed: [prefix], starting at [start], is the part of it typed so far, up to the caret. */
data class BmmlCompletionSite(val start: Int, val prefix: String, val context: BmmlCompletionContext)

/** What a completion is. */
enum class BmmlCompletionKind { KEYWORD, FEATURE, TYPE }

/** A completion: [text] to replace the prefix with. */
data class BmmlCompletionItem(val text: String, val kind: BmmlCompletionKind)

/**
 * Simple completion of names in BMML text: from the tokens before the caret (see
 * [BmmlTokenizer]), the kind of name expected there (see [site]); then the names of that kind
 * starting with, or else containing, what has been typed (see [items]). This is deliberately
 * shallow: it does not parse the text, and so does not know e.g. the type of the target of a call.
 */
object BmmlCompletion {

    /** The completion site at [caret] in [text], whose tokens are [tokens]. */
    fun site(text: String, caret: Int, tokens: List<BmmlToken> = BmmlTokenizer.tokens(text)): BmmlCompletionSite {
        val start = identifierStart(text, caret)
        val prefix = text.substring(start, caret)
        val enclosing = tokens.firstOrNull { it -> it.start < caret && caret < it.end }
        val before = tokens.filter { it -> it.end <= start && it.category != BmmlTokenCategory.COMMENT }
        val context = when {
            prefix.firstOrNull()?.isDigit() == true -> BmmlCompletionContext.NONE
            enclosing != null && enclosing.category in NON_CODE -> BmmlCompletionContext.NONE
            // whatever the tokens, which may not yet show it at the end of the text
            isInCommentOrString(text, start) -> BmmlCompletionContext.NONE
            before.lastOrNull()?.type == BmmlTokens.SYM_DOT -> BmmlCompletionContext.NONE
            isTypeExpected(before) -> BmmlCompletionContext.TYPE
            else -> BmmlCompletionContext.GENERAL
        }
        return BmmlCompletionSite(start, prefix, context)
    }

    /**
     * The completions at [site]: of the [types] if a type is expected, else of the keywords, then
     * the [features], then the [types]; those starting with the prefix (ignoring case) first, then
     * those containing it; at most [limit]. Outside a type, there are none until something has
     * been typed. The completion that is the prefix itself is left out.
     */
    fun items(site: BmmlCompletionSite, types: List<String>, features: List<String>, limit: Int = MAX_ITEMS): List<BmmlCompletionItem> {
        val candidates = when (site.context) {
            BmmlCompletionContext.NONE -> emptyList()
            BmmlCompletionContext.TYPE -> types.map { it -> BmmlCompletionItem(it, BmmlCompletionKind.TYPE) }
            BmmlCompletionContext.GENERAL -> when {
                site.prefix.isEmpty() -> emptyList()
                else -> BmmlTokenizer.keywords.map { it -> BmmlCompletionItem(it, BmmlCompletionKind.KEYWORD) } +
                    features.map { it -> BmmlCompletionItem(it, BmmlCompletionKind.FEATURE) } +
                    types.map { it -> BmmlCompletionItem(it, BmmlCompletionKind.TYPE) }
            }
        }
        val matching = candidates
            .distinctBy { it -> it.text }
            .filter { it -> it.text.contains(site.prefix, ignoreCase = true) && it.text != site.prefix }
        val (starting, containing) = matching.partition { it -> it.text.startsWith(site.prefix, ignoreCase = true) }
        return (starting + containing).take(limit)
    }

    // ---- Implementation ----

    /** Start of the identifier (letters, digits, `_`) ending at [caret] in [text]; [caret] if none. */
    private fun identifierStart(text: String, caret: Int): Int {
        var start = caret
        while (start > 0 && isIdentifierChar(text[start - 1]))
            start--
        return start
    }

    private fun isIdentifierChar(ch: Char): Boolean = ch.isLetterOrDigit() || ch == '_'

    /**
     * True if [offset] is in a comment (on a line starting with `|`, or after `||`), or in a
     * string (after an odd number of unescaped `"` on its line).
     */
    private fun isInCommentOrString(text: String, offset: Int): Boolean {
        val lineBefore = text.substring(text.lastIndexOf('\n', offset - 1) + 1, offset)
        val quotes = lineBefore.replace(ESCAPED_QUOTE, "").count { it -> it == QUOTE }
        return lineBefore.trimStart().startsWith(BLOCK_COMMENT_BAR) || lineBefore.contains(LINE_COMMENT_START) || quotes % 2 == 1
    }

    /**
     * True if a type is expected after the tokens [before]: just after `is_a`, `base_type` or
     * the `<` after a type; after `,` in a list of types going back to `is_a` or `<`; or after the `:` (or `:?`)
     * of the declaration of a feature or parameter, i.e. after its name, or after the `)` of the
     * parameters of a routine (not that of a tag, as in `tag: expression`, or of `? :`).
     */
    private fun isTypeExpected(before: List<BmmlToken>): Boolean {
        val last = before.lastOrNull() ?: return false
        val previous = before.getOrNull(before.size - 2)
        val beforePrevious = before.getOrNull(before.size - 3)
        return when (last.type) {
            BmmlTokens.SYM_INHERIT, BmmlTokens.SYM_BASE_TYPE -> true
            // generic parameters, not 'less than'
            BmmlTokens.SYM_LT -> previous?.type == BmmlTokens.UC_ID
            BmmlTokens.SYM_COLON, BmmlTokens.SYM_NULLABLE_TYPE_DECL -> when {
                previous?.type == BmmlTokens.SYM_RPAREN -> true
                previous?.category == BmmlTokenCategory.FEATURE_NAME_DECL -> true
                previous?.type == BmmlTokens.LC_ID -> beforePrevious?.type == BmmlTokens.SYM_LPAREN || beforePrevious?.type == BmmlTokens.SYM_COMMA
                else -> false
            }
            BmmlTokens.SYM_COMMA -> {
                // back over the list: types, commas and nested generic parameters
                val listStart = before.dropLast(1).lastOrNull { it -> it.type !in TYPE_LIST_TYPES }
                listStart?.type == BmmlTokens.SYM_INHERIT || listStart?.type == BmmlTokens.SYM_LT
            }
            else -> false
        }
    }

    private const val MAX_ITEMS: Int = 200

    private const val BLOCK_COMMENT_BAR: String = "|"

    private const val LINE_COMMENT_START: String = "||"

    private const val QUOTE: Char = '"'

    private const val ESCAPED_QUOTE: String = "\\\""

    private val NON_CODE: Set<BmmlTokenCategory> = setOf(
        BmmlTokenCategory.COMMENT, BmmlTokenCategory.NOTICE, BmmlTokenCategory.STRING, BmmlTokenCategory.FEATURE_GROUP_NAME
    )

    private val TYPE_LIST_TYPES: Set<Int> = setOf(BmmlTokens.UC_ID, BmmlTokens.SYM_COMMA, BmmlTokens.SYM_GT)
}
