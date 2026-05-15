package definitions

import bmmModel.BasicDefinitions
import bmmModel.type.BmmTypeName
import bmmModel.type.BmmTypeNameParser


/**
 * Definition concepts for the basic meta-model.
 *
 * Converted from Eiffel BMM_DEFINITIONS class.
 * Uses delegation to BasicDefinitions instead of inheritance.
 */
object BmmDefinitions {


    // ------------ Software-dependent definitions ------------

    /**
     * Current notional version of the BMM_MODEL class model used in this software;
     * used for comparison with the BMM version recorded in model files.
     */
    const val BMM_INTERNAL_VERSION: String = "2.3"

    // ------------ Definitions ------------

    /** Delimiter between parts of model_id */
    const val MODEL_ID_DELIMITER: Char = '_'

    const val MODEL_NAME_DELIMITER: String = "::"

    const val PACKAGE_NAME_DELIMITER: Char = '.'

    const val GENERIC_LEFT_DELIM: Char = '<'
    const val GENERIC_RIGHT_DELIM: Char = '>'

    const val FUNCTION_LEFT_DELIM: Char = '('
    const val FUNCTION_RIGHT_DELIM: Char = ')'

    const val LAMBDA_ARROW: String = " -> "

    const val MAP_LEFT_DELIM: Char = '{'
    const val MAP_RIGHT_DELIM: Char = '}'

    const val LIST_LEFT_DELIM: Char = '('
    const val LIST_RIGHT_DELIM: Char = ')'

    const val ARRAY_LEFT_DELIM: Char = '['
    const val ARRAY_RIGHT_DELIM: Char = ']'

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

    const val SYM_LEFT_GUILLEMET = "«" ;

    const val SYM_RIGHT_GUILLEMET = "»" ;

    const val SYM_CLASS = "class" ;

    const val SYM_ENUM = "enum" ;

    const val UNKNOWN_PACKAGE_NAME: String = "(uninitialised)"

    const val UNKNOWN_MODEL_ID: String = "(uninitialised)"

    const val UNKNOWN_MODEL_NAME: String = "(uninitialised)"

    const val UNKNOWN_TYPE_NAME: String = "UNKNOWN"

    const val BMM2_MODEL_FILE_EXTENSION: String = "bmm"

    const val BMM3_MODEL_FILE_EXTENSION: String = "bmml"

    const val ADOC_MODEL_FILE_EXTENSION: String = "adoc"

    val bmm2ModelFileMatchRegex: String by lazy {
        ".*\\$BMM2_MODEL_FILE_EXTENSION$"
    }

    // ------------ Metadata Attribute Names ------------

    /** ODIN attribute name of logical attribute 'bmm_version' in model file */
    const val METADATA_BMM_VERSION: String = "bmm_version"

    /** ODIN attribute name of logical attribute 'model_publisher' in model file */
    const val METADATA_RM_PUBLISHER: String = "model_publisher"

    /** ODIN attribute name of logical attribute 'model_name' in model file */
    const val METADATA_MODEL_NAME: String = "model_name"

    /** ODIN attribute name of logical attribute 'model_release' in model file */
    const val METADATA_RM_RELEASE: String = "model_release"

    /** ODIN attribute name of logical attribute 'model_revision' in model file */
    const val METADATA_MODEL_REVISION: String = "model_revision"

    /** ODIN attribute name of logical attribute 'model_lifecycle_state' in model file */
    const val METADATA_MODEL_LIFECYCLE_STATE: String = "model_lifecycle_state"

    /** ODIN attribute name of logical attribute 'model_description' in model file */
    const val METADATA_MODEL_DESCRIPTION: String = "model_description"

    /** Path of model file */
    const val METADATA_MODEL_PATH: String = "model_path"

    /** Attributes to retrieve for initial fast parse on models */
    val modelFastParseAttrs: List<String> by lazy {
        listOf(
            METADATA_BMM_VERSION,
            METADATA_MODEL_REVISION,
            METADATA_MODEL_LIFECYCLE_STATE,
            METADATA_RM_PUBLISHER,
            METADATA_MODEL_NAME,
            METADATA_RM_RELEASE
        )
    }

    /** Version of BMM to assume for a model that doesn't have the bmm_version attribute */
    const val ASSUMED_BMM_VERSION: String = "1.0"

    // ------------ Validation ------------

    /**
     * True if [aMetaData] is valid for creation of a MODEL_DESCRIPTOR
     */
    fun validBmmMetaData(aMetaData: Map<String, String>): Boolean {
        return aMetaData.containsKey(METADATA_RM_PUBLISHER) &&
                aMetaData.containsKey(METADATA_MODEL_NAME) &&
                aMetaData.containsKey(METADATA_RM_RELEASE) &&
                aMetaData.containsKey(METADATA_MODEL_PATH)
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
     * Is the software version of the BMM compatible with that found in the model?
     * Returns True if the two versions have the same major version number
     */
    fun bmmVersionCompatible(modelBmmVer: String): Boolean {
        require(modelBmmVer.count { it == '.' } >= 1) { "Well_formed_version: version must contain at least one '.'" }
        val modelMajor = modelBmmVer.substringBefore('.')
        val internalMajor = BMM_INTERNAL_VERSION.substringBefore('.')
        return modelMajor == internalMajor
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
     * Derived name of model in 3 part form model_publisher '_' a_model_name '_' model_release.
     * Any or all arguments can be empty; for each missing element,
     * result contains "unknown", e.g. "unknown_test_1.0"
     * Result is lower case
     */
    fun createModelId(aModelPublisher: String, aModelName: String, aModelRelease: String): String {
        val result = buildString {
            append(aModelPublisher.ifEmpty { "unknown" })
            append(MODEL_ID_DELIMITER)
            append(aModelName.ifEmpty { "unknown" })
            append(MODEL_ID_DELIMITER)
            append(aModelRelease.ifEmpty { "0.0.0" })
        }.lowercase()

        check(BasicDefinitions.validFullVersion(modelIdVersion(result))) { "Result_valid" }
        check(result == result.lowercase()) { "Result_lower_case" }
        return result
    }

    /**
     * Extract version string from 3-part model_id as created by `createModelId`,
     * otherwise an empty string
     */
    fun modelIdVersion(aModelId: String): String {
        // if there is any version part at all, then we extract it
        return if (aModelId.isNotEmpty() && aModelId.last().isDigit()) {
            val lastDelimIndex = aModelId.lastIndexOf(MODEL_ID_DELIMITER)
            if (lastDelimIndex >= 0) {
                aModelId.substring(lastDelimIndex + 1)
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
        return if (aPackageName.contains(PACKAGE_NAME_DELIMITER))
            aPackageName.split(PACKAGE_NAME_DELIMITER).last()
        else
            aPackageName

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
