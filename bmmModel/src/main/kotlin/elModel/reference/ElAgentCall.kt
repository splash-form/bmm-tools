package org.splashform.elModel

import org.splashform.elModel.agent.ElAgent

/**
 * Interface for expression meta-types that represent calls to agents.
 * Modelled as an interface because ElFunctionCall inherits from both
 * ElFeatureRef and ElAgentCall in the specification.
 */
interface ElAgentCall {

    // ------------ Access ------------

    /**
     * Agent being called.
     */
    val agent: ElAgent
}
