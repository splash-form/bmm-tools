package org.splashform.bmmModel.metaModel.type

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmSimpleClass

/**
 * Type reference to a single type, either open or closed.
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

    override fun typeSignatureAssociatedClass (formatterFunc: (BmmClass) -> String): String {
        return formatterFunc(definingClass) + valueConstraintSignature
    }

    // ------------ Access ------------

    /**
     * Completely flattened list of type names
     */
    override val flattenedTypeList: List<String>
        get() = listOf(typeName)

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
