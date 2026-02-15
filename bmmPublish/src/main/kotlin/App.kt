package org.splashform.app

import org.splashform.utils.LogLevel
import org.splashform.utils.LoggerConfig
import java.io.File


fun main(args: Array<String>) {

    LoggerConfig.toConsole(LogLevel.TRACE)

    val programName = "BmmPublisher"  // hardcoded application name
    if (args.size < 2) {
        throw IllegalArgumentException("""
        Usage: $programName <BMM absolute source root> <absolute publish root> <extension>")
        Example: $programName /path/src/bmm /publish/bmm bmml
        """)
    }

    val absSrcDir = args[0]
    val absTargetDir = args[1]
    val srcfileExt = args[2].removePrefix(".")  // handle both "txt" and ".txt"

    val fullDir = File(absSrcDir)
    if (!fullDir.exists() || !fullDir.isDirectory) {
        throw IllegalArgumentException("Error: '$absSrcDir' is not a valid directory")
    }

    val adocProcessor = AdocProcessor( absSrcDir, absTargetDir, srcfileExt)
    adocProcessor.readBmmLibrary()
    adocProcessor.publishBmmModels()
}


