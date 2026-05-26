package org.splashform.elModel.reference

import org.splashform.bmmModel.statement.BmmSimpleStatement
import org.splashform.elModel.agent.ElAgent
import org.splashform.elModel.ElAgentCall
import org.splashform.elModel.agent.ElFunctionAgent
import org.splashform.elModel.agent.ElProcedureAgent

/**
 * Statement type representing a call to a procedure via an agent reference.
 * Also inherits ElAgentCall from the specification.
 */
class BmmProcedureCall(name: String) : BmmSimpleStatement(), ElAgentCall {

    // ------------ Access ------------

    /**
     * The procedure agent being called.
     */
    override var agent: ElAgent = ElProcedureAgent(name)
        private set

    // ------------ Modification ------------

    /**
     * Set the procedure agent for this call.
     */
    fun setAgent(value: ElProcedureAgent) {
        agent = value
    }
}