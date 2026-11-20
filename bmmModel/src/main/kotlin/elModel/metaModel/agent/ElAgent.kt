package org.splashform.elModel.agent

import org.splashform.bmmModel.metaModel.feature.BmmRoutine
import org.splashform.bmmModel.metaModel.type.BmmType
import elModel.ElDefinitions
import org.splashform.elModel.ElFeatureRef
import org.splashform.elModel.expression.ElTuple

/**
 * Abstract expression meta-type for agent (delayed routine) references.
 * An agent is a first-class reference to a routine that may have some
 * arguments closed (bound) and some open (unbound).
 */
abstract class ElAgent(name: String) : ElFeatureRef(name) {

    // ------------ Access ------------

    /**
     * Closed (bound) arguments of the agent call, if any.
     * FIXME: re-implement closed and open args in single list
     */
    var closedArgs: ElTuple = ElTuple(listOf())

    /**
     * Open (unbound) argument names of the agent, if any.
     */
    val openArgs: MutableList<String> = mutableListOf()

    /**
     * The routine definition this agent refers to.
     */
    lateinit var definition: BmmRoutine

    // ------------ Status Report ------------

    override val isWritable: Boolean
        get() = false

    override val isResolved: Boolean
        get() = ::definition.isInitialized

    // ------------ Access ------------

    /**
     * Effective type of this expression.
     *
     * Post: definition /= Void implies Result /= Void
     */
    override fun evalType(): BmmType {
        val result = definition.signature
        return result
    }

    /**
     * True if all arguments are closed, making this agent directly callable.
     *
     * Post: Result = openArgs.isEmpty()
     */
    fun isCallable(): Boolean {
        return openArgs.isEmpty()
    }

    /**
     * Reference form of this agent, including scoper and arguments.
     */
    override fun reference(): String {
        val resultSb = StringBuilder()

        // output the routine name
        resultSb.append(if (scoper != null) "${scoper!!.reference()}.${name}" else name)

        // output the open paren
        resultSb.append("(")

        // output the open args
        if (openArgs.isNotEmpty()) {
            if (openArgs.size > 1) {resultSb.append('(')}
            resultSb.append(openArgs.joinToString(), )
            if (openArgs.size > 1) {resultSb.append(')')}

            // lambda arrow
            resultSb.append(" ${ElDefinitions.SYM_LAMBDA_ARROW} ")
        }

        // closed args + closing paren
        resultSb.append("$closedArgs)")
        return resultSb.toString()
    }
}
