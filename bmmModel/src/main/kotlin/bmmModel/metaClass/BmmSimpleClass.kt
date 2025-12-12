package bmmModel.metaClass

import bmmModel.metaType.BmmSimpleType

/**
 * Parent of meta-types that may be used as the type of any instantiated object that is not a container object.
 */
open class BmmSimpleClass (name: String, abstractFlag: Boolean, primitiveFlag: Boolean):
    BmmClass(name, abstractFlag, primitiveFlag)
{

    /**
     * Returns a type object corresponding to this class.
     */
    override fun type(): BmmSimpleType {
        return BmmSimpleType(this)
    }
}
