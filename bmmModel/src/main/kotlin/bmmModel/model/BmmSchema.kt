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
        const val DEFAULT_SCHEMA_OPTION_CLASS_NAME = "Any"
        const val DEFAULT_SCHEMA_LIFECYCLE_STATE = "Initial"
        const val DEFAULT_SCHEMA_NAME = "Unknown"
        const val DEFAULT_SCHEMA_REVISION = "Unknown"
        const val DEFAULT_SCHEMA_AUTHOR = "Unknown"
        const val DEFAULT_SCHEMA_DESCRIPTION = "(none)"

        const val STATE_CREATED = 1
        const val STATE_VALIDATED_CREATED = 2
        const val STATE_INCLUDES_PENDING = 3
        const val STATE_INCLUDES_PROCESSED = 4
        const val MAX_ADD_ATTEMPTS = 10
    }

    // ------------ Access (attributes from schema) ------------

    /**
     * Name of model expressed in schema; a 'schema' usually contains all of the packages of one 'model' of a publisher.
     */
    var schemaName: String = DEFAULT_SCHEMA_NAME

    /**
     * Derived name of schema, based on model publisher, model name, model release.
     */
    val schemaId: String
        get() = BmmDefinitions.createSchemaId(publisher, schemaName, release)

    /**
     * Revision of schema.
     */
    var schemaRevision: String = DEFAULT_SCHEMA_REVISION
        private set

    /**
     * Lifecycle state of schema.
     */
    var schemaLifecycleState: String = DEFAULT_SCHEMA_LIFECYCLE_STATE
        private set

    /**
     * Primary author of schema.
     */
    var schemaAuthor: String = DEFAULT_SCHEMA_AUTHOR
        private set

    /**
     * Contributing authors of schema.
     */
    val schemaContributors: MutableList<String> = mutableListOf()

    /**
     * Description of schema.
     */
    var schemaDescription: String = DEFAULT_SCHEMA_DESCRIPTION
        private set

    /**
     * Version of BMM model, enabling schema evolution reasoning.
     */
    var bmmVersion: String? = null

    /**
     * Name of model - only set on model root point.
     */
    var modelName: String? = null

    /**
     * Inclusion list, in the form of a hash of individual include specifications.
     */
    val includes: MutableMap<String, BmmIncludeSpec> = mutableMapOf()

    // ------------ Access (Attributes from schema load post-processing) ------------

    /**
     * State machine state for this schema.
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
     * True if the bmm_version attribute was actually set in the schema.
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
        return schemaContributors.contains(aContributor)
    }

    fun readyToValidate(): Boolean {
        return state == STATE_INCLUDES_PROCESSED
    }

    // ------------ Modification ------------

    fun setSchemaRevision(aRevision: String) {
        require(aRevision.isNotEmpty()) { "valid_revision" }
        schemaRevision = aRevision
    }

    fun setSchemaLifecycleState(aLifecycleState: String) {
        require(aLifecycleState.isNotEmpty()) { "valid_lifecycle_state" }
        schemaLifecycleState = aLifecycleState
    }

    fun setSchemaAuthor(anAuthor: String) {
        require(anAuthor.isNotEmpty()) { "valid_author" }
        schemaAuthor = anAuthor
    }

    fun addSchemaContributor(aContributor: String) {
        require(aContributor.isNotEmpty() && !hasSchemaContributor(aContributor)) { "valid_contributor" }
        schemaContributors.add(aContributor)
    }

    fun setSchemaContributors(aContributors: List<String>) {
        require(aContributors.isNotEmpty()) { "valid_contributor" }
        schemaContributors.clear()
        schemaContributors.addAll(aContributors)
    }

    fun setSchemaDescription(aDescription: String) {
        require(aDescription.isNotEmpty()) { "valid_description" }
        schemaDescription = aDescription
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
