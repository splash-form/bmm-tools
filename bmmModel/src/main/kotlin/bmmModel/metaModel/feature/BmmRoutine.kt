package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmEntity.Companion.ENTITY_CATEGORY_AXIS_DELIMITER
import org.splashform.bmmModel.metaModel.statement.BmmRoutineSpecification
import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * Ancestor meta-type of routine definition types.
 */
abstract class BmmRoutine(name: String, documentation: String, aBmmType: BmmType, abstractFlag: Boolean) :
    BmmFeature(name, documentation, aBmmType)
{

    // ------------ Access ------------

    /**
     * Routine parameters.
     */
    var parameters: MutableMap<String, BmmParameter> = mutableMapOf()

    /**
     * Routine local variables.
     */
    var locals: MutableMap<String, BmmLocal> = mutableMapOf()

    /**
     * Class in which this routine is defined.
     */
    var scope: BmmClass? = null

    /**
     * Function preconditions, defined as a simple Boolean-returning BmmFunctions
     */
    val preConditions: MutableList<BmmTaggedExpression> = mutableListOf()

    fun addPreCondition(preCond: BmmTaggedExpression) {
        preConditions.add(preCond)
    }

    /**
     * Function postconditions, defined as a simple Boolean-returning BmmFunctions
     */
    val postConditions: MutableList<BmmTaggedExpression> = mutableListOf()

    fun addPostCondition(postCond: BmmTaggedExpression) {
        postConditions.add(postCond)
    }

    /**
     * specification of routine, which might be inline statements, or a built in,
     * or an external call to a library in another language
     */
    lateinit var definition: BmmRoutineSpecification

    /**
     * Formal signature of this element, in the form 'name(param: Type, param: Type, ...): Type'
     */
    override val signatureString: String
        get() {
            val sb = StringBuilder()
            sb.append(name)
            if (parameters.isNotEmpty()) {
                sb.append('(')
                sb.append(parameters.values.joinToString(", ") { it -> it.signatureString })
                sb.append(')')
            }
            return sb.toString()
        }

    override fun signatureTypeAssociatedClass (formatterFunc: (BmmClass) -> String): String {
        val sb = StringBuilder()
        sb.append(name)
        if (parameters.isNotEmpty()) {
            sb.append("(")
            sb.append(parameters.values.joinToString(", ") { it -> it.signatureTypeAssociatedClass(formatterFunc) })
            sb.append(')')
        }
        return sb.toString()
    }

    /**
     * Specifies the routine, using a concrete descendant of BmmRoutineSpecification.
     */
    val specification: BmmRoutineSpecification? = null

    /**
     * String name of pixmap for attribute
     */
    override val entityCategory: String = this::class.simpleName!!

    // ------------ Status ------------

    /**
     * True if this class is designated an abstract type.
     */
    val isAbstract: Boolean = abstractFlag

    // ------------ Modification ------------

    fun addParameter(parameter: BmmParameter) {
        parameters.put(parameter.name, parameter)
    }

}
