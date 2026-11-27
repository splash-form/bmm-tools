package org.splashform.elModel.reference

import org.splashform.bmmModel.metaModel.type.BmmFunctionType
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.elModel.expression.ElTuple
import org.splashform.elModel.expression.ElValueGenerator

/**
 * Expression meta-type for a call of the lambda (agent) held by a variable of function type, e.g.
 * of a routine parameter `rmcc: (String, String) -> Boolean`, called as `rmcc (a, b)`. Unlike an
 * [org.splashform.elModel.ElFunctionCall], there is no routine definition: the signature is the
 * type of the variable.
 */
class ElLambdaCall(variable: ElVariableRef, args: ElTuple) : ElValueGenerator(variable.name) {

    // ------------ Access ------------

    /**
     * The variable holding the lambda called.
     */
    val variable: ElVariableRef = variable

    /**
     * The arguments of the call.
     */
    val args: ElTuple = args

    /**
     * The signature of the lambda, the type of the [variable]; null if it is not resolved, or not
     * of function type.
     */
    val signature: BmmFunctionType?
        get() = if (variable.isResolved) variable.evalType() as? BmmFunctionType else null

    // ------------ Status Report ------------

    override val isWritable: Boolean
        get() = false

    override val isResolved: Boolean
        get() = signature != null

    // ------------ Access ------------

    /**
     * Effective type of this expression: the result type of the [signature].
     */
    override fun evalType(): BmmType = narrowedType ?: signature!!.resultType

    /**
     * Reference form of this call, `name(args)`.
     */
    override fun reference(): String = "$name($args)"
}
