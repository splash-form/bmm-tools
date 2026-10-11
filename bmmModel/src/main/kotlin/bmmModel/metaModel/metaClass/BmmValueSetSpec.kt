package org.splashform.bmmModel.metaModel.metaClass

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions

/**
 * Specification of a value set constraint on a type. The value constraint becomes
 * part of the type.
 */
class BmmValueSetSpec(resourceId: String, valueSetId: String) {

    /**
     * Make from a String of the form "resource_id::value_set_id". The first part may be empty.
     */
    constructor(aConstraintStr: String): this("","") {
        val sepPos = aConstraintStr.lastIndexOf(BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER)
        if (sepPos >= 0) {
            resourceId = aConstraintStr.substring(0, sepPos)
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

    fun asString(): String {
        return if (resourceId.isNotEmpty()) {
            "$resourceId${BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER}$valueSetId"
        } else {
            valueSetId
        }
    }

    override fun toString(): String = asString()

    // have to make this a function, because of Kotlin's dumb constructor rules that force
    // an initial create with this().
    fun typeSignature(): String =
        BmmSyntaxDefinitions.SYM_LEFT_GUILLEMET + toString() + BmmSyntaxDefinitions.SYM_RIGHT_GUILLEMET

}
