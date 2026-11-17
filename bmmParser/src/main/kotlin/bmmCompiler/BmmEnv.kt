package org.splashform.bmmCompiler

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmRepository.BmmRepository
import java.io.File
import java.io.IOException

/**
 * Environment for BMM compilation: the BMM repositories known, by key (e.g. the reference models
 * of a config file, see [readConfig]), each compiled only when its models are needed.
 */
object BmmEnv {

    val bmmRepositories: MutableMap<String, BmmRepository> = mutableMapOf()

    /** The models of all the repositories compiled. */
    val bmmModels: List<BmmModel>
        get() = bmmRepositories.values.flatMap { it -> it.bmmModels.values }

    fun addRepository(repo: BmmRepository) {
        bmmRepositories[repo.key] = repo
    }

    /** The repository whose root directory is [path], if any. */
    fun repositoryAt(path: String): BmmRepository? {
        val directory = File(path).absoluteFile
        return bmmRepositories.values.firstOrNull { it -> it.absSrcRepoDir.absoluteFile == directory }
    }

    /**
     * The repository whose root directory is [path]; if none, a new one (not compiled) added as
     * [key], replacing any of that key at another path. Null if [path] is not a directory.
     */
    fun registerRepository(key: String, path: String): BmmRepository? {
        repositoryAt(path)?.let { it -> return it }
        val directory = File(path).absoluteFile
        return when {
            directory.isDirectory -> BmmRepository(key, directory.path).also { it -> addRepository(it) }
            else -> null
        }
    }

    // ---- Config file ----

    /** The config file of the BMM tools: `~/.config/splash/bmmwb.cfg.json`. */
    val DEFAULT_CONFIG_FILE: File = File(System.getProperty("user.home"), ".config${File.separator}splash${File.separator}bmmwb.cfg.json")

    /** Key of the BMM repositories in the config file: a map of key to root directory. */
    const val REFERENCE_MODELS: String = "reference_models"

    /**
     * Read the config [file] (see [DEFAULT_CONFIG_FILE]), registering a repository (not
     * compiled) for each of its reference models (see [registerRepository]). Returns why it
     * could not be read, or which reference models are not directories; null if all went well
     * (or there is no file).
     */
    fun readConfig(file: File): String? {
        if (!file.isFile)
            return null
        val root = try {
            json.parseToJsonElement(file.readText()) as? JsonObject
                ?: return "${file.path}: the root is not a JSON object"
        } catch (e: SerializationException) {
            return "${file.path}: ${e.message}"
        } catch (e: IllegalArgumentException) {
            return "${file.path}: ${e.message}"
        } catch (e: IOException) {
            return "${file.path}: ${e.message}"
        }
        val referenceModels = (root[REFERENCE_MODELS] as? JsonObject)
            ?.mapNotNull { (key, path) -> (path as? JsonPrimitive)?.let { it -> key to it.content } }
            ?: emptyList()
        val invalid = referenceModels.filter { (key, path) -> registerRepository(key, path) == null }
        return when {
            invalid.isEmpty() -> null
            else -> "${file.path}: not BMM repository directories: " + invalid.joinToString { (key, path) -> "$key ($path)" }
        }
    }

    @OptIn(ExperimentalSerializationApi::class)
    private val json: Json = Json { isLenient = true }
}
