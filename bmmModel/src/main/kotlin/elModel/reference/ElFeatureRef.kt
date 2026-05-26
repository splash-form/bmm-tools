package org.splashform.elModel

import org.splashform.elModel.expression.ElValueGenerator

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

    /**
     * Reference form of this feature ref, including scoper if present.
     */
    override fun reference(): String {
        return if (scoper != null)
            "${scoper!!.reference()}.${name}"
        else
            name
    }

}
