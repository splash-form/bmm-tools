package elModel.agent

import bmmModel.feature.BmmFunction
import bmmModel.metaType.BmmFunctionType

/**
 * Expression meta-type for agent references to functions. The eval_type
 * is a BmmFunctionType corresponding to the signature of the referenced
 * function.
 *
 * Converted from EL_FUNCTION_AGENT class.
 */
class ElFunctionAgent : ElAgent() {

    // ------------ Access ------------

    /**
     * The function definition this agent refers to. Convenience typed accessor
     * for the inherited definition property.
     */
    var functionDefinition: BmmFunction?
        get() = definition as? BmmFunction
        set(value) { definition = value }

    /**
     * Effective type of this expression, which is a BmmFunctionType.
     *
     * Post: Result is a BmmFunctionType
     */
    override fun evalType(): BmmFunctionType {
        return (definition as BmmFunction).signature
    }
}
