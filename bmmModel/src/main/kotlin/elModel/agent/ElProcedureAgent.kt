package elModel.agent

import bmmModel.feature.BmmProcedure
import bmmModel.metaType.BmmProcedureType

/**
 * Expression meta-type for agent references to procedures. The eval_type
 * is a BmmProcedureType corresponding to the signature of the referenced
 * procedure.
 *
 * Converted from EL_PROCEDURE_AGENT class.
 */
class ElProcedureAgent(name: String) : ElAgent(name) {

    // ------------ Access ------------

    /**
     * The procedure definition this agent refers to. Convenience typed accessor
     * for the inherited definition property.
     */
    var procedureDefinition: BmmProcedure
        get() = definition as BmmProcedure
        set(value) { definition = value }

    /**
     * Effective type of this expression, which is a BmmProcedureType.
     *
     * Post: Result is a BmmProcedureType
     */
    override fun evalType(): BmmProcedureType {
        return (definition as BmmProcedure).signature
    }
}
