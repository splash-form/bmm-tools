package bmmModel.metaClass

import bmmModel.flattener.BmmClassFlattener
import bmmModel.type.BmmGenericType
import bmmModel.type.BmmParameterType
import bmmModel.type.BmmSimpleType

/**
 * Definition of a generic class in an object model.
 *
 * Converted from Eiffel BMM_GENERIC_CLASS class.
 */
class BmmGenericClass(name: String, documentation: String, abstractFlag: Boolean) :
    BmmClass(name, documentation, abstractFlag) {

    // ------------ Access ------------

    /**
     * List of generic parameter definitions, keyed by name of generic parameter
     */
    val genericParameters: MutableMap<String, BmmParameterType> = mutableMapOf()

    /**
     * For a generic class, list of types to which generic parameter types of an actual generic type
     * would have to conform
     */
    val genericParameterConformanceTypes: List<String>
        get() = genericParameters.values.map { it.effectiveType.typeName }

    /**
     * For a generic class, type to which generic parameter [aName] conforms
     */
    fun genericParameterConformanceType(aName: String): String {
        require(hasGenericParameter(aName)) { "has_generic_parameter" }
        return genericParameters[aName.uppercase()]!!.effectiveType.typeName
    }

    // ------------ Status Report ------------

    /**
     * True if [aGenParmName] is among the generic parameters
     */
    fun hasGenericParameter(aGenParmName: String): Boolean {
        require(aGenParmName.isNotEmpty()) { "Generic_parameter_name_valid" }
        return genericParameters.containsKey(aGenParmName.uppercase())
    }

    // ------------ Modification ------------

    /**
     * Add a generic parameter, and link it to the corresponding definition in any generic ancestor
     */
    fun addGenericParameter(aGenParmDef: BmmParameterType) {
        require(!hasGenericParameter(aGenParmDef.name)) { "New_gen_parm_def" }

        genericParameters[aGenParmDef.name.uppercase()] = aGenParmDef

        // Connect generic parm def with matching def in parent classes if any
        if (ancestors.isNotEmpty()) {
            for ((_, ancType) in ancestors) {
                if (aGenParmDef.inheritancePrecursor != null) break
                val ancClass = ancType.definingClass
                if (ancClass is BmmGenericClass) {
                    if (ancClass.hasGenericParameter(aGenParmDef.name)) {
                        ancClass.genericParameters[aGenParmDef.name.uppercase()]?.let { genParm ->
                            aGenParmDef.setInheritancePrecursor(genParm)
                        }
                    }
                }
            }
        }

        check(genericParameters[aGenParmDef.name.uppercase()] == aGenParmDef) { "generic parameter added" }
    }

    // ------------ Factory ------------

    /**
     * Generate a fully open generic type that corresponds to this class definition
     */
    override val type: BmmGenericType by lazy {
        val result = BmmGenericType(this)
        for ((_, genParm) in genericParameters) {
            result.addGenericParameter(genParm)
        }
        result
    }

    /**
     * inheritance flattened form of class
     */
    override fun toFlat():BmmClass {
        if (_flatBmmClassCache == null) {
            val flattener = BmmClassFlattener(this)
            _flatBmmClassCache = flattener.flatten()
        }
        return _flatBmmClassCache!!
    }
}
