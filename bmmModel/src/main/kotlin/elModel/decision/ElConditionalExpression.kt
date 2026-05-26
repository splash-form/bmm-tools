package org.splashform.elModel.decision

import org.splashform.elModel.expression.ElExpression

/**
 * Generic decision branch whose selection depends on a Boolean condition
 * expression evaluating to True.
 */
class ElConditionalExpression<T>(
    /**
     * The Boolean condition that gates this branch.
     */
    val condition: ElExpression,

    /**
     * The result of this branch when the condition is True.
     */
    override val result: T
) : ElDecisionBranch<T>() {

    init {
        require(condition.isBoolean()) { "Inv_condition_is_boolean" }
    }
}
