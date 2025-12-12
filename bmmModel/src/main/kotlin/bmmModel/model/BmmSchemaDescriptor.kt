package bmmModel.model

/**
 * Descriptor for a BMM schema. Contains meta-data attributes.
 *
 * Placeholder class - the full implementation depends on file system and schema parsing
 * infrastructure that is outside the scope of the core BMM library.
 *
 * Converted from Eiffel BMM_SCHEMA_DESCRIPTOR class.
 */
class BmmSchemaDescriptor {

    // ------------ Access ------------

    /**
     * Schema id, formed from publisher_schema_release.
     */
    var schemaId: String = ""

    /**
     * Full path to schema file.
     */
    var schemaPath: String = ""

    /**
     * Persistent form of model.
     */
    var bmmSchema: BmmSchema? = null

    /**
     * Computable form of model.
     */
    var bmmModel: BmmModel? = null

    /**
     * Table of {key, value} pairs of schema meta-data.
     */
    val metaData: MutableMap<String, String> = mutableMapOf()

    /**
     * Schema_ids of schemas included by this schema.
     */
    val includes: MutableList<String> = mutableListOf()

    // ------------ Status Report ------------

    /**
     * True if this is a top-level schema, i.e. has an archetype namespace.
     */
    val isTopLevel: Boolean
        get() = bmmSchema?.modelName != null

    /**
     * True if the BMM version found in the schema is compatible with this software.
     */
    var isBmmCompatible: Boolean = true
}
