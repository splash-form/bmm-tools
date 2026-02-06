package elModel

import bmmModel.type.BmmType
import elModel.agent.ElFunctionAgent

/**
 * Expression meta-type for function calls. A function call is both a feature
 * reference (to the called function) and an agent call (it invokes an agent
 * with all arguments closed).
 *
 * Converted from EL_FUNCTION_CALL class.
 */
class ElFunctionCall(agent: ElFunctionAgent): ElFeatureRef(), ElAgentCall {

    /**
     * The function agent being called.
     */
    override val agent: ElFunctionAgent = agent

    init {
        require(agent.isCallable()) { "Inv_agent_callable" }
    }

    // ------------ Status Report ------------

    override val isWritable: Boolean
        get() = false

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the function agent's
     * return type.
     */
    override fun evalType(): BmmType = agent.evalType().resultType

    /**
     * Reference form of this function call.
     */
    override fun reference(): String {
        val sc = scoper
        return if (sc != null) {
            "${sc.reference()}.${agent.name}"
        } else {
            agent.name
        }
    }
}
