package bmmModel.model

import bmmModel.definitions.BmmDefinitions

/**
 * Parent of persistable forms of BMM_MODEL. Defines the abstract interface and some common implementation
 * elements for descendants, which provide concrete persistence formats.
 *
 * Converted from Eiffel BMM_SCHEMA class.
 * Note: This is a simplified version without the validation infrastructure.
 */
abstract class BmmSchema : BmmModelMetadata {

    // ------------ Definitions ------------

    companion object {
        const val DEFAULT_MODEL_OPTION_CLASS_NAME = "Any"
        const val DEFAULT_MODEL_LIFECYCLE_STATE = "Initial"
        const val DEFAULT_MODEL_NAME = "Unknown"
        const val DEFAULT_MODEL_REVISION = "Unknown"
        const val DEFAULT_MODEL_AUTHOR = "Unknown"
        const val DEFAULT_MODEL_DESCRIPTION = "(none)"

        const val STATE_CREATED = 1
        const val STATE_VALIDATED_CREATED = 2
        const val STATE_INCLUDES_PENDING = 3
        const val STATE_INCLUDES_PROCESSED = 4
        const val MAX_ADD_ATTEMPTS = 10
    }

    // ------------ Access (attributes from model) ------------

    /**
     * Name of model expressed in model; a 'model' usually contains all of the packages of one 'model' of a publisher.
     */
    var modelName: String = DEFAULT_MODEL_NAME

    /**
     * Derived name of model, based on model publisher, model name, model release.
     */
    val modelId: String
        get() = BmmDefinitions.createModelId(publisher, modelName, release)

    /**
     * Revision of model.
     */
    var modelRevision: String = DEFAULT_MODEL_REVISION
        private set

    /**
     * Lifecycle state of model.
     */
    var modelLifecycleState: String = DEFAULT_MODEL_LIFECYCLE_STATE
        private set

    /**
     * Primary author of model.
     */
    var modelAuthor: String = DEFAULT_MODEL_AUTHOR
        private set

    /**
     * Contributing authors of model.
     */
    val modelContributors: MutableList<String> = mutableListOf()

    /**
     * Description of model.
     */
    var modelDescription: String = DEFAULT_MODEL_DESCRIPTION
        private set

    /**
     * Version of BMM model, enabling model evolution reasoning.
     */
    var bmmVersion: String? = null


    /**
     * Inclusion list, in the form of a hash of individual include specifications.
     */
    val includes: MutableMap<String, BmmIncludeSpec> = mutableMapOf()

    // ------------ Access (Attributes from model load post-processing) ------------

    /**
     * State machine state for this model.
     */
    var state: Int = 0
        protected set

    /**
     * Cached BMM model.
     */
    protected var bmmModelCache: BmmModel? = null

    /**
     * Get the BMM model.
     */
    val bmmModel: BmmModel
        get() {
            check(bmmModelCache != null) { "BMM model not yet created" }
            return bmmModelCache!!
        }

    /**
     * True if the bmm_version attribute was actually set in the model.
     */
    var bmmVersionFromSchema: Boolean = false
        protected set

    /**
     * List of includes to process during setup.
     */
    val includesToProcess: MutableList<String> = mutableListOf()

    /**
     * Report number of primitive types found.
     */
    abstract val primitiveTypesCount: Int

    /**
     * Report number of class definitions found.
     */
    abstract val classDefinitionsCount: Int

    // ------------ Status Report ------------

    fun hasSchemaContributor(aContributor: String): Boolean {
        require(aContributor.isNotEmpty()) { "valid_contributor" }
        return modelContributors.contains(aContributor)
    }

    fun readyToValidate(): Boolean {
        return state == STATE_INCLUDES_PROCESSED
    }

    // ------------ Modification ------------

    fun setSchemaRevision(aRevision: String) {
        require(aRevision.isNotEmpty()) { "valid_revision" }
        modelRevision = aRevision
    }

    fun setSchemaLifecycleState(aLifecycleState: String) {
        require(aLifecycleState.isNotEmpty()) { "valid_lifecycle_state" }
        modelLifecycleState = aLifecycleState
    }

    fun setSchemaAuthor(anAuthor: String) {
        require(anAuthor.isNotEmpty()) { "valid_author" }
        modelAuthor = anAuthor
    }

    fun addSchemaContributor(aContributor: String) {
        require(aContributor.isNotEmpty() && !hasSchemaContributor(aContributor)) { "valid_contributor" }
        modelContributors.add(aContributor)
    }

    fun setSchemaContributors(aContributors: List<String>) {
        require(aContributors.isNotEmpty()) { "valid_contributor" }
        modelContributors.clear()
        modelContributors.addAll(aContributors)
    }

    fun setSchemaDescription(aDescription: String) {
        require(aDescription.isNotEmpty()) { "valid_description" }
        modelDescription = aDescription
    }

    // ------------ Schema Processing ------------

    /**
     * Do some basic validation post initial creation.
     */
    abstract fun validateCreated()

    /**
     * Finalisation work.
     */
    abstract fun loadFinalise()

    /**
     * Merge in class and package definitions from [includedSchema].
     */
    abstract fun merge(includedSchema: BmmSchema)

    // ------------ Factory ------------

    /**
     * Generate a BMM_MODEL object.
     */
    abstract fun createBmmModel()
}
