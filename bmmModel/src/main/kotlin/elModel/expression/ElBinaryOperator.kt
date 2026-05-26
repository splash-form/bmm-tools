package org.splashform.elModel.expression

import org.splashform.bmmModel.feature.BmmOperator
import org.splashform.elModel.ElFunctionCall

/**
 * Expression meta-type for binary operator expressions, i.e. operators with
 * two operands, such as 'x + y' or 'a and b'.
 */
class ElBinaryOperator(operator: BmmOperator, leftOperand: ElExpression, rightOperand: ElExpression): ElOperator(operator) {

    /**
     * The left operand of this binary operator.
     */
    var leftOperand: ElExpression = leftOperand

    /**
     * The right operand of this binary operator.
     */
    var rightOperand: ElExpression = rightOperand

    override fun toString(): String {
        val exprSb = StringBuilder()
        if (precedenceOverridden)
            exprSb.append('(')

        exprSb.append(leftOperand.toString())
        exprSb.append(" $operator ")
        exprSb.append(rightOperand.toString())

        if (precedenceOverridden)
            exprSb.append(')')
        return exprSb.toString()
    }
}
