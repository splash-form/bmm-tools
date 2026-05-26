package org.splashform.elModel.decision

import org.splashform.elModel.expression.ElTerminal

/**
 * Generic decision branch whose selection depends on a value constraint
 * matching the test value of the enclosing case table.
 */
class ElCase<T: ElTerminal>(valueConstraint: Any, result: T) : ElDecisionBranch<T>() {

    /**
     * Constraint on the test value that selects this branch.
     * Typed as Any since C_OBJECT is not available in this codebase.
     * Examples:
     *     |1..4|
     *     |>=0.75|
     * TODO: the type can be changed when the AOM is visible to BMM
     */
    val valueConstraint: Any = valueConstraint

    /**
     * The result of this branch when the constraint matches.
     */
    override val result: T = result
}
