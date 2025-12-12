package org.splashform.bmmParser

import org.antlr.v4.kotlinruntime.*
import org.antlr.v4.kotlinruntime.tree.ParseTreeListener
import org.antlr.v4.kotlinruntime.tree.ParseTreeWalker
import org.splashform.elParser.common.SyntaxReader
import org.splashform.bmmParser.generated.BmmlLexer
import org.splashform.bmmParser.generated.BmmlParser
import org.splashform.bmmParser.generated.BmmlParserBaseListener
import org.splashform.bmmParser.generated.BmmlParserListener


class BmmlReader  // ---------------------- Creation ----------------------
    (logging: Boolean, keepAntlrErrors: Boolean) : SyntaxReader<BmmlLexer, BmmlParser>(logging, keepAntlrErrors) {
    // ---------------------- Implementation ----------------------
    override fun createLexerParser(textStream: CharStream, listener: ParseTreeListener) {
        val newLexer = BmmlLexer(textStream)
        lexer = newLexer
        val tokens = CommonTokenStream(newLexer)
        parser = BmmlParser(tokens)
        if (listener is BmmlListener)
            listener.setTokenStream (tokens)
    }

    override fun doParse(lineOffset: Int, listener: ParseTreeListener) {
        val moduleDef = parser!!.bmmModuleDef()

        // don't bother with traversal if artefact not well-formed
        if (errors.hasNoErrors()) {
            val walker = ParseTreeWalker()
            walker.walk(listener, moduleDef)
        }
    }
}
