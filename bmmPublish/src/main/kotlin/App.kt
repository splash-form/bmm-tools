@file:JvmName("BmmPublisher")

package org.splashform.app

import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.Logger
import org.splashform.grammarUtils.LoggerConfig
import org.splashform.publisher.Publisher
import org.splashform.splash.SplashPublishDefinitions
import java.io.File

import kotlinx.cli.ArgParser
import kotlinx.cli.ArgType
import kotlinx.cli.default
import kotlinx.cli.required
import org.splashform.bmmCompiler.BmmCompiler
import kotlin.io.path.Path
import kotlin.io.path.name

object AppConfig {
    var source: String = "."
    var output: String = "/tmp"
    var navGen: Boolean = false
    var bmmlGen: Boolean = false
    var logging: String = "warn"
    var relDocRoot: String = "/"
}

private const val PROGRAM_NAME = "BmmPublisher"

fun parseArgs(args: Array<String>) {

    // A fresh parser per call: option delegates register on the parser instance,
    // so a module-level singleton would double-register when parseArgs runs twice
    // in one process (e.g. an embedding host invoking main() repeatedly).
    val parser = ArgParser(PROGRAM_NAME)

    val source by parser.option(
        type = ArgType.String,
        fullName = "source",
        shortName = "s",
        description = "source BMM directory (absolute)"
    ).required()

    val output by parser.option(
        type = ArgType.String,
        fullName = "output",
        shortName = "o",
        description = "output directory (absolute)"
    ).required()

    val navGen by parser.option(
        type = ArgType.Boolean,
        fullName = "nav-gen",
        shortName = "n",
        description = "Generate navigation files"
    ).default(false)

    val bmmlGen by parser.option(
        type = ArgType.Boolean,
        fullName = "bmml-gen",
        shortName = "b",
        description = "Generate BMML files"
    ).default(false)

    val logging by parser.option(
        type = ArgType.String,
        fullName = "logging level: debug | trace | info | warn | error",
        shortName = "l",
        description = "Enable logging"
    ).default("warn")

    parser.parse(args)

    // set the global config
    AppConfig.source = source
    AppConfig.output = output
    AppConfig.navGen = navGen
    AppConfig.bmmlGen = bmmlGen
    AppConfig.logging = logging
}

fun parseOrFail(args: Array<String>) {
    try {
        parseArgs(args)
    } catch (e: Exception) {
        val usage = "Usage:\n  $PROGRAM_NAME -s|--source <source-dir> -o|--output <output-dir> " +
            "[--nav-gen] [--bmml-gen] [--logging <debug | trace | info | warn | error>]"
        System.err.println("Error: ${e.message}")
        System.err.println()
        System.err.println(usage)
        // Throw rather than exitProcess() so an embedding host (e.g. the IntelliJ
        // BMML plugin) can surface the failure instead of having its JVM killed.
        throw IllegalArgumentException("Invalid $PROGRAM_NAME arguments: ${e.message}", e)
    }
}

fun main(args: Array<String>) {

    parseOrFail(args)

    // set up logging, unless an embedding host has already installed a sink
    // (the IntelliJ BMML plugin routes this to its tool-window console)
    if (Logger.sink == null) {
        LoggerConfig.autoDetect(LogLevel.entries.firstOrNull { it ->
            it.name.equals(AppConfig.logging, ignoreCase = true)
        } ?: LogLevel.WARN)
    }

    // check if source directory actually valid
    val absSrcDir = AppConfig.source
    val absSrcDirFile = File(absSrcDir)
    if (!absSrcDirFile.exists() || !absSrcDirFile.isDirectory) {
        throw IllegalArgumentException("Error: '$absSrcDir' is not a valid directory")
    }

    // Build the BMM library; it will be in BmmModelAccess.bmmModels
    BmmCompiler.readRepository(absSrcDir)

    if (!BmmCompiler.phaseFailed) {

        // this is the location for generated class and UML files, which for an Antora
        // site, go under /modules/ROOT/examples; in our case, we add /bmm to the end,
        // since /ROOT/examples can contain anything
        val absTargetGenDir = "${AppConfig.output}${SplashPublishDefinitions.antoraRelativeGenDir}"
        val absTargetGenDirFile = File(absTargetGenDir)
        if (!absTargetGenDirFile.exists() || !absTargetGenDirFile.isDirectory) {
            absTargetGenDirFile.mkdirs()
        }

        // this is the location for the Antora site itself, which is under /modules
        // This publisher generates default site files.
        val absTargetSiteDir = "${AppConfig.output}${SplashPublishDefinitions.antoraRelativeSiteDir}"
        val targetSiteRootPath = Path(AppConfig.output)

        // create a site relative doc root path like /splash-doc/latest
        AppConfig.relDocRoot = "${File.separator}${targetSiteRootPath.name}"

        Publisher.publishBmmModels(absTargetGenDir, absTargetSiteDir)
    }
}


