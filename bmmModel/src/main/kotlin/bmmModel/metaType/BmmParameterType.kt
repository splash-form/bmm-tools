package bmmModel.metaType

import bmmModel.BasicDefinitions
import bmmModel.BmmDefinitions
import bmmModel.metaClass.BmmProperty
import java.io.Serializable

/**
 * Definition of a generic parameter in a class definition of a generic type.
 */
class BmmParameterType(name: String) : BmmUnitaryType(name), Serializable {

    constructor(name: String, aType: BmmEffectiveType): this(name) {
        conformsToType = aType
    }

    /**
     * Optional conformance constraint that must be another valid class name.
     */
    var conformsToType: BmmEffectiveType? = null

    /**
     * If set, is the corresponding generic parameter definition in an ancestor class.
     */
    var inheritancePrecursor: BmmParameterType? = null

    /**
     * Return type_name.
     */
    override fun typeName(): String {
        return name
    }

    /**
     * Get any ultimate type conformance constraint on this generic parameter due to inheritance.
     */
    fun flattenedConformsToType(): BmmEffectiveType? {
        if (conformsToType != null) {
            return conformsToType
        } else if (inheritancePrecursor != null) {
            return inheritancePrecursor!!.flattenedConformsToType()
        } else {
            return null
        }
    }

    /**
     * Return the effective conformance type, taking into account formal parameter types.
     */
    override fun effectiveType(): BmmEffectiveType {
        val confType = flattenedConformsToType()
        return confType ?: BmmDefinitions.AnyType
    }

    /**
     * Signature form of the open type, including constrainer type if there is one, e.g. 'T:Ordered'.
     */
    override fun typeSignature(): String {
        val builder = StringBuilder()
        builder.append(name)
        val confType = flattenedConformsToType()
        if (confType != null)
            builder.append(BmmDefinitions.GENERIC_CONSTRAINT_DELIMITER + confType.typeName())

        return builder.toString()
    }

    /**
     * Returns the completely flattened list of type names, flattening out all generic parameters.
     */
    override fun flattenedTypeList(): MutableList<String> {
        val result = ArrayList<String>()
        val confType = flattenedConformsToType()
        if (confType != null) {
            result.addAll(confType.flattenedTypeList())
        } else {
            result.add(BasicDefinitions.ANY_TYPE_NAME)
        }
        return result
    }

    override fun toDisplayString(): String {
        return typeName()
    }

    override fun flatProperties(): MutableMap<String, BmmProperty<*>> {
        return effectiveType().flatProperties()
    }

    override fun isAbstract(): Boolean {
        return false
    }
}

