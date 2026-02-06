package elModel.decision

import elModel.expression.ElTerminal

/**
 * Abstract generic expression meta-type for decision tables, i.e. structures
 * with multiple branches each producing a result of type T.
 *
 * Converted from EL_DECISION_TABLE class.
 */
abstract class ElDecisionTable<T> : ElTerminal() {

    // ------------ Access ------------

    /**
     * The branches of this decision table.
     */
    abstract val items: List<ElDecisionBranch<T>>

    /**
     * The result to use when no branch matches.
     */
    abstract val elseResult: T
}
