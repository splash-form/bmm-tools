package org.splashform.bmmModel.metaModel.statement

import org.splashform.elModel.expression.ElExpression
import org.splashform.elModel.expression.ElValueGenerator

/**
 * Statement type representing assignment of a source expression to a
 * writable target value generator.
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
