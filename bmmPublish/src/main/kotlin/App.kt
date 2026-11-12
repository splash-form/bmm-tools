@file:JvmName("BmmPublisher")

package org.splashform.app

import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.Logger
import org.splashform.grammarUtils.LoggerConfig
import java.io.File
import kotlinx.cli.ArgParser
import kotlinx.cli.ArgType
import kotlinx.cli.default
import kotlinx.cli.required
import org.splashform.app.publisher.BmmPublisherSettings
import org.splashform.bmmCompiler.BmmCompiler
import org.splashform.grammarUtils.logger.CompilerOptions
import org.splashform.publisher.AntoraPublisher
import org.splashform.publisher.IkmPublisher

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

    val compilerReporting by parser.option(
        type = ArgType.String,
        fullName = "compiler-reporting-level",
        shortName = "r",
        description = "Set compiler logging level: warn | error"
    ).default("warn")

    val logging by parser.option(
        type = ArgType.String,
        fullName = "logging-level",
        shortName = "l",
        description = "General logging level: debug | trace | info | warn | error"
    ).default("warn")

    parser.parse(args)

    // set options objects
    BmmPublisherSettings.source = source
    BmmPublisherSettings.output = output
    BmmPublisherSettings.navGen = navGen
    BmmPublisherSettings.bmmlGen = bmmlGen
    BmmPublisherSettings.logging = logging

    CompilerOptions.reportingLevel = LogLevel.entries.firstOrNull { it ->
        it.name.equals(compilerReporting, ignoreCase = true)
    } ?: LogLevel.WARN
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
    if (Logger.sink == null)
        LoggerConfig.autoDetect(LogLevel.entries.firstOrNull { it ->
            it.name.equals(BmmPublisherSettings.logging, ignoreCase = true)
        } ?: LogLevel.WARN)

    // check if source directory actually valid
    val absSrcDir = BmmPublisherSettings.source
    val absSrcDirFile = File(absSrcDir)
    if (!absSrcDirFile.exists() || !absSrcDirFile.isDirectory)
        throw IllegalArgumentException("Error: '$absSrcDir' is not a valid directory")

    // Build the BMM library; it will be in BmmModelAccess.bmmModels
    BmmCompiler.loadRepository(absSrcDir)
    if (!BmmCompiler.phaseFailed) {
        AntoraPublisher.publishBmmModels()
        IkmPublisher.publishBmmModels()
    }
}


