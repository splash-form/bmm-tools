package org.splashform.bmmParser

import org.antlr.v4.kotlinruntime.*
import org.antlr.v4.kotlinruntime.tree.ParseTreeWalker
import org.splashform.elParser.common.SyntaxReader
import org.splashform.bmmParser.generated.BmmlLexer
import org.splashform.bmmParser.generated.BmmlParser
import org.splashform.bmmParser.generated.BmmlParserBaseListener


class BmmlReader  // ---------------------- Creation ----------------------
    (logging: Boolean, keepAntlrErrors: Boolean) : SyntaxReader<BmmlLexer, BmmlParser>(logging, keepAntlrErrors) {
    // ---------------------- Implementation ----------------------
    override fun createLexerParser(textStream: CharStream) {
        val newLexer = BmmlLexer(textStream)
        lexer = newLexer
        parser = BmmlParser(CommonTokenStream(newLexer))
    }

    override fun doParse(lineOffset: Int) {
        val moduleDef = parser!!.bmmModuleDef()

        // don't bother with traversal if artefact not well-formed
        if (errors!!.hasNoErrors()) {
            val walker = ParseTreeWalker()
            val reader = BmmlParserBaseListener()
            walker.walk(reader, moduleDef)
        }
    }
}
