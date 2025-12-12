package bmmModel.metaClass

import java.io.Serializable


/**
 * String-based enumeration type.
 *
 */
class BmmEnumerationString(name: String, abstractFlag: Boolean, primitiveFlag: Boolean) :
    BmmEnumeration<String>(name, abstractFlag, primitiveFlag), Serializable {

    override fun underlyingTypeName(): String {
        return String::class.simpleName!!
    }
}
