package org.splashform.elModel.decision

import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.elModel.expression.ElTerminal
import org.splashform.elModel.expression.ElValueGenerator

/**
 * Compound expression consisting of a list of value-range / expression pairs, and an else
 * member that as a whole, represents a case statement flavour of decision table.
 *
 * Evaluated by iterating through items and for each one, comparing input to the item
 * value_range. If the input is in the range, the evaluation result of the table is that
 * item’s result evaluation result.
 *
 * If no member of items has a True-returning condition, the evaluation result is the
 * result of evaluating the else expression.
 *
 * Example:
 *
 *      case gfr.range in
 *         ===================
 *         #normal:      1,
 *         #low:         0.75,
 *         #very_low:    0.5
 *         ===================
 *      ;
*/

class ElCaseTable<T: ElTerminal>(
    testValue: ElValueGenerator, items: List<ElCase<T>>, elseResult: T
) : ElDecisionTable<T>() {

    // ------------ Access ------------

    /**
     * The value generator providing the test value to match against.
     */
    val testValue: ElValueGenerator = testValue

    /**
     * The case branches (redefined from ElDecisionTable).
     */
    override val items: List<ElCase<T>> = items

    /**
     * The result to use when no case matches.
     */
    override val elseResult: T = elseResult

    /**
     * Effective type of this expression.
     * Note: requires type resolution from model context.
     */
    override fun evalType(): BmmType {
        throw UnsupportedOperationException("Requires type resolution from model context")
    }
}
