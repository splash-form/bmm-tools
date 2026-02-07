package bmmModel.metaClass

import bmmModel.definitions.BmmDefinitions

/**
 * Specification of a value set constraint on a property.
 */
class BmmValueSetSpec(resourceId: String, valueSetId: String) {

    /**
     * Make from a String of the form "resource_id::value_set_id". The first part may be empty.
     */
    constructor(aConstraintStr: String): this("","") {
        val sepPos = aConstraintStr.lastIndexOf(BmmDefinitions.PACKAGE_NAME_DELIMITER)
        if (sepPos >= 0) {
            resourceId = aConstraintStr.substring(0, sepPos - 1)
            valueSetId = aConstraintStr.substring(sepPos + 1)
        } else {
            valueSetId = aConstraintStr
        }
    }

    /**
     * Resource identifier (may be empty)
     */
    var resourceId: String = resourceId
        private set

    /**
     * Value set identifier
     */
    var valueSetId: String = valueSetId
        private set

    companion object {

    }

    fun asString(): String {
        return if (resourceId.isNotEmpty()) {
            "$resourceId${BmmDefinitions.MODEL_NAME_DELIMITER}$valueSetId"
        } else {
            valueSetId
        }
    }

    override fun toString(): String = asString()
}
