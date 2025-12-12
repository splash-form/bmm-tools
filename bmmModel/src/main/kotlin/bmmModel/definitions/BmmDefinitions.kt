package bmmModel.definitions

import util.BasicDefinitions

/**
 * Definition concepts for the basic meta-model.
 *
 * Converted from Eiffel BMM_DEFINITIONS class.
 * Uses delegation to BasicDefinitions instead of inheritance.
 */
object BmmDefinitions {

    // ------------ Delegation to BasicDefinitions ------------

    val ANY_TYPE_NAME: String = BasicDefinitions.ANY_TYPE_NAME
    val NONE_TYPE_NAME: String = BasicDefinitions.NONE_TYPE_NAME
    fun bareTypeName(typeStr: String) = BasicDefinitions.bareTypeName(typeStr)
    fun validStandardVersion(aVer: String) = BasicDefinitions.validStandardVersion(aVer)
    fun validFullVersion(aVer: String) = BasicDefinitions.validFullVersion(aVer)
    fun versionLessThan(lver: String, rver: String) = BasicDefinitions.versionLessThan(lver, rver)

    // ------------ Software-dependent definitions ------------

    /**
     * Current notional version of the BMM_SCHEMA class model used in this software;
     * used for comparison with the BMM version recorded in schema files.
     */
    const val BMM_INTERNAL_VERSION: String = "2.3"

    // ------------ Definitions ------------

    /** Delimiter between parts of schema_id */
    const val SCHEMA_ID_DELIMITER: Char = '_'

    const val SCHEMA_NAME_DELIMITER: String = "::"

    const val PACKAGE_NAME_DELIMITER: Char = '.'

    const val GENERIC_LEFT_DELIM: Char = '<'

    const val GENERIC_RIGHT_DELIM: Char = '>'

    const val TUPLE_LEFT_DELIM: Char = '['

    const val TUPLE_RIGHT_DELIM: Char = ']'

    const val TUPLE_SEPARATOR: Char = ','

    const val CONSTRAINT_LEFT_DELIM: Char = '\u00AB'  // «

    const val CONSTRAINT_RIGHT_DELIM: Char = '\u00BB'  // »

    const val GENERIC_SEPARATOR: Char = ','

    /** Appears between 'T' and constraining type if there is one */
    const val GENERIC_CONSTRAINT_DELIMITER: Char = ':'

    /** Appears between a name and a type in a declaration or type signature */
    const val TYPE_DELIMITER: Char = ':'

    const val UNKNOWN_PACKAGE_NAME: String = "(uninitialised)"

    const val UNKNOWN_SCHEMA_ID: String = "(uninitialised)"

    const val UNKNOWN_SCHEMA_NAME: String = "(uninitialised)"

    const val UNKNOWN_TYPE_NAME: String = "UNKNOWN"

    const val BMM2_SCHEMA_FILE_EXTENSION: String = ".bmm"

    val bmm2SchemaFileMatchRegex: String by lazy {
        ".*\\$BMM2_SCHEMA_FILE_EXTENSION$"
    }

    // ------------ Metadata Attribute Names ------------

    /** ODIN attribute name of logical attribute 'bmm_version' in schema file */
    const val METADATA_BMM_VERSION: String = "bmm_version"

    /** ODIN attribute name of logical attribute 'model_publisher' in schema file */
    const val METADATA_RM_PUBLISHER: String = "rm_publisher"

    /** ODIN attribute name of logical attribute 'schema_name' in schema file */
    const val METADATA_SCHEMA_NAME: String = "schema_name"

    /** ODIN attribute name of logical attribute 'model_release' in schema file */
    const val METADATA_RM_RELEASE: String = "rm_release"

    /** ODIN attribute name of logical attribute 'schema_revision' in schema file */
    const val METADATA_SCHEMA_REVISION: String = "schema_revision"

    /** ODIN attribute name of logical attribute 'schema_lifecycle_state' in schema file */
    const val METADATA_SCHEMA_LIFECYCLE_STATE: String = "schema_lifecycle_state"

    /** ODIN attribute name of logical attribute 'schema_description' in schema file */
    const val METADATA_SCHEMA_DESCRIPTION: String = "schema_description"

    /** Path of schema file */
    const val METADATA_SCHEMA_PATH: String = "schema_path"

    /** Attributes to retrieve for initial fast parse on schemas */
    val schemaFastParseAttrs: List<String> by lazy {
        listOf(
            METADATA_BMM_VERSION,
            METADATA_SCHEMA_REVISION,
            METADATA_SCHEMA_LIFECYCLE_STATE,
            METADATA_RM_PUBLISHER,
            METADATA_SCHEMA_NAME,
            METADATA_RM_RELEASE
        )
    }

    /** Version of BMM to assume for a schema that doesn't have the bmm_version attribute */
    const val ASSUMED_BMM_VERSION: String = "1.0"

    // ------------ Validation ------------

    /**
     * True if [aMetaData] is valid for creation of a SCHEMA_DESCRIPTOR
     */
    fun validBmmMetaData(aMetaData: Map<String, String>): Boolean {
        return aMetaData.containsKey(METADATA_RM_PUBLISHER) &&
                aMetaData.containsKey(METADATA_SCHEMA_NAME) &&
                aMetaData.containsKey(METADATA_RM_RELEASE) &&
                aMetaData.containsKey(METADATA_SCHEMA_PATH)
    }

    /**
     * True if the type string is a single letter (formal generic parameter)
     */
    fun formalGenericParameterName(aTypeString: String): Boolean {
        require(aTypeString.isNotEmpty()) { "Valid_a_type_string: type string must not be empty" }
        return aTypeString.length == 1
    }

    /**
     * True if the type name has a valid form, either a single name or a well-formed generic
     */
    fun validTypeName(aTypeString: String): Boolean {
        require(aTypeString.isNotEmpty()) { "Valid_a_type_string: type string must not be empty" }
        val typeName = createTypeNameFromString(aTypeString)
        return typeName?.isValid ?: false
    }

    /**
     * True if the type name includes a generic parameters part
     */
    fun validGenericTypeName(aTypeString: String): Boolean {
        val typeName = createTypeNameFromString(aTypeString)
        return typeName?.isGeneric ?: false
    }

    /**
     * Is the software version of the BMM compatible with that found in the schema?
     * Returns True if the two versions have the same major version number
     */
    fun bmmVersionCompatible(schemaBmmVer: String): Boolean {
        require(schemaBmmVer.count { it == '.' } >= 1) { "Well_formed_version: version must contain at least one '.'" }
        val schemaMajor = schemaBmmVer.substringBefore('.')
        val internalMajor = BMM_INTERNAL_VERSION.substringBefore('.')
        return schemaMajor == internalMajor
    }

    /**
     * Check if type name represents an integer type
     */
    fun isIntegerType(aTypeName: String): Boolean {
        val lcName = aTypeName.lowercase()
        return lcName.startsWith("integer") || lcName == "int"
    }

    /**
     * Check if type name represents a real/float type
     */
    fun isRealType(aTypeName: String): Boolean {
        val lcName = aTypeName.lowercase()
        return lcName.startsWith("real") || lcName == "float" || lcName == "double"
    }

    // ------------ Conversion ------------

    /**
     * Derived name of schema in 3 part form model_publisher '_' a_schema_name '_' model_release.
     * Any or all arguments can be empty; for each missing element,
     * result contains "unknown", e.g. "unknown_test_1.0"
     * Result is lower case
     */
    fun createSchemaId(aModelPublisher: String, aSchemaName: String, aModelRelease: String): String {
        val result = buildString {
            append(aModelPublisher.ifEmpty { "unknown" })
            append(SCHEMA_ID_DELIMITER)
            append(aSchemaName.ifEmpty { "unknown" })
            append(SCHEMA_ID_DELIMITER)
            append(aModelRelease.ifEmpty { "0.0.0" })
        }.lowercase()

        check(validFullVersion(schemaIdVersion(result))) { "Result_valid" }
        check(result == result.lowercase()) { "Result_lower_case" }
        return result
    }

    /**
     * Extract version string from 3-part schema_id as created by `createSchemaId`,
     * otherwise an empty string
     */
    fun schemaIdVersion(aSchemaId: String): String {
        // if there is any version part at all, then we extract it
        return if (aSchemaId.isNotEmpty() && aSchemaId.last().isDigit()) {
            val lastDelimIndex = aSchemaId.lastIndexOf(SCHEMA_ID_DELIMITER)
            if (lastDelimIndex >= 0) {
                aSchemaId.substring(lastDelimIndex + 1)
            } else {
                ""
            }
        } else {
            ""
        }
    }

    /**
     * Package name might be of form xxx.yyy.zzz; we only want 'zzz'
     */
    fun packageBaseName(aPackageName: String): String {
        return if (aPackageName.contains(PACKAGE_NAME_DELIMITER)) {
            aPackageName.split(PACKAGE_NAME_DELIMITER).last()
        } else {
            aPackageName
        }
    }

    /**
     * Convert a type name to a flat list of strings
     */
    fun typeNameAsFlatList(aTypeString: String): List<String> {
        require(validTypeName(aTypeString)) { "Valid_type_name" }
        val typeName = createTypeNameFromString(aTypeString)
        return typeName?.asStringList() ?: emptyList()
    }

    // ------------ Factory ------------

    /**
     * Create from a string of unknown meta-type, i.e. simple, formal param, generic
     */
    fun createTypeNameFromString(aTypeString: String): BmmTypeName? {
        require(aTypeString.isNotEmpty()) { "a_type_string.count >= 1" }
        return BmmTypeNameParser.execute(aTypeString)
    }
}
