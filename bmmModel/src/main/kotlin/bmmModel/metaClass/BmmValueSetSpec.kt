package bmmModel.metaClass

import bmmModel.definitions.BmmDefinitions

/**
 * Specification of a value set constraint on a property.
 *
 * This is a placeholder that will be fully implemented in Phase 7.
 * Converted from Eiffel BMM_VALUE_SET_SPEC class.
 */
class BmmValueSetSpec private constructor() {

    /**
     * Resource identifier (may be empty)
     */
    var resourceId: String = ""
        private set

    /**
     * Value set identifier
     */
    var valueSetId: String = ""
        private set

    companion object {
        /**
         * Make from a String of the form "resource_id::value_set_id". The first part may be empty.
         */
        fun makeFromString(aConstraintStr: String): BmmValueSetSpec {
            val spec = BmmValueSetSpec()
            val sepPos = aConstraintStr.indexOf(BmmDefinitions.SCHEMA_NAME_DELIMITER)
            if (sepPos >= 0) {
                spec.resourceId = aConstraintStr.substring(0, sepPos)
                spec.valueSetId = aConstraintStr.substring(sepPos + BmmDefinitions.SCHEMA_NAME_DELIMITER.length)
            } else {
                spec.valueSetId = aConstraintStr
            }
            return spec
        }
    }

    fun asString(): String {
        return if (resourceId.isNotEmpty()) {
            "$resourceId${BmmDefinitions.SCHEMA_NAME_DELIMITER}$valueSetId"
        } else {
            valueSetId
        }
    }

    override fun toString(): String = asString()
}
