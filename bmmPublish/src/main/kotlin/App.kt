import org.splashform.utils.LogLevel
import org.splashform.utils.LoggerConfig
import publisher.Publisher
import splash.SplashPublishDefinitions
import java.io.File


fun main(args: Array<String>) {

    val programName = "BmmPublisher"  // hardcoded application name
    if (args.size < 3) {
        throw IllegalArgumentException("""
        Usage: $programName <BMM absolute source root> <absolute publish root> <extension> ["ERROR" | "WARN" | "TRACE" | "DEBUG"]")
        Example: $programName /path/src/bmm /home/thomas/openEHR/openehr-doc bmml "DEBUG"
        """)
    }

    val absSrcDir = args[0]

    // this is the location for generated class and UML files, which for an Antora
    // site, go under /modules/ROOT/examples; in our case, we add /bmm to the end,
    // since /ROOT/examples can contain anything
    val absTargetGenDir = "args[1]${SplashPublishDefinitions.antoraRelativeGenDir}"

    // this is the location for the Antora site itself, which is under /modules
    // This publisher generates default site files.
    val absTargetSiteDir = "args[1]${SplashPublishDefinitions.antoraRelativeSiteDir}"

    val srcfileExt = args[2].removePrefix(".")  // handle both "txt" and ".txt"

    if (args.size == 4) {
        LoggerConfig.toConsole(LogLevel.entries.firstOrNull { it ->
            it.name.equals(args[3], ignoreCase = true)
        } ?: LogLevel.WARN)
    }

    val fullDir = File(absSrcDir)
    if (!fullDir.exists() || !fullDir.isDirectory) {
        throw IllegalArgumentException("Error: '$absSrcDir' is not a valid directory")
    }

    val publisher = Publisher(absSrcDir, absTargetGenDir, absTargetSiteDir, srcfileExt)
    publisher.readBmmLibrary()
    publisher.publishBmmModels()
}


