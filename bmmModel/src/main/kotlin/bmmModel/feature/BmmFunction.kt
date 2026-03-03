package bmmModel.feature

import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmClass
import bmmModel.metaType.BmmFunctionType
import bmmModel.type.BmmParameterType
import bmmModel.type.BmmTupleType
import bmmModel.type.BmmType

/**
 * Meta-type representing a function definition.
 *
 * Converted from Eiffel BMM_FUNCTION class.
 */
class BmmFunction(name: String, documentation: String, aBmmType: BmmType , abstractFlag: Boolean) :
    BmmRoutine(name, documentation, aBmmType, abstractFlag) {

    constructor(other: BmmFunction, genericParamName: String, substType: BmmType):
        this(other.name, other.documentation, substType, other.isAbstract) {
            parameters.forEach { param ->
                if (param.name == genericParamName)
                    param.bmmType.substituteFormalGenericType(genericParamName, substType)
            }
        }

    // ------------ Access ------------

    /**
     * Equivalent operator for this function, if any.
     */
    var operatorDefinition: BmmOperator? = null

    var result: BmmResult = BmmResult(aBmmType)

    /**
     * Signature of this model element.
     */
    override val signature: BmmFunctionType
        get() {
            if (parameters.isNotEmpty())
                return BmmFunctionType(BmmTupleType(parameters.map { it.bmmType }.toMutableList()), bmmType)
            else
                return BmmFunctionType(bmmType)
        }

    /**
     * Formal signature of this element, in the form 'name(param: Type, param: Type, ...): Type'
     */
    override val signatureString: String
        get() {
            val sb = StringBuilder(super.signatureString)
            sb.append("${BmmDefinitions.TYPE_DELIMITER}${bmmType.typeSignature}")

            return sb.toString()
        }

    override fun signatureTypeAssociatedClass (func: (BmmClass) -> String): String {
        val sb = StringBuilder(super.signatureTypeAssociatedClass (func))
        sb.append("${BmmDefinitions.TYPE_DELIMITER}\n${bmmType.typeSignatureAssociatedClass(func)}")

        return sb.toString()
    }
}
