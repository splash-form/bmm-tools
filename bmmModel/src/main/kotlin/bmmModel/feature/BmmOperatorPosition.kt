package bmmModel.feature

/**
 * Lexical position of operator with respect to parameters.
 *
 * Converted from Eiffel BMM_OPERATOR_POSITION class.
 */
enum class BmmOperatorPosition(val value: Int) {
    INFIX(0),
    PREFIX(1);

    companion object {
        fun fromValue(value: Int): BmmOperatorPosition {
            return entries.find { it.value == value }
                ?: throw IllegalArgumentException("Invalid operator position value: $value")
        }

        fun isValid(value: Int): Boolean {
            return value in INFIX.value..PREFIX.value
        }
    }
}
