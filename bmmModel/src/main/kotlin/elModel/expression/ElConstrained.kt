package elModel.expression

import bmmModel.type.BmmType

/**
 * Abstract expression meta-type for constrained expressions, i.e. expressions
 * that wrap a base expression with an additional constraint.
 *
 * Converted from EL_CONSTRAINED class.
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
