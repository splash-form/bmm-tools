package bmmModel.metaClass

import java.io.Serializable

/**
 * Integer-based enumeration type.
 *
 */
class BmmEnumerationInteger(name: String, abstractFlag: Boolean, primitiveFlag: Boolean) :
    BmmEnumeration<Int>(name, abstractFlag, primitiveFlag), Serializable
{

    override fun underlyingTypeName(): String {
        return Int::class.simpleName!!
    }
}
