package elModel.decision

/**
 * Generic decision branch whose selection depends on a value constraint
 * matching the test value of the enclosing case table.
 *
 * Converted from EL_CASE class.
 */
class ElCase<T>(
    /**
     * Constraint on the test value that selects this branch.
     * Typed as Any since C_OBJECT is not available in this codebase.
     */
    val valueConstraint: Any,

    /**
     * The result of this branch when the constraint matches.
     */
    override val result: T
) : ElDecisionBranch<T>()
