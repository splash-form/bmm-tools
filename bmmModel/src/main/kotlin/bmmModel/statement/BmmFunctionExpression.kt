package org.splashform.bmmModel.statement

import org.splashform.bmmModel.value.BmmBooleanValue
import org.splashform.elModel.expression.ElExpression
import org.splashform.elModel.expression.ElLiteral

/**
 * Class representing a short form routine definition for a function, that
 * can be optimised. Syntactically defined using:
 *      func(args...): Type = expression
 */
class BmmFunctionExpression(expr: ElExpression): BmmRoutineSpecification() {

    var body: ElExpression = expr

}