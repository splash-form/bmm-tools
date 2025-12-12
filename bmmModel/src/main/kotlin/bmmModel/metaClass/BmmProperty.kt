package bmmModel.metaClass

import bmmModel.BmmEntity
import bmmModel.module.BmmModelElement
import bmmModel.metaType.BmmType
import com.nedap.archie.base.MultiplicityInterval
import java.io.Serializable

/**
 * xx
 */
open class BmmProperty<T : BmmType> : BmmModelElement, Serializable {

    /**
     * Name of this property in the model.
     */
    var name: String? = null

    /**
     * True if this property is mandatory in its class.
     */
    var mandatory: Boolean = false

    /**
     * True if this property is computed rather than stored in objects of this class.
     */
    var computed: Boolean = false

    /**
     * Formal type of this property.
     */
    var type: T? = null

    /**
     * True if this property is marked with info model 'im_runtime' property.
     */
    var imRuntime: Boolean = false

    /**
     * True if this property was marked with info model 'im_infrastructure' flag.
     */
    var imInfrastructure: Boolean = false

    constructor(aName: String?, aType: T?, aDocumentation: String?, isMandatoryFlag: Boolean, isComputedFlag: Boolean) {
        name = aName
        type = aType
        setDocumentation(aDocumentation)
        this.mandatory = isMandatoryFlag
        this.computed = isComputedFlag
    }

    constructor(other: BmmProperty<T?>) {
        name = other.name
        type = other.type
        setDocumentation(other.getDocumentation())
        this.mandatory = other.mandatory
        this.computed = other.computed
        this.imInfrastructure = other.imInfrastructure
        this.imRuntime = other.imRuntime
    }

    constructor()

    val existence: MultiplicityInterval?
        /**
         * Interval form of 0..1, 1..1 etc, generated from is_mandatory.
         *
         * @return
         */
        get() {
            val result: MultiplicityInterval?
            if (this.mandatory) {
                result = MultiplicityInterval.createMandatory()
            } else {
                result = MultiplicityInterval.createOptional()
            }
            return result
        }

    val displayName: String?
        /**
         * Returns the name of this attribute to display in UI.
         *
         * @return
         */
        get() {
            throw UnsupportedOperationException("Not implemented yet") // TODO To be implemented
        }

    fun duplicate(): BmmProperty<T?> {
        return BmmProperty<T?>(this)
    }

    companion object {
        const val P_BMM_GENERIC_PROPERTY: String = "P_BMM_GENERIC_PROPERTY"
        const val P_BMM_CONTAINER_PROPERTY: String = "P_BMM_CONTAINER_PROPERTY"

        /**
         * Method returns true if BMM Type argument is a container type.
         *
         * @param bmmType
         * @return
         */
        fun isContainerType(bmmType: String): Boolean {
            return bmmType == BmmEntity.Companion.P_BMM_CONTAINER_TYPE || bmmType == BmmEntity.Companion.BMM_CONTAINER_TYPE
        }
    }
}
