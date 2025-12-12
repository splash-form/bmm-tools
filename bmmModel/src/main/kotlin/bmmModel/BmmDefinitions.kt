package bmmModel

import bmmModel.metaClass.BmmSimpleClass
import bmmModel.metaType.BmmSimpleType
import java.util.Locale

object BmmDefinitions {
    /**
     * Current notional version of the BMM_SCHEMA class model used in this software; used for
     * comparison with the BMM version recorded in schema files. If no bmm_version attribute is
     * found, the `Assumed_bmm_version' is used.
     */
    const val BMM_INTERNAL_VERSION: String = "3.0"


    // delimiter between parts of `schema_id`
    const val SCHEMA_ID_DELIMITER: Char = '-'
    const val SCHEMA_NAME_DELIMITER: String = "::"
    const val PACKAGE_NAME_DELIMITER: Char = '.'
    const val GENERIC_LEFT_DELIMITER: Char = '<'
    const val GENERIC_RIGHT_DELIMITER: Char = '>'
    const val GENERIC_SEPARATOR: Char = ','

    const val TUPLE_LEFT_DELIMITER: Char = '['
    const val TUPLE_RIGHT_DELIMITER: Char = ']'
    const val TUPLE_SEPARATOR: Char = ','

    const val CONSTRAINT_LEFT_DELIMITER: Char = '«'
    const val CONSTRAINT_RIGHT_DELIMITER: Char = '»'

    const val PATH_DELIMITER: Char = '/'

    /**
     * Delimiter between class_name and qualifiying closure name, e.g. EHR-ENTRY
     */
    const val GENERIC_CONSTRAINT_DELIMITER: Char = ':'
    const val UNKNOWN_PACKAGE_NAME: String = "(uninitialized)"
    const val UNKNOWN_SCHEMA_ID: String = "(uninitialized)"
    const val UNKNOWN_SCHEMA_NAME: String = "(uninitialized)"
    const val UNKNOWN_TYPE_NAME: String = "UNKNOWN"

    /**
     * built-in container types used to represent class-class 1:N relations
     */
    val BMM_CONTAINER_TYPES: List<String> =
        listOf("List", "Set", "Array")

    const val BMM_SCHEMA_FILE_EXTENSION: String = ".bmm"

    val BMM_SCHEMA_FILE_MATCH_REGEX: String = ".*\\" + BMM_SCHEMA_FILE_EXTENSION + "$"

    /**
     * ODIN attribute name of logical attribute 'bmm_version' in schema file;
     * MUST correspond to attribute of same name in P_BMM_SCHEMA class
     */
    const val METADATA_BMM_VERSION: String = "bmm_version"

    /**
     * ODIN attribute name of logical attribute 'model_publisher' in schema file;
     * MUST correspond to attribute of same name in P_BMM_SCHEMA class
     */
    const val METADATA_RM_PUBLISHER: String = "rm_publisher"

    /**
     * ODIN attribute name of logical attribute 'schema_name' in schema file;
     * MUST correspond to attribute of same name in P_BMM_SCHEMA class
     */
    const val METADATA_SCHEMA_NAME: String = "schema_name"

    /**
     * ODIN attribute name of logical attribute 'model_release' in schema file;
     * MUST correspond to attribute of same name in P_BMM_SCHEMA class
     */
    const val METADATA_RM_RELEASE: String = "rm_release"

    /**
     * ODIN attribute name of logical attribute 'schema_revision' in schema file;
     * MUST correspond to attribute of same name in P_BMM_SCHEMA class
     */
    const val METADATA_SCHEMA_REVISION: String = "schema_revision"

    /**
     * ODIN attribute name of logical attribute 'schema_lifecycle_state' in schema file;
     * MUST correspond to attribute of same name in P_BMM_SCHEMA class
     */
    const val METADATA_SCHEMA_LIFECYCLE_STATE: String = "schema_lifecycle_state"

    /**
     * ODIN attribute name of logical attribute 'schema_description' in schema file;
     * MUST correspond to attribute of same name in P_BMM_SCHEMA class
     */
    const val METADATA_SCHEMA_DESCRIPTION: String = "schema_description"

    /**
     * path of schema file
     */
    const val METADATA_SCHEMA_PATH: String = "schema_path"

    /**
     * version of BMM to assume for a schema that doesn't have the bmm_version attribute
     */
    const val ASSUMED_BMM_VERSION: String = "1.0"

    val WELL_FORMED_TYPE_NAME_REGEX: java.util.regex.Pattern = java.util.regex.Pattern.compile(
        "[a-z]\\w*( *< *[a-z]\\w*( *< *[a-z]\\w*( *, *[a-z]\\w+)* *>)?( *, *[a-z]\\w*( *< *[a-z]\\w*( *, *[a-z]\\w+)* *>)?)* *>)?",
        java.util.regex.Pattern.CASE_INSENSITIVE
    )

    val WELL_FORMED_CLASS_NAME_REGEX: java.util.regex.Pattern =
        java.util.regex.Pattern.compile("[a-z]\\w+", java.util.regex.Pattern.CASE_INSENSITIVE)

    /**
     * True if `a_meta_data' is valid for creation of a SCHEMA_DESCRIPTOR
     */
    fun isValidMetadata(aMetadata: MutableMap<String?, String?>?): Boolean {
        return aMetadata != null && !aMetadata.isEmpty() && aMetadata.containsKey(METADATA_SCHEMA_NAME) && aMetadata.containsKey(
            METADATA_RM_RELEASE
        ) && aMetadata.containsKey(METADATA_SCHEMA_PATH)
    }

    /**
     * True if the type name has a valid form, either a single name or a well-formed generic
     */
    fun isWellFormedTypeName(aTypeName: String): Boolean {
        return WELL_FORMED_TYPE_NAME_REGEX.matcher(aTypeName).matches()
    }

    /**
     * True if the class name has a valid form
     *
     * @param aClassName
     * @return
     */
    fun isWellFormedClassName(aClassName: String): Boolean {
        return WELL_FORMED_CLASS_NAME_REGEX.matcher(aClassName).matches()
    }

    fun isFormalGenericParameterName(typeName: String): Boolean {
        return typeName.length == 1
    }

    /**
     * True if the type name is valid and includes a generic parameters part
     */
    fun isWellFormedGenericTypeName(aGenericTypeName: String): Boolean {
        return isWellFormedTypeName(aGenericTypeName) && aGenericTypeName.indexOf(GENERIC_LEFT_DELIMITER) > 0
    }

    /**
     * True if the type name includes a generic parameters part
     */
    fun isGenericTypeName(aGenericTypeName: String): Boolean {
        return aGenericTypeName.indexOf(GENERIC_LEFT_DELIMITER) > 0
    }

    /**
     * is the software version of the BMM (defined by the constant `Bmm_version', above)
     * compatible with that found in the schema?
     * Returns True if the two versions have the same major version number
     */
    fun isBmmVersionCompatible(aSchemaBmmVersion: String): Boolean {
        return aSchemaBmmVersion.substring(
            0,
            aSchemaBmmVersion.indexOf('.')
        ) == BMM_INTERNAL_VERSION.substring(0, BMM_INTERNAL_VERSION.indexOf('.'))
    }

    /**
     * Derived name of schema in 3 part form model_publisher '_' a_schema_name '_' model_release.
     * Any or all arguments can be Void or empty; for each missing element,
     * result contains "unknown", e.g. "unknown_test_1.0"
     * Result is lower case
     */
    fun createModelId(aModelPublisher: String, aSchemaName: String, aModelRelease: String): String {
        val result = StringBuilder()
        result.append(if (aModelPublisher.isEmpty()) "unknown" else aModelPublisher)
        result.append("_")
        result.append (if (aSchemaName.isEmpty()) "unknown" else aSchemaName)
        result.append("_")
        result.append (if (aModelRelease.isEmpty()) "unknown" else aModelRelease)
        return result.toString().lowercase(Locale.getDefault())
    }

    /**
     * package name might be of form xxx.yyy.zzz ; we only want 'zzz'
     */
    fun packageBaseName(aPackageName: String): String {
        if (aPackageName.indexOf(PACKAGE_NAME_DELIMITER) >= 0)
            return aPackageName.substring(aPackageName.lastIndexOf(PACKAGE_NAME_DELIMITER) + 1)
        else
            return aPackageName

    }

    /**
     * mixed-case standard model-package name string, e.g. "openEHR-EHR" for UI display
     * uses `package_base_name' to obtain terminal form of package name
     */
    fun publisherQualifiedRmClosureName(aRmPublisher: String, aRmClosureName: String): String {
        return aRmPublisher + SCHEMA_ID_DELIMITER + packageBaseName(aRmClosureName)
            .uppercase(Locale.getDefault())
    }

    /**
     * lower-case form of `publisher_qualified_rm_closure_name'
     */
    fun publisherQualifiedRmClosureKey(aRmPublisher:String, aRmClosureName: String): String {
        return publisherQualifiedRmClosureName(aRmPublisher, aRmClosureName)
            .lowercase(Locale.getDefault())
    }

    /**
     * generate a standard model-class name string, e.g. "ehr-observation" for use in finding RM schemas
     */
    fun rmClosureQualifiedClassName(aRmClosureName: String, aClassName: String): String {
        return aRmClosureName + SCHEMA_ID_DELIMITER + aClassName
    }

    /**
     * Convert a type name to a flat set of strings. E.g., for type Map<String,MyClass>
     * returns {Map,String,MyClass}
     */
    fun typeNameAsFlatList(aTypeName: String): MutableList<String> {
        val retVal: MutableList<String> = ArrayList()
        var cleanedType = aTypeName.replace("\\s".toRegex(), "")
        var isGenType = false
        val lpos = -1
        var rpos = -1
        if (cleanedType.indexOf(GENERIC_LEFT_DELIMITER) > 0) {
            rpos = cleanedType.indexOf(GENERIC_LEFT_DELIMITER)
            isGenType = true
        }
        if (rpos < 0) 
            retVal.add(aTypeName)
        else
            retVal.add(aTypeName.substring(0, rpos))
        

        if (isGenType) {
            cleanedType = cleanedType.substring(rpos + 1)
            cleanedType = cleanedType.replace(("" + GENERIC_RIGHT_DELIMITER).toRegex(), "")
            val genericTypes: Array<String> =
                cleanedType.split(("" + GENERIC_SEPARATOR).toRegex()).dropLastWhile { it.isEmpty() }
                    .toTypedArray()
            retVal.addAll(genericTypes)
        }
        return retVal
    }

    /**
     * convert a type name which might have a generic part to a simple class name; Result will be upper case
     */
    fun typeNameToClassKey(aTypeName: String): String {
        if (aTypeName.indexOf(GENERIC_LEFT_DELIMITER) >= 0) {
            return aTypeName.substring(0, aTypeName.indexOf(GENERIC_LEFT_DELIMITER))
                .uppercase(java.util.Locale.getDefault())
        } else {
            return aTypeName.uppercase(java.util.Locale.getDefault())
        }
    }

    /**
     * For a generic type name, extract the parameter type name(s) (which could themselves be generic)
     * and put them into a list.
     * Example: for "Hash <List <String>, Integer>", return a list with contents:
     * "List <String>", "Integer"
     */
    fun genericParameterTypes(aTypeName: String): MutableList<String?> {
        require(isWellFormedGenericTypeName(aTypeName)) { "Invalid generic type " + aTypeName }
        val retVal: MutableList<String?> = java.util.ArrayList<String?>()
        //remove the root class and one level of generic delimiters
        var genericClause =
            aTypeName.substring(aTypeName.indexOf(GENERIC_LEFT_DELIMITER) + 1, aTypeName.length - 1)
        genericClause = genericClause.replace("\\s".toRegex(), "")
        val chars = genericClause.toCharArray()
        var genericsLevel = 0
        var startPosition = 0
        for (index in chars.indices) {
            if (chars[index] == GENERIC_LEFT_DELIMITER)
                genericsLevel += 1
            else if (chars[index] == GENERIC_RIGHT_DELIMITER)
                genericsLevel -= 1

            //if we hit a comma and we are at the outermost generic level, save the string before the comma as a
            //generic parameter type
            if (genericsLevel == 0) {
                if (chars[index] == GENERIC_SEPARATOR) {
                    retVal.add(genericClause.substring(startPosition, index))
                    startPosition += 1
                } else if (index == chars.size - 1) {
                    retVal.add(genericClause.substring(startPosition))
                }
            }
        }
        return retVal
    }

    val AnyClass: BmmSimpleClass =
        BmmSimpleClass(BasicDefinitions.ANY_TYPE_NAME, true, false)

    val AnyType: BmmSimpleType = BmmSimpleType(AnyClass)

}
