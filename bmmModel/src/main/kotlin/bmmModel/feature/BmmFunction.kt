package bmmModel.feature

import bmmModel.metaType.BmmFunctionType
import bmmModel.type.BmmTupleType

/**
 * Meta-type representing a function definition.
 *
 * Converted from Eiffel BMM_FUNCTION class.
 */
class BmmFunction(name: String, documentation: String) : BmmRoutine(name, documentation) {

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
