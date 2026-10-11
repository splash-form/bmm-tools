package org.splashform.bmmModel.metaModel.feature

/**
 * Direction of a parameter of a routine; default value of 0 corresponds to 'in'.
 *
 * Converted from Eiffel BMM_PARAMETER_DIRECTION class.
 */
enum class BmmParameterDirection(val value: Int) {
    IN(0),
    OUT(1),
    INOUT(2);

    companion object {
        fun fromValue(value: Int): BmmParameterDirection {
            return entries.find { it.value == value }
                ?: throw IllegalArgumentException("Invalid parameter direction value: $value")
        }

        fun isValid(value: Int): Boolean {
            return value in IN.value..INOUT.value
        }
    }
}
