package org.splashform.elModel.expression

import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * Abstract expression meta-type for constrained expressions, i.e. expressions
 * that wrap a base expression with an additional constraint.
 */
abstract class ElConstrained(baseExpression: ElExpression): ElExpression() {

    /**
     * The base expression being constrained.
     */
    val baseExpression: ElExpression = baseExpression

    // ------------ Access ------------

    /**
     * Effective type of this expression, delegated to the base expression.
     */
    override fun evalType(): BmmType = baseExpression.evalType()
}
