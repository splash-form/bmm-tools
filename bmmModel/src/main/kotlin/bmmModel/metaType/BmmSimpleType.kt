package bmmModel.metaType

import bmmModel.metaClass.BmmSimpleClass
import java.io.Serializable

/**
 * Meta-type representing a single type i.e. not generic or container type.
 */
class BmmSimpleType(baseClass: BmmSimpleClass) : BmmModelType(baseClass), Serializable {

    override val baseClass: BmmSimpleClass = baseClass

    override fun isAbstract(): Boolean {
        return baseClass.isAbstract
    }

    /**
     * Return base_class.type_name.
     */
    override fun typeName(): String {
        return baseClass.name
    }

    /**
     * Returns the completely flattened list of type names, flattening out all generic parameters.
     */
    override fun flattenedTypeList(): MutableList<String> {
        val result = ArrayList<String>()
        result.add(baseClass.name)
        return result
    }

    override fun toDisplayString(): String {
        return typeName()
    }
}
