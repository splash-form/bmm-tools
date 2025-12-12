package bmmModel.metaClass

import bmmModel.metaType.BmmGenericType
import bmmModel.metaType.BmmParameterType
import java.io.Serializable
import java.util.*


/**
 * Definition of a generic class in an object model.
 */
class BmmGenericClass(name: String, abstractFlag: Boolean, primitiveFlag: Boolean) :
    BmmClass(name, abstractFlag, primitiveFlag), Serializable
{

    /**
     * List of generic parameter definitions, keyed by name of generic parameter; these are defined either directly on
     * this class or by the addition of an ancestor class which is generic.
     */
    private var genericParameters: MutableMap<String, BmmParameterType> = LinkedHashMap<String, BmmParameterType>()

    /**
     * Returns shallow cloned list of generic parameter definitions; these are defined either directly on
     * this class or by the addition of an ancestor class which is generic.
     */
    val genericParametersList: MutableList<BmmParameterType?>
        get() = ArrayList<BmmParameterType?>(genericParameters.values)

    /**
     * Returns shallow cloned list of generic parameter definitions; these are defined either directly on
     * this class or by the addition of an ancestor class which is generic.
     */
    fun getGenericParameters(): MutableMap<String, BmmParameterType> {
        return genericParameters
    }

    /**
     * Returns the internal bmm generic property map for this class.
     */
    val genericParameterIndex: MutableMap<String, BmmParameterType>
        get() = genericParameters

    /**
     * Sets list of generic parameter definitions, keyed by name of generic parameter; these are defined either directly
     * on this class or by the addition of an ancestor class which is generic.
     *
     *
     * @param parameters
     */
    fun setGenericParameters(parameters: MutableMap<String, BmmParameterType>) {
        genericParameters = parameters
    }

    /**
     * Adds generic parameter definition to this generic class.
     */
    fun addGenericParameter(genericParameter: BmmParameterType) {
        genericParameters.put(genericParameter.name.uppercase(Locale.getDefault()), genericParameter)
    }

    /**
     * Returns the generic parameter with the name provided.
     */
    fun getGenericParameter(genericParameterName: String): BmmParameterType? {
        return genericParameters.get(genericParameterName.uppercase(Locale.getDefault()))
    }

    /**
     * Removes the generic parameter from the set of generic parameters defined for this class if
     * the parameter exists in the collection.
     */
    fun removeGenericParameter(genericParameter: BmmParameterType): BmmParameterType? {
        return genericParameters!!.remove(genericParameter.name.uppercase(Locale.getDefault()))
    }

    /**
     * Removes a generic parameter of that name from the set of generic parameters defined for this class if a parameter
     * entry of that name exists in the collection.
     */
    fun removeGenericParameter(parameterName: String): BmmParameterType? {
        return genericParameters!!.remove(parameterName.uppercase(Locale.getDefault()))
    }

    /**
     * Returns a type object corresponding to this class.
     */
    override fun type(): BmmGenericType {
        val result = BmmGenericType(this)
        genericParameters.forEach { (paramName: String, param: BmmParameterType) ->
            result.addGenericParameter(param)
        }
        return result
    }

    /**
     * Add suppliers from generic parameters.
     */
    val suppliers: MutableList<String>
        get() {
            TODO("Not yet implemented")
        }

    /**
     *
     */
    override fun duplicate(): BmmGenericClass {
        val target = super.duplicate() as BmmGenericClass
        target.setGenericParameters(this.getGenericParameters())
        return target
    }
}
