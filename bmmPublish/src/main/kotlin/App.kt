package org.splashform.app

import java.io.File


fun main(args: Array<String>) {
    val programName = "BmmPublisher"  // hardcoded application name
    if (args.size < 2) {
        println("Usage: $programName <BMM absolute source root> <absolute publish root> <extension>")
        println("Example: $programName /path/src/bmm /publish/bmm bmml")
        return
    }

    val absSrcDir = args[0]
    val absTargetDir = args[1]
    val srcfileExt = args[2].removePrefix(".")  // handle both "txt" and ".txt"

    val fullDir = File(absSrcDir)
    if (!fullDir.exists() || !fullDir.isDirectory) {
        println("Error: '$absSrcDir' is not a valid directory")
        return
    }

    val adocProcessor = AdocProcessor( absSrcDir, absTargetDir, srcfileExt)
    adocProcessor.readBmmLibrary()
    adocProcessor.publishBmmModels()

}


