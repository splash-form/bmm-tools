package org.splashform.terminology

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.splashform.grammarUtils.config.SplashConfig
import java.io.File
import java.io.IOException

/**
 * The terminologies and units used by the SPLASH tools ([access]), from the repositories given in
 * the config file of the SPLASH tools (`~/.config/splash/splash-wb.cfg.json`, see `SplashConfig`), by the
 * `repository` of its `terminology` and of its `knowledge` (the units: the directory `units` of the
 * knowledge repository); or, if it has none, [DEFAULT_TERMINOLOGY_DIR] and [DEFAULT_KNOWLEDGE_DIR].
 * The repositories are read on first use of [access], from the config file unless [configure] or
 * [readConfig] was called first; [configure] again makes them read afresh.
 */
object TerminologyEnv {

    /** The config file of the SPLASH tools: `~/.config/splash/splash-wb.cfg.json` (see [SplashConfig]). */
    val DEFAULT_CONFIG_FILE: File = SplashConfig.DEFAULT_FILE

    val DEFAULT_TERMINOLOGY_DIR: File = File(System.getProperty("user.home"), "Splash${File.separator}splashlang${File.separator}terminology")

    val DEFAULT_KNOWLEDGE_DIR: File = File(System.getProperty("user.home"), "Splash${File.separator}splashlang${File.separator}knowledge")

    /** The directory of the units in the knowledge repository. */
    const val UNITS_DIR: String = "units"

    /** The member of the config file's `terminology` and `knowledge` giving the directory of their repository. */
    private const val REPOSITORY: String = SplashConfig.Terminology.REPOSITORY

    /** The directory of the terminology repository in use. */
    var terminologyDir: File = DEFAULT_TERMINOLOGY_DIR
        private set

    /** The directory of the knowledge repository in use. */
    var knowledgeDir: File = DEFAULT_KNOWLEDGE_DIR
        private set

    /** The directory of the units in use: the directory [UNITS_DIR] of the [knowledgeDir]. */
    val unitsDir: File
        get() = File(knowledgeDir, UNITS_DIR)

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
            "no units ($UNITS_DIR/${UnitsRepository.PROPERTIES_FILE}) in the knowledge repository at ${knowledgeDir.path}".takeIf { _ -> !access.units.isValid }
        ) + access.problems

    /** Use the repositories at [terminologyDir] and [knowledgeDir], read afresh on the next use of [access]. */
    fun configure(terminologyDir: File, knowledgeDir: File) {
        synchronized(this) {
            this.terminologyDir = terminologyDir
            this.knowledgeDir = knowledgeDir
            current = null
            isConfigured = true
        }
    }

    /**
     * Use the repositories given in the config [file] (the `repository` of its `terminology` and of
     * its `knowledge`, each the default if absent). Returns why the file could not be read; null if
     * it could, or if there is none (the defaults then being used).
     */
    fun readConfig(file: File): String? {
        val (root, error) = configRoot(file)
        fun dir(section: String, default: File): File =
            ((root[section] as? JsonObject)?.get(REPOSITORY) as? JsonPrimitive)?.content?.let { it -> File(it) } ?: default
        configure(dir(SplashConfig.TERMINOLOGY, DEFAULT_TERMINOLOGY_DIR), dir(SplashConfig.KNOWLEDGE, DEFAULT_KNOWLEDGE_DIR))
        return error
    }

    // ---- Implementation ----

    private var current: TerminologyAccess? = null

    /**
     * The root object of the config [file] (empty if there is none, or if it cannot be read), and
     * why it cannot be read, if so.
     */
    private fun configRoot(file: File): Pair<JsonObject, String?> {
        val empty = JsonObject(emptyMap())
        return try {
            SplashConfig.rootOf(file) to null
        } catch (e: SerializationException) {
            empty to (e.message ?: e.toString()).let { it -> if (it.startsWith(file.path)) it else "${file.path}: $it" }
        } catch (e: IOException) {
            empty to "${file.path}: ${e.message}"
        }
    }

    private var isConfigured: Boolean = false
}
