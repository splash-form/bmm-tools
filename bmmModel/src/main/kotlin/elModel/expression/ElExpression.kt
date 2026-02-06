package elModel.expression

import bmmModel.type.BmmType

/**
 * Abstract parent of all Expression Language meta-types. An expression is a
 * meta-type that denotes a value-returning entity within a statement or other
 * expression.
 *
 * Converted from EL_EXPRESSION class.
 */
abstract class ElExpression {

    // ------------ Access ------------

    /**
     * Effective type of this expression, inferred by the compiler from the
     * expression and the model.
     */
    abstract fun evalType(): BmmType

    // ------------ Status Report ------------

    /**
     * True if the evaluation type of this expression is Boolean.
     *
     * Post: Result = evalType().typeName() = "Boolean"
     */
    open fun isBoolean(): Boolean {
        val result = evalType().typeName == "Boolean"
        check(result == (evalType().typeName == "Boolean")) { "Post_is_boolean" }
        return result
    }
}
