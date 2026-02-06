package bmmModel.statement

import bmmModel.feature.BmmFunction
import elModel.expression.ElBooleanExpression

/**
 * Statement type representing a Boolean assertion, which is a wrapper statement like 'assert'
 * or 'check' coupled with a simple parameter-less Boolean-returning function
 * consisting of just one Boolean-valued expression.
 */
class BmmAssertion(definition: BmmFunction) : BmmSimpleStatement() {

    // ------------ Access ------------

    /**
     * The Boolean expression to be asserted.
     */
    var definition: BmmFunction = definition

}