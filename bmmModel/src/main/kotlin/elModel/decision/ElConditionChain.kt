package elModel.decision

import bmmModel.type.BmmType

/**
 * Generic decision table based on a chain of condition/result pairs,
 * i.e. an if/elseif/else structure.
 *
 * Converted from EL_CONDITION_CHAIN class.
 */
class ElConditionChain<T>(
    /**
     * The conditional expression branches (redefined from ElDecisionTable).
     */
    override val items: List<ElConditionalExpression<T>>,

    /**
     * The result to use when no condition matches.
     */
    override val elseResult: T
) : ElDecisionTable<T>() {

    // ------------ Access ------------

    /**
     * Effective type of this expression.
     * Note: requires type resolution from model context.
     */
    override fun evalType(): BmmType {
        throw UnsupportedOperationException("Requires type resolution from model context")
    }
}
