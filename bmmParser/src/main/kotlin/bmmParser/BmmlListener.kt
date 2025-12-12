package org.splashform.bmmParser

import org.antlr.v4.kotlinruntime.CommonTokenStream
import org.antlr.v4.kotlinruntime.ParserRuleContext
import org.antlr.v4.kotlinruntime.Token
import org.splashform.bmmParser.generated.BmmlLexer
import org.splashform.bmmParser.generated.BmmlParserBaseListener

open class BmmlListener(): BmmlParserBaseListener() {

    fun getCommentsBeforeNode(ctx: ParserRuleContext): List<Token>? {
        val tokenIndex = ctx.start!!.tokenIndex
        return tokens.getHiddenTokensToLeft(tokenIndex, BmmlLexer.Channels.COMMENT)
    }

    fun setTokenStream (tokenStream: CommonTokenStream) {_tokens = tokenStream}
    val tokens: CommonTokenStream
        get() = _tokens

    private lateinit var _tokens: CommonTokenStream
}