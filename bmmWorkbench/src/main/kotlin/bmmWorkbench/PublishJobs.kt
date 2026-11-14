package org.splashform.bmmWorkbench

import java.io.File
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import org.splashform.app.publisher.BmmPublisherSettings
import org.splashform.bmmCompiler.BmmCompiler
import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.Logger
import org.splashform.grammarUtils.logger.CompilerOptions
import org.splashform.publisher.AntoraPublisher
import org.splashform.publisher.IkmPublisher

/**
 * The settings of a publishing job, by key (that of a [JobParameter], or any other key found in
 * the config file, kept as it is).
 */
typealias JobSettings = Map<String, JsonElement>

// ---- Parameters ----

enum class JobParameterType { DIRECTORY, BOOLEAN, CHOICE }

/**
 * A parameter of publishing jobs: [key] is its key in the config file (the same as the long
 * option of the `BmmPublisher` command line), [label] its name in the UI; [default] its value
 * when not set; [choices] the values it may have, if a [JobParameterType.CHOICE].
 */
enum class JobParameter(key: String, label: String, type: JobParameterType, default: JsonPrimitive, choices: List<String> = emptyList()) {
    SOURCE("source", "BMM source directory", JobParameterType.DIRECTORY, JsonPrimitive("")),
    OUTPUT("output", "Output directory", JobParameterType.DIRECTORY, JsonPrimitive("")),
    NAV_GEN("nav-gen", "Generate navigation files", JobParameterType.BOOLEAN, JsonPrimitive(false)),
    BMML_GEN("bmml-gen", "Generate BMML files", JobParameterType.BOOLEAN, JsonPrimitive(false)),
    COMPILER_REPORTING_LEVEL("compiler-reporting-level", "Compiler reporting level", JobParameterType.CHOICE, JsonPrimitive("warn"), listOf("warn", "error")),
    LOGGING_LEVEL("logging-level", "Logging level", JobParameterType.CHOICE, JsonPrimitive("warn"), listOf("error", "warn", "trace", "debug"));

    val key: String = key

    val label: String = label

    val type: JobParameterType = type

    val default: JsonPrimitive = default

    val choices: List<String> = choices

    /** The value of this parameter in [settings], as a string; [default] if not set. */
    fun stringIn(settings: JobSettings): String = ((settings[key] as? JsonPrimitive) ?: default).content

    /** The value of this parameter in [settings], as a boolean; [default] if not set, or not a boolean. */
    fun booleanIn(settings: JobSettings): Boolean =
        (settings[key] as? JsonPrimitive)?.booleanOrNull ?: default.booleanOrNull ?: false

    companion object {
        /**
         * Keys of the config file standing for those of parameters, after `_` is replaced by
         * `-` (so that e.g. `nav_gen` stands for `nav-gen`).
         */
        private val aliases: Map<String, String> = mapOf("source-dir" to SOURCE.key, "output-dir" to OUTPUT.key)

        /** The key of the parameter that [key] of the config file stands for; [key] itself if none. */
        fun canonicalKey(key: String): String {
            val hyphenated = key.replace('_', '-')
            return aliases[hyphenated] ?: entries.firstOrNull { it -> it.key == hyphenated }?.key ?: key
        }
    }
}

// ---- Publishers ----

/**
 * A kind of publishing job: [key] is that of its jobs in the `publishing_profiles` of the config
 * file; [title] its name in the UI; [parameters] those of its jobs.
 */
enum class PublisherKind(key: String, title: String, parameters: List<JobParameter>) {
    ANTORA(
        "antora_publisher", "Antora",
        listOf(JobParameter.SOURCE, JobParameter.OUTPUT, JobParameter.NAV_GEN, JobParameter.BMML_GEN, JobParameter.COMPILER_REPORTING_LEVEL, JobParameter.LOGGING_LEVEL)
    ),
    IKM(
        "ikm_publisher", "IKM",
        listOf(JobParameter.SOURCE, JobParameter.OUTPUT, JobParameter.COMPILER_REPORTING_LEVEL, JobParameter.LOGGING_LEVEL)
    );

    val key: String = key

    val title: String = title

    val parameters: List<JobParameter> = parameters

    /** The settings of a new job of this kind, publishing the repository at [source]. */
    fun newSettings(source: String): JobSettings =
        parameters.associate { it -> it.key to (if (it == JobParameter.SOURCE) JsonPrimitive(source) else it.default) }

    companion object {
        fun withKey(key: String): PublisherKind? = entries.firstOrNull { it -> it.key == key }
    }
}

// ---- Execution ----

/**
 * Run a publishing job of [kind] with [settings]: compile the BMM repository of its source, then
 * publish it to its output, reporting progress to [Logger]. The compiler reporting and logging
 * levels of the job hold while it runs. The BMM compiler and model access are process-wide, so
 * this replaces any repository loaded before. Returns true if the job succeeded.
 */
fun runPublishJob(kind: PublisherKind, settings: JobSettings): Boolean {
    val source = JobParameter.SOURCE.stringIn(settings).trim()
    val output = JobParameter.OUTPUT.stringIn(settings).trim()
    val savedReportingLevel = CompilerOptions.reportingLevel
    val savedLoggingLevel = Logger.level
    return try {
        CompilerOptions.reportingLevel = logLevel(JobParameter.COMPILER_REPORTING_LEVEL.stringIn(settings))
        Logger.level = logLevel(JobParameter.LOGGING_LEVEL.stringIn(settings))
        when {
            source.isEmpty() || !File(source).isDirectory -> {
                Logger.error { "'$source' is not a directory (${JobParameter.SOURCE.label})" }
                false
            }
            output.isEmpty() -> {
                Logger.error { "No ${JobParameter.OUTPUT.label.lowercase()}" }
                false
            }
            else -> publish(kind, settings, source, output)
        }
    } catch (e: Exception) {
        Logger.error { "${kind.title} publishing failed: ${e.message ?: e.toString()}" }
        false
    } finally {
        CompilerOptions.reportingLevel = savedReportingLevel
        Logger.level = savedLoggingLevel
    }
}

private fun publish(kind: PublisherKind, settings: JobSettings, source: String, output: String): Boolean {
    BmmPublisherSettings.source = source
    BmmPublisherSettings.output = output
    BmmPublisherSettings.navGen = kind.parameters.contains(JobParameter.NAV_GEN) && JobParameter.NAV_GEN.booleanIn(settings)
    BmmPublisherSettings.bmmlGen = kind.parameters.contains(JobParameter.BMML_GEN) && JobParameter.BMML_GEN.booleanIn(settings)
    BmmPublisherSettings.logging = JobParameter.LOGGING_LEVEL.stringIn(settings)
    BmmCompiler.loadRepository(source)
    if (BmmCompiler.phaseFailed) {
        Logger.error { "Failed to compile the BMM repository $source" }
        return false
    }
    when (kind) {
        PublisherKind.ANTORA -> AntoraPublisher.publishBmmModels()
        PublisherKind.IKM -> IkmPublisher.publishBmmModels()
    }
    return true
}

/** The log level named [name] (ignoring case); [LogLevel.WARN] if none. */
fun logLevel(name: String): LogLevel =
    LogLevel.entries.firstOrNull { it -> it.name.equals(name.trim(), ignoreCase = true) } ?: LogLevel.WARN
