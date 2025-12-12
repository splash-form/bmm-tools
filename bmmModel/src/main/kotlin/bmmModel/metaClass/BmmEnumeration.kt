package bmmModel.metaClass

import bmmModel.BasicDefinitions
import java.io.Serializable


/**
 * Definition of an enumeration type. In the BMM system, an 'enumeration' type is understood as an underlying basic type
 * and a set of named constants of that type. It is designed so that the default type is Integer, and the default
 * constants are numbered 0, 1, … Optional model elements can be specified to override the values and / or the type.
 */
open class BmmEnumeration<T>(name: String, abstractFlag: Boolean, primitiveFlag: Boolean) :
    BmmSimpleClass(name, abstractFlag, primitiveFlag), Serializable
where T : Number, T : Comparable<T>
{

    /**
     * The list of names of the enumeration. If no values are supplied, the integer values 0, 1, 2, … are assumed.
     */
    var itemNames: MutableList<String> = ArrayList()

    /**
     * Optional list of specific values. Must be 1:1 with `items_names' list.
     */
    var itemValues: MutableList<T> = ArrayList()

    /**
     * Name of type any concrete BmmEnumeration* sub-type is based on, i.e. the name of type bound to 'T' in a
     * declared use of this type. Because of the type-reasure in the JVM, we have to compute this in a manual
     * manner in subtypes.
     */
    open fun underlyingTypeName(): String {
        return BasicDefinitions.ANY_TYPE_NAME
    }


}
