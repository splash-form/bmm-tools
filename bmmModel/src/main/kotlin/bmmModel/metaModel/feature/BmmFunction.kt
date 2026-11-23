package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.type.BmmFunctionType
import org.splashform.bmmModel.metaModel.type.BmmParameterType
import org.splashform.bmmModel.metaModel.type.BmmTupleType
import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * BMM meta-type representing a function definition.
 */
class BmmFunction(name: String, documentation: String, aBmmType: BmmType , abstractFlag: Boolean) :
    BmmRoutine(name, documentation, aBmmType, abstractFlag) {

    /**
     * A copy of [other], with its result type, and the type of each parameter that is the formal
     * generic parameter [genericParamName], substituted by [substType]; its alias, scope and
     * assertions are those of [other].
     */
    constructor(other: BmmFunction, genericParamName: String, substType: BmmType):
        this(other.name, other.documentation, substType, other.isAbstract)
    {
            scope = other.scope
            other.parameters.values.forEach { it ->
                val paramType = it.bmmType
                val isFormal = paramType is BmmParameterType && paramType.name == genericParamName
                addParameter(BmmParameter(it.name, if (isFormal) substType else paramType))
            }
            operatorDefinition = other.operatorDefinition
            scope = other.scope
            preConditions.addAll(other.preConditions)
            postConditions.addAll(other.postConditions)
        }

    // ------------ Access ------------

    /**
     * Equivalent operator for this function, if any.
     */
    var operatorDefinition: BmmOperator? = null

    /**
     * Result object.
     */
    var result: BmmResult = BmmResult(aBmmType)

    /**
     * Signature of this model element.
     */
    override val signature: BmmFunctionType
        get() {
            if (parameters.isNotEmpty())
                return BmmFunctionType(BmmTupleType(parameters.values.map { it.bmmType }.toMutableList()), bmmType)
            else
                return BmmFunctionType(bmmType)
        }

    /**
     * Formal signature of this element, in the form
     *      name(param: Type, param: Type, ...): Type
     */
    override val signatureString: String
        get() {
            val sb = StringBuilder(super.signatureString)
            sb.append("${BmmSyntaxDefinitions.TYPE_DELIMITER} ${bmmType.typeSignature}")

            return sb.toString()
        }

    override fun signatureTypeAssociatedClass (formatterFunc: (BmmClass) -> String): String {
        val sb = StringBuilder(super.signatureTypeAssociatedClass (formatterFunc))
        sb.append("${BmmSyntaxDefinitions.TYPE_DELIMITER}\n${bmmType.typeSignatureAssociatedClass(formatterFunc)}")

        return sb.toString()
    }
}
