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
import org.splashform.publisher.writer.BmmPublisherSettings
import org.splashform.bmmCompiler.BmmEnv
import org.splashform.grammarUtils.logger.CompilerOptions
import org.splashform.grammarUtils.config.SplashConfig
import org.splashform.bmmOntology.IkmIriScheme
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.splashform.publisher.writer.AntoraPublisher
import org.splashform.publisher.writer.IkmPublisher
import org.splashform.publisher.uml.UmlRendererKind
import org.splashform.publisher.uml.UmlRendering
import org.splashform.publisher.uml.UmlRenderer
import org.splashform.publisher.uml.UmlRepositoryUpdater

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
        description = "source BMM repository: a reference model of the config file, or a directory (absolute)"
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

    val terminology by parser.option(
        type = ArgType.String,
        fullName = "terminology",
        description = "SPLASH terminology repository (directory) to publish as the terminology pages of the site"
    ).default("")

    val knowledge by parser.option(
        type = ArgType.String,
        fullName = "knowledge",
        description = "knowledge repository (directory) to publish as the knowledge pages of the site (the units)"
    ).default("")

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

    val orgRootUri by parser.option(
        type = ArgType.String,
        fullName = "org-root-uri",
        description = "root URI of the organisation of the IKM ontologies (default: the config file's ${SplashConfig.KG_ORG_ROOT_URI}, else ${IkmIriScheme.DEFAULT_ORG_ROOT})"
    ).default("")

    val tirsIkmRootIri by parser.option(
        type = ArgType.String,
        fullName = "tirs-ikm-root-iri",
        description = "root IRI of the tool and base ontologies, IKM and TIRS (default: the config file's ${SplashConfig.TIRS_IKM_ROOT_IRI}, else ${IkmIriScheme.DEFAULT_TIRS_IKM_ROOT})"
    ).default("")

    val umlRenderer by parser.option(
        type = ArgType.Choice(
            UmlRendererKind.entries,
            { it -> UmlRendererKind.named(it) ?: throw IllegalArgumentException("--uml-renderer: '$it' is not one of ${UmlRendererKind.entries.map { it -> it.configName }}") },
            { it -> it.configName }
        ),
        fullName = "uml-renderer",
        description = "renderer of the UML diagrams (default: the config file's ${SplashConfig.UML_RENDERING}, else ${UmlRendererKind.LOCAL.configName})"
    )

    val umlUpdate by parser.option(
        type = ArgType.Boolean,
        fullName = "uml-update",
        description = "Update the UML diagrams of the repository (its directory ${UmlRepositoryUpdater.UML_DIR_NAME}): write the texts changed, render their images"
    ).default(false)

    val umlServerUrl by parser.option(
        type = ArgType.String,
        fullName = "uml-server-url",
        description = "URL of the server of the UML renderer kroki or plantuml_server (default: the config file's, else ${UmlRendering.DEFAULT_KROKI_URL} or ${UmlRendering.DEFAULT_PLANTUML_SERVER_URL})"
    ).default("")

    val cfg by parser.option(
        type = ArgType.String,
        fullName = "cfg",
        description = "config file of the BMM tools (default: ${BmmEnv.DEFAULT_CONFIG_FILE})"
    ).default("")

    parser.parse(args)

    // set options objects
    BmmPublisherSettings.source = source
    BmmPublisherSettings.output = output
    BmmPublisherSettings.navGen = navGen
    BmmPublisherSettings.bmmlGen = bmmlGen
    BmmPublisherSettings.terminology = terminology
    BmmPublisherSettings.knowledge = knowledge
    BmmPublisherSettings.logging = logging
    BmmPublisherSettings.orgRootUri = orgRootUri
    BmmPublisherSettings.tirsIkmRootIri = tirsIkmRootIri
    BmmPublisherSettings.umlRenderer = umlRenderer
    BmmPublisherSettings.umlServerUrl = umlServerUrl
    BmmPublisherSettings.umlUpdate = umlUpdate
    BmmPublisherSettings.cfg = cfg

    CompilerOptions.reportingLevel = LogLevel.entries.firstOrNull { it ->
        it.name.equals(compilerReporting, ignoreCase = true)
    } ?: LogLevel.WARN
}

fun parseOrFail(args: Array<String>) {
    try {
        parseArgs(args)
    } catch (e: Exception) {
        val usage = "Usage:\n  $PROGRAM_NAME -s|--source <reference-model | source-dir> -o|--output <output-dir> " +
            "[--nav-gen] [--bmml-gen] [--terminology <dir>] [--knowledge <dir>] [--logging <debug | trace | info | warn | error>] " +
            "[--org-root-uri <uri>] [--tirs-ikm-root-iri <iri>] " +
            "[--uml-update] [--uml-renderer <local | kroki | plantuml_server | none>] [--uml-server-url <url>] [--cfg <config-file>]"
        System.err.println("Error: ${e.message}")
        System.err.println()
        System.err.println(usage)
        // Throw rather than exitProcess() so an embedding host (e.g. the IntelliJ
        // BMML plugin) can surface the failure instead of having its JVM killed.
        throw IllegalArgumentException("Invalid $PROGRAM_NAME arguments: ${e.message}", e)
    }
}

/** The string of the top-level member [key] of the config [file] (e.g. [SplashConfig.KG_ORG_ROOT_URI]); empty if none, or unreadable. */
private fun configString(file: File, key: String): String =
    runCatching { (SplashConfig.rootOf(file)[key] as? JsonPrimitive)?.contentOrNull }.getOrNull().orEmpty()

fun main(args: Array<String>) {

    parseOrFail(args)

    // set up logging, unless an embedding host has already installed a sink
    // (the IntelliJ BMML plugin routes this to its tool-window console)
    if (Logger.sink == null)
        LoggerConfig.autoDetect(LogLevel.entries.firstOrNull { it ->
            it.name.equals(BmmPublisherSettings.logging, ignoreCase = true)
        } ?: LogLevel.WARN)

    // read the config file: the BMM repositories it names become known (not compiled)
    val cfgFile = BmmPublisherSettings.cfg.takeIf { it -> it.isNotEmpty() }?.let { it -> File(it) } ?: BmmEnv.DEFAULT_CONFIG_FILE
    BmmEnv.readConfig(cfgFile)?.let { it -> Logger.warn { "Config file: $it" } }

    // the roots of the IKM ontologies: the command line's, else the config file's
    if (BmmPublisherSettings.orgRootUri.isBlank())
        BmmPublisherSettings.orgRootUri = configString(cfgFile, SplashConfig.KG_ORG_ROOT_URI)
    if (BmmPublisherSettings.tirsIkmRootIri.isBlank())
        BmmPublisherSettings.tirsIkmRootIri = configString(cfgFile, SplashConfig.TIRS_IKM_ROOT_IRI)

    // the rendering of the UML diagrams: the config file's, the command line's renderer and
    // server URL replacing its own
    val configRendering = runCatching { UmlRendering.fromConfig(SplashConfig.rootOf(cfgFile)) }.getOrDefault(UmlRendering())
    BmmPublisherSettings.umlRendering = configRendering.copy(
        renderer = BmmPublisherSettings.umlRenderer ?: configRendering.renderer,
        serverUrl = BmmPublisherSettings.umlServerUrl.ifBlank { configRendering.serverUrl },
    )

    // the source: a reference model of the config file, by name; else a directory (that of a
    // reference model of the config file, if any, else not in it, e.g. if there is no config
    // file); its models will be in repository.bmmModels once compiled
    val source = BmmPublisherSettings.source
    val repository = BmmEnv.bmmRepositories[source]
        ?: BmmEnv.registerRepository(File(source).absoluteFile.name, source)
        ?: throw IllegalArgumentException("Error: '$source' is neither a reference model of ${cfgFile.path} nor a directory")
    repository.publishingProblem?.let { it -> throw IllegalStateException("Error: $it") }
    repository.clear()
    repository.bmmCompiler.loadRepository()
    if (!repository.bmmCompiler.phaseFailed) {
        // the UML diagrams of the repository updated first, if asked, so that the site has them as they are
        if (BmmPublisherSettings.umlUpdate) {
            val renderer = UmlRenderer.of(BmmPublisherSettings.umlRendering)
            Logger.warn { "Updating the UML diagrams of ${repository.absSrcRepoDir}, rendered by ${renderer?.description ?: "none"}" }
            val updater = UmlRepositoryUpdater(File(repository.absSrcRepoDir, UmlRepositoryUpdater.UML_DIR_NAME), repository.absBmmSrcDir, renderer)
            val report = updater.update(updater.diagrams(repository.bmmModels.values))
            report.failed.forEach { (file, message) -> Logger.error { "UML diagram not rendered: ${file.path}: $message" } }
            Logger.warn { report.summary }
        }
        AntoraPublisher.publishBmmModels(repository.bmmModels, repository)
        IkmPublisher.publishBmmModels(repository.bmmModels)
    }
}
