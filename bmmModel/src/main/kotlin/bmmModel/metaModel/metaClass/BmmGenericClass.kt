package org.splashform.bmmModel.metaModel.metaClass

import org.splashform.bmmModel.metaModel.feature.BmmUnitaryProperty
import org.splashform.bmmModel.transform.BmmClassFlattener
import org.splashform.bmmModel.metaModel.type.BmmGenericType
import org.splashform.bmmModel.metaModel.type.BmmParameterType
import kotlin.collections.iterator

/**
 * BMM meta-type for a generic (i.e. templated) class in an object model.
 */
class BmmGenericClass(srcDesc: BmmSourceArtifact, name: String, documentation: String, abstractFlag: Boolean) :
    BmmClass(srcDesc, name, documentation, abstractFlag) {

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
        return genericParameters.containsKey(aGenParmName)
    }

    // ------------ Modification ------------

    /**
     * Add a generic parameter, and link it to the corresponding definition in any generic ancestor
     */
    fun addGenericParameter(aGenParmDef: BmmParameterType) {
        require(!hasGenericParameter(aGenParmDef.name)) { "New_gen_parm_def" }

        genericParameters[aGenParmDef.name] = aGenParmDef

        // Connect generic parm def with matching def in parent classes if any
        for ((_, ancType) in inheritanceParents) {
            val ancClass = ancType.definingClass
            if (ancClass is BmmGenericClass && ancClass.hasGenericParameter(aGenParmDef.name)) {
                aGenParmDef.setInheritancePrecursor(ancClass.genericParameters[aGenParmDef.name]!!)
                break
            }
        }

        // Add synthesised properties for any open type properties whose constrainer types redefine
        // the constrainer types of the corresponding parent. For example if this class is Interval; <T:Ordered>
        // and it has a parent Interval <T: PartOrdered>, where Ordered further constrains PartOrdered, then any
        // properties from Interval of type T should be recreated in Interval.
        inheritanceParents.values.forEach { ancType ->
            if (ancType.definingClass is BmmGenericClass) {
                val ancGenCLass = ancType.definingClass as BmmGenericClass
                ancGenCLass.genericParameters.values.forEach { ancGenParmType ->
                    if (ancGenParmType.name.equals(aGenParmDef.name, ignoreCase = true)
                        && aGenParmDef.isConstrained
                        && aGenParmDef.inheritancePrecursor != null
                        && aGenParmDef.effectiveType.typeName != aGenParmDef.inheritancePrecursor!!.effectiveType.typeName
                    )
                        ancGenCLass.asFlatProperties().properties().forEach { (propName, prop) ->
                            if (prop is BmmUnitaryProperty
                                && prop.unitaryBmmType == aGenParmDef.inheritancePrecursor!!
                            ) {
                                // create a new property with the synthesised generic parameter type
                                val newProp: BmmUnitaryProperty = prop.createDuplicate()
                                replaceFeature(newProp)
                            }
                        }
                }
            }
        }

        check(genericParameters[aGenParmDef.name] == aGenParmDef) { "generic parameter added" }
    }

    /**
     * Link each formal generic parameter of this class given as an actual parameter of a generic
     * inheritance parent to the formal parameter of the parent in that position, its inheritance
     * precursor, whose constraint it then has if it states none
     * ([BmmParameterType.flattenedConformsToType]): the `T` of `class IMPORTED_VERSION<T>`
     * `is_a VERSION<T>` is constrained to `LOCATABLE` by `VERSION<T: LOCATABLE>`. Of several such
     * parents, by the first. Done once all classes are built ([BmmModel.finalise]).
     */
    fun linkInheritedParameterConstraints() {
        inheritanceParents.values.filterIsInstance<BmmGenericType>().forEach { parent ->
            parent.definingClass.genericParameters.values.zip(parent.genericParameters).forEach { (formal, actual) ->
                if (actual is BmmParameterType && actual === genericParameters[actual.name] && actual !== formal && actual.inheritancePrecursor == null)
                    actual.setInheritancePrecursor(formal)
            }
        }
    }

    // ------------ Factory ------------

    /**
     * Generate a fully open generic type that corresponds to this class definition
     */
    override val type: BmmGenericType
        get()  {
            val result = BmmGenericType(this)
            genericParameters.values.forEach { result.addGenericParameter(it) }
            return result
        }

    /**
     * inheritance flattened form of class
     */
    override fun asFlat(includeAny: Boolean):BmmClass {
        if (!includeAny)
            return BmmClassFlattener(this).flatten(false)
        if (_flatCache == null)
            _flatCache = BmmClassFlattener(this).flatten(true)
        return _flatCache!!
    }
}
