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

    /**
     * The expression as written in the source it was read from, e.g. for display; empty if
     * unknown, e.g. for an expression not read from a source.
     */
    var sourceText: String = ""

    /** Line in the source file on which the expression is declared; 0 if unknown. */
    var sourceLine: Int = 0

    override fun toString() = "$name: $expression"
}