package org.splashform.bmmParser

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
                result.append(token.text)
                if (token.text!!.last() != '\n')
                    result.append("\n")
            }
        return result.toString()
    }

    fun setTokenStream (tokenStream: CommonTokenStream) {_tokens = tokenStream}
    val tokens: CommonTokenStream
        get() = _tokens

    private lateinit var _tokens: CommonTokenStream
}