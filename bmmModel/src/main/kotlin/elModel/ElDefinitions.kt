package elModel

object ElDefinitions {

    /**
     * Keywords
     */
    const val SYM_RESULT  = "Result" ;
    const val SYM_SELF    = "Self" ;

    /**
     *
     */
    const val SYM_ASSIGNMENT = ":="
    const val SYM_INTERROGATION = "?" ;
    const val SYM_LAMBDA_ARROW = "->"

    /**
     *Logic symbols
     */
    const val SYM_BROKEN_BAR= "¦" ;

//    const val SYM_AND      = "and" | "AND" | "∧" ;
//    const val SYM_OR       = "or" | "OR" | "∨" ;
//    const val SYM_XOR      = "xor" | "XOR" | "⊻" ;
//    const val SYM_NOT      = "not" | "NOT" | "~" | "¬" ;
//    const val SYM_IMPLIES  = "implies" | "⇒" | "→" ;
//    const val SYM_IFF      = "⇔" | "↔" ;
    const val SYM_FOR_ALL_TEXT  = "for_all" ;
    const val SYM_FOR_ALL_SYMBOL  = "∀" ;

    const val SYM_THERE_EXISTS_TEXT = "there_exists" ;
    const val SYM_THERE_EXISTS_SYMBOL = "∃" ;

    /**
     * The type test `x is_a T`.
     */
    const val SYM_IS_A = "is_a" ;

    /**
     * The logical operators, as their symbols ([OPERATOR_SPELLINGS] has their other spellings).
     */
    const val SYM_AND_SYMBOL = "∧" ;
    const val SYM_OR_SYMBOL = "∨" ;
    const val SYM_NOT_SYMBOL = "¬" ;
    const val SYM_IMPLIES_SYMBOL = "⇒" ;

    const val SYM_EQUAL = "=" ;
    const val SYM_NOT_EQUAL = "≠" ;

//    const val SYM_MATCHES  = "matches" | "is_in" | "∈" ;

    /**
     * Other operators
     */
    const val SYM_DOUBLE_MINUS= "--" ;
    const val SYM_DOUBLE_PLUS= "++" ;

    /**
     * The spellings of the operator tokens of the EL lexer (and of `SymbolsLexer`), each set those
     * of one token, of which the `alias` of a function may list only some (`"and", "∧"`, not `AND`):
     * an operator is bound to a function whose alias has any spelling of its token. `%` is the
     * modulo operator, aliased `mod` in the models.
     */
    val OPERATOR_SPELLINGS: List<Set<String>> = listOf(
        setOf("and", "AND", "∧"),
        setOf("or", "OR", "∨"),
        setOf("xor", "XOR", "⊻"),
        setOf("not", "NOT", "~", "¬"),
        setOf("implies", "⇒", "→"),
        setOf("⇔", "↔"),
        setOf("for_all", "for all", "∀"),
        setOf("there_exists", "there exists", "∃"),
        setOf("<=", "≤"),
        setOf(">=", "≥"),
        setOf("/=", "!=", "≠"),
        setOf("%", "mod")
    )

    /**
     * All the spellings of the operator token spelt [symbol]: [symbol] alone if it has no others.
     */
    fun operatorSpellings(symbol: String): Set<String> =
        OPERATOR_SPELLINGS.firstOrNull { it -> symbol in it } ?: setOf(symbol)

}