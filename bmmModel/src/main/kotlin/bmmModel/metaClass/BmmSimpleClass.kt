package bmmModel.metaClass

import bmmModel.type.BmmSimpleType

/**
 * Definition of a simple (non-generic) class in an object model.
 *
 * Converted from Eiffel BMM_SIMPLE_CLASS class.
 */
open class BmmSimpleClass(name: String, documentation: String, abstractFlag: Boolean) :
    BmmClass(name, documentation, abstractFlag) {

    // ------------ Identification ------------

    override val entityMetatype: String
        get() = BmmEntity.ENTITY_METATYPE_SIMPLE

    // ------------ Factory ------------

    /**
     * Type related to this class
     */
    override val type: BmmSimpleType by lazy {
        BmmSimpleType(this)
    }
}
