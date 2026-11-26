package org.splashform.bmmModel.definitions

import org.splashform.bmmModel.metaModel.feature.BmmConstant
import org.splashform.bmmModel.metaModel.feature.BmmContainerProperty
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.feature.BmmIndexedContainerProperty
import org.splashform.bmmModel.metaModel.feature.BmmProcedure
import org.splashform.bmmModel.metaModel.feature.BmmSingleton
import org.splashform.bmmModel.metaModel.feature.BmmUnitaryProperty

object BmmSyntaxDefinitions {

    // ------------ model ids -------------

    /** Delimiter between parts of model_id */
    const val MODEL_ID_DELIMITER: Char = ':'

    /** Delimiter for when ':' is not allowed */
    const val SAFE_MODEL_ID_DELIMITER: Char = '_'

    const val MODEL_DOMAIN_DELIMITER: Char = '-'
    const val MODEL_NAME_DELIMITER: String = "::"

    /** delimiter between parts of a namespace */
    const val NAMESPACE_DELIMITER: String = "."

    /**
     * Generate a model id of the form <reverse-domain-name>:<model name>, e.g.
     *      org.splashform:healthcare
     */
    fun modelId(publisher: String, modelName: String): String = "$publisher${MODEL_ID_DELIMITER}$modelName"
    fun modelSafeId(publisher: String, modelName: String): String = "$publisher${SAFE_MODEL_ID_DELIMITER}$modelName"

    // ------------ comments -------------

    const val BLOCK_COMMENT_LEADER = "|"
    const val BLOCK_COMMENT_MARKER = "\${CMT}"
    const val LINE_COMMENT_LEADER = "||"

    // ------------ keywords -------------

    const val SYM_CLASS = "class"
    const val SYM_ENUMERATION = "enumeration"

    const val SYM_IMPORT     = "import"

    const val SYM_OVERRIDE   = "override"

    const val SYM_ABSTRACT   = "abstract"
    const val SYM_INHERIT    = "is_a"
    const val SYM_BASE_TYPE  = "base_type"

    const val SYM_CONSTANT   = "const"
    const val SYM_SINGLETON  = "singleton"
    const val SYM_PROPERTY   = "prop"
    const val SYM_REF        = "ref"
    const val SYM_FUNCTION   = "func"
    const val SYM_PROCEDURE  = "proc"

    const val SYM_ALIAS      = "alias"
    const val SYM_DEFERRED   = "deferred"
    const val SYM_PRECOND    = "pre_cond"
    const val SYM_POSTCOND   = "post_cond"
    const val SYM_BUILTIN    = "builtin"
    const val SYM_DO         = "do"

    const val SYM_FEATURE_GROUP  = "feature_group"
    const val SYM_VALUES  = "values"
    const val SYM_INVARIANT  = "invariant"
    const val SYM_END        = "end"

    // ------------ symbols -------------

    const val PACKAGE_NAME_DELIMITER: Char = '.'

    const val GENERIC_LEFT_DELIM: Char = '<'
    const val GENERIC_RIGHT_DELIM: Char = '>'

    const val TUPLE_LEFT_DELIM: Char = '['
    const val TUPLE_RIGHT_DELIM: Char = ']'

    const val TUPLE_SEPARATOR: Char = ','

    const val FUNCTION_LEFT_DELIM: Char = '('
    const val FUNCTION_RIGHT_DELIM: Char = ')'

    const val LAMBDA_ARROW: String = " -> "

    const val MAP_LEFT_DELIM: Char = '{'
    const val MAP_RIGHT_DELIM: Char = '}'

    const val LIST_LEFT_DELIM: Char = '('
    const val LIST_RIGHT_DELIM: Char = ')'

    const val ARRAY_LEFT_DELIM: Char = '['
    const val ARRAY_RIGHT_DELIM: Char = ']'

    const val SET_LEFT_DELIM: Char = '{'
    const val SET_RIGHT_DELIM: Char = '}'

    const val GENERIC_SEPARATOR: Char = ','

    /** Appears between 'T' and constraining type if there is one */
    const val GENERIC_CONSTRAINT_DELIMITER: Char = ':'

    /** Appears between a name and a type in a declaration or type signature */
    const val TYPE_DELIMITER: String = ":"
    const val TYPE_DELIMITER_NULLABLE: String = ":?"

    const val SYM_LEFT_GUILLEMET = "«" ;
    const val SYM_RIGHT_GUILLEMET = "»" ;

    const val SYM_NULLABLE_TYPE_DECL = " =?"

    const val SYM_CONSTANT_EQUAL = "="

    const val SYM_STMT_TERMINATOR  = ";"

    val BMM_INDENT    = " ".repeat(BMM_INDENT_LENGTH)
    val BMM_INDENT2   = " ".repeat(BMM_INDENT_LENGTH * 2)
    val BMM_INDENT3   = " ".repeat(BMM_INDENT_LENGTH * 3)

    const val BMM_INDENT_LENGTH = 4

    /**
     * Enum feature_group("values").
     */
    const val BMM_ENUM_VALUES_GROUP = "values"

    /**
     * Meta-type name of a BMM element in BMML syntax form.
     */
    fun syntaxFeatureMetaType(feature: BmmFeature): String {
        return when (feature) {
            is BmmConstant -> SYM_CONSTANT
            is BmmSingleton -> SYM_SINGLETON
            is BmmIndexedContainerProperty -> when {
                (feature.isReference) -> SYM_REF
                else -> SYM_PROPERTY
            }
            is BmmContainerProperty -> when {
                (feature.isReference) -> SYM_REF
                else -> SYM_PROPERTY
            }
            is BmmUnitaryProperty -> when {
                (feature.isReference) -> SYM_REF
                else -> SYM_PROPERTY
            }
            is BmmFunction -> SYM_FUNCTION
            is BmmProcedure -> SYM_PROCEDURE
            else -> ""
        }
    }
}