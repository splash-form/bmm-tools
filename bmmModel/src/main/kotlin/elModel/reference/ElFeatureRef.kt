package elModel

import elModel.expression.ElValueGenerator

/**
 * Abstract expression meta-type for references to features (properties,
 * routines) within a class.
 */
abstract class ElFeatureRef(name: String): ElValueGenerator(name) {

    // ------------ Access ------------

    /**
     * Optional scoper that qualifies this feature reference within a
     * chained expression, e.g. the 'x' in 'x.y'.
     */
    var scoper: ElValueGenerator? = null

    // ------------ Access ------------

    /**
     * Reference form of this feature ref, including scoper if present.
     */
    override fun reference(): String {
        val sc = scoper
        return if (sc != null)
            "${sc.reference()}.${name}"
        else
            name
    }

    override fun toString(): String {
        return reference()
    }
}
