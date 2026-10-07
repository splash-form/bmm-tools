package org.splashform.bmmParser

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions.BLOCK_COMMENT_LEADER
import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions.BLOCK_COMMENT_MARKER
import org.antlr.v4.kotlinruntime.CommonTokenStream
import org.antlr.v4.kotlinruntime.ParserRuleContext
import org.antlr.v4.kotlinruntime.Token
import org.splashform.bmmParser.generated.BmmlLexer
import org.splashform.bmmParser.generated.BmmlParserBaseListener

open class BmmlListener(): BmmlParserBaseListener() {

    fun getCommentTokensBeforeNode(ctx: ParserRuleContext): List<Token>? {
        val tokenIndex = ctx.start!!.tokenIndex
        return tokens.getHiddenTokensToLeft(tokenIndex, BmmlLexer.Channels.COMMENT)
    }

    fun getCommentsBeforeNode(ctx: ParserRuleContext): String {
        val result: StringBuilder = StringBuilder("")
        val cmtTokens = tokens.getHiddenTokensToLeft(ctx.start!!.tokenIndex, BmmlLexer.Channels.COMMENT)
        if (cmtTokens != null && cmtTokens.isNotEmpty())
            cmtTokens.forEach { token ->
                val cmtLine = "${token.text}".trimStart()

                // replace the comment leader with a special pattern, so we can process easily later on;
                // For empty comment lines, just emit the marker.
                // For non-empty comment lines, remove the comment leader and first whitespace. Need to do
                // this because the text is markdown, and leading whitespace causes it to be treated as
                // literal code.
                if (cmtLine.length == 2) // i.e. "|\n"
                    result.append("$BLOCK_COMMENT_MARKER\n")
                else
                    result.append(cmtLine.replaceFirst("$BLOCK_COMMENT_LEADER ", BLOCK_COMMENT_MARKER))
            }
        return result.toString()
    }

    fun setTokenStream (tokenStream: CommonTokenStream) {_tokens = tokenStream}
    val tokens: CommonTokenStream
        get() = _tokens

    private lateinit var _tokens: CommonTokenStream
}