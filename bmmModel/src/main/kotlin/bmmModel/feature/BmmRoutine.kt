package bmmModel.feature

import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmClass
import bmmModel.statement.BmmRoutineSpecification
import bmmModel.type.BmmType

/**
 * Ancestor meta-type of routine definition types.
 *
 * Converted from Eiffel BMM_ROUTINE class.
 */
abstract class BmmRoutine(name: String, documentation: String, aBmmType: BmmType, abstractFlag: Boolean) :
    BmmFeature(name, documentation, aBmmType)
{

    // ------------ Access ------------

    /**
     * Routine parameters.
     */
    var parameters: MutableList<BmmParameter> = mutableListOf()

    /**
     * Routine local variables.
     */
    var locals: MutableList<BmmLocal> = mutableListOf()

    /**
     * Class in which this routine is defined.
     */
    var scope: BmmClass? = null

    /**
     * Formal signature of this element, in the form 'name(param: Type, param: Type, ...): Type'
     */
    override val signatureString: String
        get() {
            val sb = StringBuilder()
            sb.append(name)
            if (parameters.isNotEmpty()) {
                sb.append('(')
                sb.append(parameters.joinToString(", ") { it -> it.signatureString })
                sb.append(')')
            }
            return sb.toString()
        }

    override fun signatureTypeAssociatedClass (func: (BmmClass) -> String): String {
        val sb = StringBuilder()
        sb.append(name)
        if (parameters.isNotEmpty()) {
            sb.append("(")
            sb.append(parameters.joinToString(", ") { it -> it.signatureTypeAssociatedClass(func) })
            sb.append(')')
        }
        return sb.toString()
    }

    /**
     * Specifies the routine, using a concrete descendant of BmmRoutineSpecification.
     */
    val specification: BmmRoutineSpecification? = null

    // ------------ Status ------------

    /**
     * True if this class is designated an abstract type.
     */
    val isAbstract: Boolean = abstractFlag

    // ------------ Modification ------------

    fun addParameter(parameter: BmmParameter) {
        parameters.add(parameter)
    }

}
