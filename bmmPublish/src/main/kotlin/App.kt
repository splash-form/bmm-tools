package org.splashform.app

import org.splashform.bmmBuilder.BmmBuilderManager
import java.io.File


fun main(args: Array<String>) {
    val programName = "BmmPublisher"  // hardcoded application name
    if (args.size < 3) {
        println("Usage: $programName <directory> <extension>")
        println("Example: $programName /path/to/dir txt")
        return
    }

    val dirArg = args[0]
    val extension = args[1].removePrefix(".")  // handle both "txt" and ".txt"
    val dirRelTargetArg = args[2]

    val absRootDir = File(dirArg).parent
    val relRootDir = File(dirArg).name

    val fullDir = File("$absRootDir/$relRootDir")
    if (!fullDir.exists() || !fullDir.isDirectory) {
        println("Error: '$dirArg' is not a valid directory")
        return
    }

    val adocProcessor = AdocProcessor(absRootDir, relRootDir, extension, dirRelTargetArg)
    adocProcessor.readBmmLibrary()

    // TODO: check errors



}


