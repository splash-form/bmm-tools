package org.splashform.elParser.elReader

import org.antlr.v4.kotlinruntime.*
import org.antlr.v4.kotlinruntime.tree.ParseTreeWalker
import org.splashform.elParser.common.SyntaxReader
import org.splashform.elParser.generated.ElLexer
import org.splashform.elParser.generated.ElParser
import org.splashform.elParser.generated.ElParserBaseListener

class ElReader  // ---------------------- Creation ----------------------
    (logging: Boolean, keepAntlrErrors: Boolean) : SyntaxReader<ElLexer, ElParser>(logging, keepAntlrErrors) {

    // ---------------------- Implementation ----------------------
    override fun createLexerParser(textStream: CharStream) {
        val newLexer = ElLexer(textStream)
        lexer = newLexer
        parser = ElParser(CommonTokenStream(newLexer))
    }

    override fun doParse(lineOffset: Int) {
        val stmtBlock = parser!!.statementBlock()

        // don't bother with traversal if artefact not well-formed
        if (errors?.hasNoErrors() ?: false) {
            val walker = ParseTreeWalker()
            val reader = ElParserBaseListener()
            walker.walk(reader, stmtBlock)
        }
    }
}
