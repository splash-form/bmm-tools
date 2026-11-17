package org.splashform.bmmRepository

import org.splashform.bmmCompiler.BmmModelBuilder
import org.splashform.bmmCompiler.BmmCompiler
import org.splashform.bmmModel.definitions.BmmDefinitions
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.Logger
import org.splashform.grammarUtils.logger.CompileStatusReporter
import org.splashform.grammarUtils.logger.CompilerOptions
import java.io.File

class BmmRepositoryModelDescriptor(builder: BmmModelBuilder) {
    val model: BmmModel
        get() = builder.bmmModel

    val modelId: String
        get() = model.name

    val builder: BmmModelBuilder = builder

    val errorReporter: CompileStatusReporter
        get() = builder.errorReporter
}

/**
 * A BMM source repository.
 *
 * @param key a unique key for this repository, e.g. the name of the repository
 * @param absPath the absolute path to the root directory of the repository
 */
class BmmRepository(key: String, absPath: String) {

    init {
        require(File(absPath).isDirectory) {"Root directory must be a directory: $absPath"}
    }

    // unique key for this repository
    val key = key

    // location of the BMM source repository
    val absSrcRepoDir = File(absPath)

    // location of the BMM source files in the source repository; should be at /bmm
    val absBmmSrcDir = File(absSrcRepoDir, BmmDefinitions.BMM_FILES_LOCATION)

    /** This will always be <rootDir>/_repo.json */
    val definitionFile: File = definitionFile(absPath)

    /** True if this repository has no [definitionFile]: its [definition] is then a default one. */
    val isDefinitionMissing: Boolean
        get() = !definitionFile.isFile

    /**
     * The definition of this repository, read from its [definitionFile]; if it has none (or it
     * cannot be read), an error is logged to [logger], and a default definition used: named after
     * the repository directory, with no issuer or release.
     */
    val definition: BmmRepositoryDefinition
        get() = definitionCache ?: readDefinition().also { it -> definitionCache = it }

    /**
     * Why this repository cannot be published (e.g. as documentation or ontologies), or null if
     * it can: it must have a [definitionFile], giving at least its release (which is part of the
     * identifiers of what is published).
     */
    val publishingProblem: String?
        get() = when {
            isDefinitionMissing -> "BMM repository $absSrcRepoDir has no $DEFINITION_FILE_NAME: it cannot be published"
            definition.release.isEmpty() -> "BMM repository $absSrcRepoDir: $DEFINITION_FILE_NAME gives no release: it cannot be published"
            else -> null
        }

    /**
     * Where the compiler messages of this repository go (the errors and warnings of its models, and
     * whether its compilation failed): by default, the process-wide [Logger]; e.g. in a GUI, the
     * console of the window showing this repository.
     */
    var logger: Logger = Logger

    /** The level of the compiler messages of this repository reported to its [logger]. */
    var reportingLevel: LogLevel = CompilerOptions.reportingLevel

    /**
     * Add a new BMM model in the internal representation of this repository, and load it.
     */
    fun addModel(issuerModelDir: File, topLevelModelDirName: String) {
        val builder = BmmModelBuilder(absBmmSrcDir, issuerModelDir, topLevelModelDirName, definition.release, logger, reportingLevel)
        items[builder.modelId] = BmmRepositoryModelDescriptor(builder)
        builder.loadModel()
    }

    fun hasModel(modelName: String): Boolean {
        return items.containsKey(modelName)
    }

    /**
     * Get a BMM model by key.
     */
    fun bmmModel(aModelKey: String): BmmModel? {
        return items[aModelKey]!!.model
    }

    /**
     * The compiler of this repository, created on first use (so only once this repository is
     * fully constructed).
     */
    val bmmCompiler: BmmCompiler by lazy { BmmCompiler(this) }

    /**
     * Discard all previously accumulated models.
     */
    fun clear() {
        items.clear()
    }

    /**
     * All validated models, keyed by model_id.
     */
    val items: MutableMap<String, BmmRepositoryModelDescriptor> = mutableMapOf()

    /**
     * The models of this repository, keyed by model_id.
     */
    val bmmModels: Map<String, BmmModel>
        get() = items.mapValues { it -> it.value.model }

    private var definitionCache: BmmRepositoryDefinition? = null

    private fun readDefinition(): BmmRepositoryDefinition =
        when {
            isDefinitionMissing -> {
                logger.error { "BMM repository $absSrcRepoDir has no $DEFINITION_FILE_NAME: using defaults (name '${absSrcRepoDir.name}', no issuer, no release)" }
                defaultDefinition()
            }
            else -> runCatching { BmmRepositoryDefinition.readFrom(definitionFile) }.getOrElse { it ->
                logger.error { "cannot read $definitionFile: ${it.message}; using defaults (name '${absSrcRepoDir.name}', no issuer, no release)" }
                defaultDefinition()
            }
        }

    private fun defaultDefinition(): BmmRepositoryDefinition = BmmRepositoryDefinition(name = absSrcRepoDir.name)

    companion object {
        const val DEFINITION_FILE_NAME: String = "_repo.json"
        fun definitionFile(path: String): File = File(File(path).canonicalPath, DEFINITION_FILE_NAME)
    }

}
