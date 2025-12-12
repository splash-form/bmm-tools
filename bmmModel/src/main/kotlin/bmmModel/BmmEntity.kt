package bmmModel

import bmmModel.module.BmmModelElement

/**
 * Abstract idea of specifying a type either by definition or by reference.
 *
 */
abstract class BmmEntity(name: String) : BmmModelElement(name) {

    abstract fun isAbstract(): Boolean

    /**
     * Generate a type category of main target type from Type_category_xx values.
     */
    var entityCategory: String? = null

    companion object {
        const val BMM_SIMPLE_TYPE: String = "BMM_SIMPLE_TYPE"
        const val BMM_SIMPLE_TYPE_OPEN: String = "BMM_SIMPLE_TYPE_OPEN"
        const val BMM_CONTAINER_TYPE: String = "BMM_CONTAINER_TYPE"
        const val BMM_GENERIC_TYPE: String = "BMM_GENERIC_TYPE"
        const val BMM_GENERIC_PARAMETER: String = "BMM_GENERIC_PARAMETER"

        const val P_BMM_SIMPLE_TYPE: String = "P_BMM_SIMPLE_TYPE"
        const val P_BMM_SIMPLE_TYPE_OPEN: String = "P_BMM_SIMPLE_TYPE_OPEN"
        const val P_BMM_CONTAINER_TYPE: String = "P_BMM_CONTAINER_TYPE"
        const val P_BMM_GENERIC_TYPE: String = "P_BMM_GENERIC_TYPE"
        const val P_BMM_GENERIC_PARAMETER: String = "P_BMM_GENERIC_PARAMETER"
    }
}
