package org.splashform.elParser.cadlReader

import org.antlr.v4.kotlinruntime.*
import org.antlr.v4.kotlinruntime.tree.ParseTreeWalker
import org.splashform.elParser.common.SyntaxReader
import org.splashform.elParser.generated.Cadl2Lexer
import org.splashform.elParser.generated.Cadl2Parser
import org.splashform.elReader.cadlReader.Cadl2ReaderListener

class Cadl2Reader  // -------------- Creation ------------------
    (logging: Boolean, keepAntlrErrors: Boolean) : SyntaxReader<Cadl2Lexer, Cadl2Parser>(logging, keepAntlrErrors) {
    // -------------- Implementation ------------------
    override fun createLexerParser(textStream: CharStream) {
        val newLexer = Cadl2Lexer(textStream)
        lexer = newLexer
        parser = Cadl2Parser(CommonTokenStream(newLexer))
    }

    override fun doParse(lineOffset: Int) {
        // set up the top-level Error collector that will collect
        // errors from subordinate parts, each with its own syntax
        errorCollector = Cadl2ReaderErrorCollector()
        errorCollector!!.cadlErrors = errors

        // do the parse
        val ccoObjectCtx = parser!!.cComplexObject()

        // traverse if artefact well-formed
        if (errors?.hasNoErrors() ?: false) {
            val walker = ParseTreeWalker()
            val reader = Cadl2ReaderListener(errorCollector, lineOffset)
            walker.walk(reader, ccoObjectCtx)
        }
    }

     var errorCollector: Cadl2ReaderErrorCollector = Cadl2ReaderErrorCollector()
}
