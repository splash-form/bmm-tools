package org.splashform.terminology

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.io.File
import java.io.IOException

/**
 * The terminologies and units used by the SPLASH tools ([access]), from the repositories given in
 * the config file of the BMM tools (`~/.config/splash/bmmwb.cfg.json`), by its members
 * `terminology` and `units`; or, if it has none, [DEFAULT_TERMINOLOGY_DIR] and [DEFAULT_UNITS_DIR].
 * The repositories are read on first use of [access], from the config file unless [configure] or
 * [readConfig] was called first; [configure] again makes them read afresh.
 */
object TerminologyEnv {

    /** The config file of the BMM tools, as `BmmEnv.DEFAULT_CONFIG_FILE`. */
    val DEFAULT_CONFIG_FILE: File = File(System.getProperty("user.home"), ".config${File.separator}splash${File.separator}bmmwb.cfg.json")

    val DEFAULT_TERMINOLOGY_DIR: File = File(System.getProperty("user.home"), "Splash${File.separator}splashlang${File.separator}terminology")

    val DEFAULT_UNITS_DIR: File = File(System.getProperty("user.home"), "Splash${File.separator}splashlang${File.separator}units")

    /** The member of the config file giving the directory of the terminology repository. */
    const val TERMINOLOGY: String = "terminology"

    /** The member of the config file giving the directory of the units repository. */
    const val UNITS: String = "units"

    /** The directory of the terminology repository in use. */
    var terminologyDir: File = DEFAULT_TERMINOLOGY_DIR
        private set

    /** The directory of the units repository in use. */
    var unitsDir: File = DEFAULT_UNITS_DIR
        private set

    /** The terminologies and units, read on first use. */
    val access: TerminologyAccess
        get() = synchronized(this) {
            if (!isConfigured)
                readConfig(DEFAULT_CONFIG_FILE)
            current ?: TerminologyAccess(TerminologyRepository(terminologyDir), UnitsRepository(unitsDir)).also { it -> current = it }
        }

    /** [access], if there is a terminology repository; null if not (e.g. to skip checking references to it). */
    val availableAccess: TerminologyAccess?
        get() = access.takeIf { it -> it.terminologies.isValid }

    /** Why the repositories cannot be used, if they cannot (not directories of them), e.g. for the log. */
    fun repositoryProblems(): List<String> =
        listOfNotNull(
            "no terminology repository (${TerminologyRepository.CODE_SYSTEMS_FILE}) at ${terminologyDir.path}".takeIf { _ -> !access.terminologies.isValid },
            "no units repository (${UnitsRepository.PROPERTIES_FILE}) at ${unitsDir.path}".takeIf { _ -> !access.units.isValid }
        ) + access.problems

    /** Use the repositories at [terminologyDir] and [unitsDir], read afresh on the next use of [access]. */
    fun configure(terminologyDir: File, unitsDir: File) {
        synchronized(this) {
            this.terminologyDir = terminologyDir
            this.unitsDir = unitsDir
            current = null
            isConfigured = true
        }
    }

    /**
     * Use the repositories given in the config [file] (its members `terminology` and `units`,
     * each the default if absent). Returns why the file could not be read; null if it could, or
     * if there is none (the defaults then being used).
     */
    fun readConfig(file: File): String? {
        val (root, error) = configRoot(file)
        fun dir(member: String, default: File): File = (root[member] as? JsonPrimitive)?.content?.let { it -> File(it) } ?: default
        configure(dir(TERMINOLOGY, DEFAULT_TERMINOLOGY_DIR), dir(UNITS, DEFAULT_UNITS_DIR))
        return error
    }

    // ---- Implementation ----

    private var current: TerminologyAccess? = null

    /** The root object of the config [file] (empty if none, or if it cannot be read), and why it cannot be read, if so. */
    private fun configRoot(file: File): Pair<JsonObject, String?> {
        val empty = JsonObject(emptyMap())
        if (!file.isFile)
            return empty to null
        return try {
            when (val root = json.parseToJsonElement(file.readText())) {
                is JsonObject -> root to null
                else -> empty to "${file.path}: the root is not a JSON object"
            }
        } catch (e: SerializationException) {
            empty to "${file.path}: ${e.message}"
        } catch (e: IOException) {
            empty to "${file.path}: ${e.message}"
        }
    }

    private var isConfigured: Boolean = false

    @OptIn(ExperimentalSerializationApi::class)
    private val json: Json = Json { isLenient = true }
}
