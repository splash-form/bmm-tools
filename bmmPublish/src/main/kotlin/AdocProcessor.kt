package org.splashform.app

import org.antlr.v4.kotlinruntime.CharStreams
import org.splashform.bmmParser.BmmlReader
import java.io.File

class AdocProcessor (prefixDir: String, srcRelDir:String, srcFileExt: String, targRelDir: String) {

    val prefixDir: String = prefixDir
    val srcRelDir: String = srcRelDir
    val targRelDir: String = targRelDir
    val srcFileExt: String = srcFileExt

    val reader: BmmlReader = BmmlReader(false, false)

    var errorCount = 0

    fun processFiles () {
        File("$prefixDir/$srcRelDir").walk()
            .filter { it.isFile && it.extension == srcFileExt }
            .forEach { file ->
                process(file)
                return // just do one for now
            }
    }

    fun process(file: File) {
        println(" ======================== Processing: ${file.path} ===========================")

        reader.read(CharStreams.fromFileName(file.path, Charsets.UTF_8), "bmml", 0, AdocRewriter())

        // report results
        if (reader.errors.hasErrors()) {
            errorCount++
            println("ERRORS: ----------------- ${file.path} ----------------")
            println(reader.errors.errors()[0].qualifiedMessage()) // first error only
            println()
        }
        if (reader.errors.hasWarnings()) {
            println("WARNINGS:  ----------------- ${file.path}… ----------------");
            println(reader.errors.warnings()[0].qualifiedMessage()); // first error only
            println();
        }
    }
}