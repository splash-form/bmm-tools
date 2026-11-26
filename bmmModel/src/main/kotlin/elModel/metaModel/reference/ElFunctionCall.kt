package org.splashform.elModel

import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.elModel.agent.ElFunctionAgent

/**
 * Expression meta-type for function calls. A function call is both a feature
 * reference (to the called function) and an agent call (it invokes an agent
 * with all arguments closed).
 */
open class ElFunctionCall(name: String, agent: ElFunctionAgent): ElFeatureRef(name), ElAgentCall {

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

    override val isResolved: Boolean
        get() = agent.isResolved

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the function agent's
     * return type.
     */
    override fun evalType(): BmmType = narrowedType ?: agent.evalType().resultType

    /**
     * Reference form of this function call.
     */
    override fun reference(): String {
        val scoperStr = if (scoper != null) "${scoper!!.reference()}." else ""

        return "$scoperStr${agent.reference()}"
    }
}
