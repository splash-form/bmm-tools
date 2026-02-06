package elModel.decision

import bmmModel.type.BmmType
import elModel.expression.ElValueGenerator

/**
 * Generic decision table based on matching a test value against value
 * constraints, i.e. a case/switch structure.
 *
 * Converted from EL_CASE_TABLE class.
 */
class ElCaseTable<T>(
    /**
     * The value generator providing the test value to match against.
     */
    val testValue: ElValueGenerator,

    /**
     * The case branches (redefined from ElDecisionTable).
     */
    override val items: List<ElCase<T>>,

    /**
     * The result to use when no case matches.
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
