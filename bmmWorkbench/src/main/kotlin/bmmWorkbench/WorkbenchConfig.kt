package org.splashform.bmmWorkbench

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.splashform.grammarUtils.LogLevel
import bmmCompiler.BmmEnv

/** A publishing job of the config: the job [name] of [kind]. */
data class JobId(val kind: PublisherKind, val name: String)

/**
 * The config of the workbench, kept over sessions in the JSON [file] (see [DEFAULT_FILE]):
 * the logging level; the BMM repositories ("reference models") that can be loaded, by tag, and
 * the one loaded last; and the publishing jobs, by kind and name, each publishing one of those
 * repositories, by tag (its `source`). Other contents of the file
 * (other keys, kinds of jobs not known) are kept as they are when it is saved.
 *
 * The file is read leniently (e.g. strings need not be quoted). If it cannot be read, [loadError]
 * says why, and it is not saved, so that it is not overwritten with what could be read of it. Nor
 * is it saved if changed by something else since read or saved (e.g. edited by the user): it is
 * to be read again first (see [reloadIfChanged]).
 */
class WorkbenchConfig(file: File) {

    val file: File = file

    /** Why the file could not be read; null if it could, or if there is no file yet. */
    var loadError: String? = null
        private set

    var loggingLevel: LogLevel = LogLevel.WARN

    /** Root directories of the BMM repositories that can be loaded, by tag, in order. */
    var referenceModels: Map<String, String> by mutableStateOf(emptyMap())
        private set

    /** Tag of the repository of [referenceModels] loaded last; null if none. */
    var currentReferenceModel: String? by mutableStateOf(null)
        private set

    /** The settings of the publishing jobs, by kind, then by name (in order). */
    var jobs: Map<PublisherKind, Map<String, JobSettings>> by mutableStateOf(emptyMap())
        private set

    /** Path of the repository [currentReferenceModel]; null if none. */
    val currentReferenceModelPath: String?
        get() = currentReferenceModel?.let { it -> referenceModels[it] }

    /** The modification time of the file when last read or saved; 0 if there was none. */
    private var fileTime: Long = 0

    /** Top level members of the file not known here, kept as they are. */
    private var otherMembers: Map<String, JsonElement> = emptyMap()

    /** Members of the publishing profiles of the file that are not of a known [PublisherKind], kept as they are. */
    private var otherProfiles: Map<String, JsonElement> = emptyMap()

    init {
        load()
    }

    // ---- Reference models ----

    /**
     * Make the repository at [path] the [currentReferenceModel], adding it to the
     * [referenceModels] (tagged with the name of its directory) if not there already.
     */
    fun useReferenceModel(path: String) {
        val absolutePath = File(path).absolutePath
        val tag = referenceModels.entries.firstOrNull { it -> File(it.value).absolutePath == absolutePath }?.key
            ?: newTag(File(absolutePath).name.ifEmpty { "bmm" }).also { it -> referenceModels = referenceModels + (it to absolutePath) }
        currentReferenceModel = tag
    }

    /** [base], or if a tag already, [base] with the first number from 2 not making it one. */
    private fun newTag(base: String): String =
        when {
            base !in referenceModels -> base
            else -> generateSequence(2) { it -> it + 1 }.map { it -> "$base-$it" }.first { it -> it !in referenceModels }
        }

    // ---- Jobs ----

    fun jobSettings(job: JobId): JobSettings? = jobs[job.kind]?.get(job.name)

    /** Set the settings of [job] to [settings], adding it if new (after the other jobs of its kind). */
    fun putJob(job: JobId, settings: JobSettings) {
        jobs = jobs + (job.kind to ((jobs[job.kind] ?: emptyMap()) + (job.name to settings)))
    }

    fun removeJob(job: JobId) {
        jobs[job.kind]?.let { it -> jobs = jobs + (job.kind to (it - job.name)) }
    }

    // ---- File ----

    /**
     * Write the config to [file] (replacing it as a whole, so that a failure leaves it as it
     * was), creating its directory if need be. Returns why it could not be written; null if it
     * was.
     */
    fun save(): String? {
        loadError?.let { it -> return "the config file ${file.path} could not be read ($it), so it is not overwritten" }
        if (isChanged)
            return "the config file ${file.path} was changed by something else since read, so it is not overwritten"
        return try {
            file.absoluteFile.parentFile?.mkdirs()
            val temporary = File(file.absoluteFile.parentFile, "${file.name}.tmp")
            temporary.writeText(json.encodeToString(JsonElement.serializer(), toJson()) + "\n")
            Files.move(temporary.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
            fileTime = file.lastModified()
            null
        } catch (e: IOException) {
            e.message ?: e.toString()
        }
    }

    /** True if the file was changed (or created, or deleted) by something else since read or saved. */
    val isChanged: Boolean
        get() = file.lastModified() != fileTime

    /**
     * Read the file again if [isChanged]; true if so. If it cannot be read now, [loadError] says
     * why, and the config is left as it was.
     */
    fun reloadIfChanged(): Boolean {
        if (!isChanged)
            return false
        loadError = null
        load()
        return true
    }

    private fun load() {
        fileTime = file.lastModified()
        if (!file.isFile)
            return
        try {
            val root = json.parseToJsonElement(file.readText()) as? JsonObject
                ?: throw SerializationException("the root is not a JSON object")
            fromJson(root)
        } catch (e: SerializationException) {
            loadError = e.message ?: e.toString()
        } catch (e: IllegalArgumentException) {
            loadError = e.message ?: e.toString()
        } catch (e: IOException) {
            loadError = e.message ?: e.toString()
        }
    }

    private fun fromJson(root: JsonObject) {
        loggingLevel = (root[LOGGING_LEVEL] as? JsonPrimitive)?.let { it -> logLevel(it.content) } ?: LogLevel.WARN
        referenceModels = (root[REFERENCE_MODELS] as? JsonObject)
            ?.mapNotNull { (tag, path) -> (path as? JsonPrimitive)?.let { it -> tag to it.content } }?.toMap()
            ?: emptyMap()
        currentReferenceModel = (root[CURRENT_REFERENCE_MODEL] as? JsonPrimitive)?.content?.takeIf { it -> it in referenceModels }
        val profiles = root[PUBLISHING_PROFILES] as? JsonObject ?: JsonObject(emptyMap())
        jobs = profiles.mapNotNull { (key, value) ->
            val kind = PublisherKind.withKey(key)
            val kindJobs = value as? JsonObject
            when {
                kind == null || kindJobs == null -> null
                else -> kind to kindJobs.mapNotNull { (name, settings) -> (settings as? JsonObject)?.let { it -> name to canonicalSettings(it) } }.toMap()
            }
        }.toMap()
        otherProfiles = profiles.filterKeys { it -> PublisherKind.withKey(it) == null || profiles[it] !is JsonObject }
        otherMembers = root.filterKeys { it -> it !in KNOWN_MEMBERS }
    }

    /**
     * [settings] with their keys made those of the [JobParameter]s they stand for, and their
     * source a tag of the [referenceModels]: if the root directory of one (as in earlier
     * versions of the file), its tag.
     */
    private fun canonicalSettings(settings: JsonObject): JobSettings {
        val canonical = settings.entries.associate { it -> JobParameter.canonicalKey(it.key) to it.value }
        val source = JobParameter.SOURCE.stringIn(canonical).trim()
        val tag = when {
            source.isEmpty() || source in referenceModels -> null
            else -> referenceModels.entries.firstOrNull { it -> File(it.value).absoluteFile == File(source).absoluteFile }?.key
        }
        return when (tag) {
            null -> canonical
            else -> canonical + (JobParameter.SOURCE.key to JsonPrimitive(tag))
        }
    }

    private fun toJson(): JsonObject {
        val members = linkedMapOf<String, JsonElement>()
        members[LOGGING_LEVEL] = JsonPrimitive(loggingLevel.name.lowercase())
        members[REFERENCE_MODELS] = JsonObject(referenceModels.mapValues { it -> JsonPrimitive(it.value) })
        currentReferenceModel?.let { it -> members[CURRENT_REFERENCE_MODEL] = JsonPrimitive(it) }
        val profiles = linkedMapOf<String, JsonElement>()
        PublisherKind.entries.forEach { kind ->
            jobs[kind]?.let { it -> profiles[kind.key] = JsonObject(it.mapValues { job -> JsonObject(job.value) }) }
        }
        profiles.putAll(otherProfiles)
        members[PUBLISHING_PROFILES] = JsonObject(profiles)
        members.putAll(otherMembers)
        return JsonObject(members)
    }

    companion object {
        /** The config file of the workbench: that of the BMM tools, `~/.config/splash/bmmwb.cfg.json`. */
        val DEFAULT_FILE: File = BmmEnv.DEFAULT_CONFIG_FILE

        const val LOGGING_LEVEL: String = "logging-level"
        const val REFERENCE_MODELS: String = BmmEnv.REFERENCE_MODELS
        const val CURRENT_REFERENCE_MODEL: String = "current_reference_model"
        const val PUBLISHING_PROFILES: String = "publishing_profiles"

        private val KNOWN_MEMBERS: Set<String> = setOf(LOGGING_LEVEL, REFERENCE_MODELS, CURRENT_REFERENCE_MODEL, PUBLISHING_PROFILES)

        @OptIn(ExperimentalSerializationApi::class)
        private val json: Json = Json {
            isLenient = true
            prettyPrint = true
            prettyPrintIndent = "  "
        }
    }
}
