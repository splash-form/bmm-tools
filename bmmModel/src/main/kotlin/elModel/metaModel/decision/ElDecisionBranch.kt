package org.splashform.elModel.decision

/**
 * Abstract generic parent of branch items in a decision table. Each branch
 * contains a result of type T.
 */
abstract class ElDecisionBranch<T> {

    // ------------ Access ------------

    /**
     * The result of this branch when selected.
     */
    abstract val result: T
}
