package elModel

import elModel.agent.ElAgent

/**
 * Interface for expression meta-types that represent calls to agents.
 * Modelled as an interface because EL_FUNCTION_CALL inherits from both
 * EL_FEATURE_REF and EL_AGENT_CALL in the specification.
 *
 * Converted from EL_AGENT_CALL class.
 */
interface ElAgentCall {

    // ------------ Access ------------

    /**
     * Agent being called.
     */
    val agent: ElAgent
}
