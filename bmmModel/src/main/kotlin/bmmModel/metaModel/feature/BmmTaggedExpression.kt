package org.splashform.bmmModel.metaModel.feature

import org.splashform.elModel.expression.ElExpression

/**
 * A named (i.e. tagged) Boolean returning expression that may reference anything referenceable from
 * the class or routine scope; in particular, for a routine scope, 'Result' refers to the Result of
 * the Routine, not of the expression.
 */
class BmmTaggedExpression(name: String) {

    val name: String = name

    lateinit var expression: ElExpression

    override fun toString() = "$name: $expression"
}