package bmmModel.type

import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmSimpleClass

/**
 * Type reference to a single type, either open or closed.
 *
 * Converted from Eiffel BMM_SIMPLE_TYPE class.
 */
class BmmSimpleType(aClass: BmmSimpleClass) : BmmModelType(aClass) {

    // ------------ Access ------------

    override val definingClass: BmmSimpleClass = aClass

    // ------------ Identification ------------

    /**
     * Formal name of the type
     */
    override val typeName: String
        get() = definingClass.name

    override fun typeSignatureAssociatedClass (func: (BmmClass) -> String): String {
        return func(definingClass)
    }

    // ------------ Access ------------

    /**
     * Completely flattened list of type names
     */
    override val flattenedTypeList: List<String>
        get() = listOf(definingClass.name)

    // ------------ Status Report ------------

    override val isAbstract: Boolean
        get() = definingClass.isAbstract

    override val hasSubtypes: Boolean
        get() = definingClass.hasDescendants()

    // ------------ Factory ------------

    /**
     * Create a copy of this type object
     */
    override fun createDuplicate(): BmmSimpleType {
        return BmmSimpleType(definingClass)
    }
}
