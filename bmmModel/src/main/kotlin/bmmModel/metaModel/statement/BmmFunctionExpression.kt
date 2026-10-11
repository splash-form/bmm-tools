package org.splashform.bmmModel.metaModel.statement

import org.splashform.elModel.expression.ElExpression

/**
 * Class representing a short form routine definition for a function, that
 * can be optimised. Syntactically defined using:
 *      func(args...): Type = expression
 */
class BmmFunctionExpression(expr: ElExpression): BmmRoutineSpecification() {

    var body: ElExpression = expr

}