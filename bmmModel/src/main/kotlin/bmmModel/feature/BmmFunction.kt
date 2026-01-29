package bmmModel.feature

import bmmModel.definitions.BmmDefinitions
import bmmModel.metaType.BmmFunctionType
import bmmModel.type.BmmParameterType
import bmmModel.type.BmmTupleType
import bmmModel.type.BmmType

/**
 * Meta-type representing a function definition.
 *
 * Converted from Eiffel BMM_FUNCTION class.
 */
class BmmFunction : BmmRoutine {

    constructor(name: String,
                documentation: String,
                abstractFlag: Boolean,
                aBmmType: BmmType,
                isNullableFlag: Boolean
    ): super (name, documentation, abstractFlag) {
        assignBmmType(aBmmType)
        isNullable = isNullableFlag
    }

    constructor(other: BmmFunction, genericParamName: String, substType: BmmType):
            this(other.name, other.documentation, other.isAbstract, substType, other.isNullable) {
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

    var result: BmmResult = BmmResult()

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

}
