package bmmModel.metaType

import bmmModel.BmmDefinitions
import bmmModel.metaClass.BmmGenericClass
import bmmModel.metaClass.BmmProperty
import java.io.Serializable
import java.util.stream.Collectors

/**
 * Type reference based on a generic class, e.g. 'Map<List<Packet>, String>'
 */
class BmmGenericType(baseClass: BmmGenericClass) : BmmModelType(baseClass), Serializable {

    /**
     * Returns the target type; this converts to the first parameter in generic_parameters in
     * BmmGenericType.
     */
    override val baseClass: BmmGenericClass = baseClass

    /**
     * Generic parameters of the root_type in this type specifier. The order must match the
     * order of the owning class’s formal generic parameter declarations.
     */
    var genericParameters: MutableList<BmmType> = ArrayList()

    /**
     * Adds a generic parameter to the generic type definition.
     */
    fun addGenericParameter(genericParameter: BmmType) {
        this.genericParameters.add(genericParameter)
    }

    /**
     * Return the full name of the type including generic parameters,
     */
    override fun typeName(): String {
        return baseClass.name +
                BmmDefinitions.GENERIC_LEFT_DELIMITER +
                genericParameters.stream().map<String> { t: BmmType -> t.typeName() }
                    .collect(Collectors.joining(BmmDefinitions.GENERIC_SEPARATOR.toString())) +
                BmmDefinitions.GENERIC_RIGHT_DELIMITER
    }

    /**
     * Signature form of the open type, including constrainer type if there is one, e.g. 'T:Ordered'.
     */
    override fun typeSignature(): String {
        return baseClass.name +
                BmmDefinitions.GENERIC_LEFT_DELIMITER +
                genericParameters.stream().map<String> { t: BmmType -> t.typeSignature() }
                    .collect(Collectors.joining(BmmDefinitions.GENERIC_SEPARATOR.toString())) +
                BmmDefinitions.GENERIC_RIGHT_DELIMITER
    }

    /**
     * Returns the completely flattened list of type names, flattening out all generic parameters.
     */
    override fun flattenedTypeList(): MutableList<String> {
        val result = ArrayList<String>()
        result.add(baseClass.name)
        for (g in genericParameters)
            result.addAll(g.flattenedTypeList())

        return result
    }

    /**
     * Returns the inheritance-flattened list of properties available on this type.
     * TODO: add properties_substituted() call around baseClass.flatProperties() to
     *      replace open generic properties
     */
    override fun flatProperties(): MutableMap<String, BmmProperty<*>> {
        return baseClass.flatProperties()
    }

    override fun toDisplayString(): String {
        return typeName()
    }

    /**
     * list of generic parameter substitutions, keyed by formal parameter name, e.g. 'T', 'U'
     * 			create Result.make_caseless (0)
     * 			defining_class.generic_parameters.start
     * 			across generic_parameters as gen_parms_csr loop
     * 				-- if this is not a formal generic parameter, record a substitution
     * 				if not attached {BMM_PARAMETER_TYPE} gen_parms_csr.item then
     * 					check attached {BMM_EFFECTIVE_TYPE} gen_parms_csr.item as bmm_def_type then
     * 						Result.put (bmm_def_type, defining_class.generic_parameters.item_for_iteration.name)
     * 					end
     * 				end
     * 				defining_class.generic_parameters.forth
     * 			end
     */
    private fun genericSubstitutions(): MutableMap<String, BmmEffectiveType> {
        //TODO("Not yet implemented")
        val result = LinkedHashMap<String, BmmEffectiveType>()
        baseClass.genericParametersList.forEach { (param: BmmParameterType) ->

        }
        return result
    }

    override fun isAbstract(): Boolean {
        return baseClass.isAbstract or genericParameters.stream().anyMatch { t: BmmType -> t.isAbstract() }
    }
}