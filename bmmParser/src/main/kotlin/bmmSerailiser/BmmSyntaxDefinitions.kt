package bmmSerailiser

object BmmSyntaxDefinitions {

    const val BLOCK_COMMENT_LEADER = "|"

    const val SYM_CLASS = "class"
    const val SYM_ENUMERATION = "enumeration"

    const val SYM_IMPORT     = "import"

    const val SYM_ABSTRACT   = "abstract"
    const val SYM_INHERIT    = "is_a"
    const val SYM_BASE_TYPE  = "base_type"

    const val SYM_CONSTANT   = "const"
    const val SYM_PROPERTY   = "prop"
    const val SYM_FUNCTION   = "func"
    const val SYM_PROCEDURE  = "proc"

    const val SYM_ALIAS      = "alias"
    const val SYM_DEFERRED   = "deferred"
    const val SYM_PRECOND    = "pre_cond"
    const val SYM_POSTCOND   = "post_cond"
    const val SYM_BUILTIN    = "builtin"
    const val SYM_DO         = "do"

    const val SYM_FEATURE_GROUP  = "feature_group"
    const val SYM_INVARIANT  = "invariant"
    const val SYM_END        = "end"

    const val SYM_NULLABLE_TYPE_DECL = " =?"

    val BMM_INDENT    = " ".repeat(BMM_INDENT_LENGTH)
    const val BMM_INDENT_LENGTH = 4

    fun isBlockCommentEmptyLine(line: String): Boolean {
        return line.trim() == BLOCK_COMMENT_LEADER
    }

}