package elModel.agent

import bmmModel.feature.BmmRoutine
import bmmModel.type.BmmType
import elModel.ElFeatureRef
import elModel.expression.ElTuple

/**
 * Abstract expression meta-type for agent (delayed routine) references.
 * An agent is a first-class reference to a routine that may have some
 * arguments closed (bound) and some open (unbound).
 */
abstract class ElAgent(name: String) : ElFeatureRef(name) {

    // ------------ Access ------------

    /**
     * Closed (bound) arguments of the agent call, if any.
     */
    var closedArgs: ElTuple? = null

    /**
     * Open (unbound) argument names of the agent, if any.
     */
    var openArgs: List<String>? = null

    /**
     * The routine definition this agent refers to.
     */
    lateinit var definition: BmmRoutine

    // ------------ Status Report ------------

    override val isWritable: Boolean
        get() = false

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
     * Post: Result = (openArgs = Void or else openArgs.isEmpty())
     */
    fun isCallable(): Boolean {
        val result = openArgs == null || openArgs!!.isEmpty()
        check(result == (openArgs == null || openArgs!!.isEmpty())) { "Post_is_callable" }
        return result
    }

    /**
     * Reference form of this agent, including scoper and arguments.
     */
    override fun reference(): String {
        val sc = scoper
        return if (sc != null) {
            "${sc.reference()}.${name}"
        } else {
            name
        }
    }
}
