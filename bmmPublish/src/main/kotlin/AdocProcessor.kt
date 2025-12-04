package org.splashform.app

import java.io.File

class AdocProcessor (prefixDir: String, srcRelDir:String, srcFileExt: String, targRelDir: String) {

    val prefixDir: String = prefixDir
    val srcRelDir: String = srcRelDir
    val targRelDir: String = targRelDir
    val srcFileExt: String = srcFileExt


    fun processFiles () {
        File("$prefixDir/$srcRelDir").walk()
            .filter { it.isFile && it.extension == srcFileExt }
            .forEach { file ->
                process(file)
            }
    }

    fun process(file: File) {
        println("Processing: ${file.path}")
        // your processing logic here
    }
}