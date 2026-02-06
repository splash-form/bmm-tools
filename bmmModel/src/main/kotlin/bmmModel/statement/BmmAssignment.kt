package bmmModel.statement

import elModel.expression.ElExpression
import elModel.expression.ElValueGenerator

/**
 * Statement type representing assignment of a source expression to a
 * writable target value generator.
 *
 * Converted from BMM_ASSIGNMENT class.
 */
class BmmAssignment : BmmSimpleStatement() {

    // ------------ Access ------------

    /**
     * The writable target of the assignment.
     *
     * Inv: target.isWritable
     */
    lateinit var target: ElValueGenerator

    /**
     * The source expression whose value is assigned to the target.
     */
    lateinit var source: ElExpression
}
