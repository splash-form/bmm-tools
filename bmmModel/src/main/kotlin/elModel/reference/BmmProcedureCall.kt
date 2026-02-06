package elModel.reference

import bmmModel.statement.BmmSimpleStatement
import elModel.agent.ElAgent
import elModel.ElAgentCall
import elModel.agent.ElProcedureAgent

/**
 * Statement type representing a call to a procedure via an agent reference.
 * Also inherits EL_AGENT_CALL from the specification.
 *
 * Converted from BMM_PROCEDURE_CALL class.
 */
class BmmProcedureCall : BmmSimpleStatement(), ElAgentCall {

    // ------------ Access ------------

    /**
     * The procedure agent being called.
     */
    override var agent: ElAgent = ElProcedureAgent()
        private set

    // ------------ Modification ------------

    /**
     * Set the procedure agent for this call.
     */
    fun setAgent(value: ElProcedureAgent) {
        agent = value
    }
}