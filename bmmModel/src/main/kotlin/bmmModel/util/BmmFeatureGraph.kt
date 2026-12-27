package org.splashform.bmmModel.util

import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmUtils.dataStructures.SimpleGraph

/**
 * Redefinition lineage of the feature [featureName] of [rootClass]: a graph whose root is the
 * feature as [rootClass] has it ([rootFeature]: its own, or one it inherits), with an edge from
 * each feature to each of its redefinitions, i.e. the features of the same name declared by the
 * descendants of [rootClass], the nearest ones in each line of descent (a descendant that does
 * not redeclare the feature is passed through). Under multiple inheritance a redefinition may
 * have more than one parent in the graph. Used, e.g., to delete or rename a feature everywhere
 * it is (re)declared.
 *
 * Each feature is the object declared by its class (its [BmmFeature.scope]), so that the graph
 * can be shown, or used to edit the sources of those classes.
 */
class BmmFeatureGraph(rootClass: BmmClass, featureName: String) : SimpleGraph<BmmFeature>() {

    val rootClass: BmmClass = rootClass

    val featureName: String = featureName

    /** The feature [featureName] of the flat form of [rootClass]. */
    val rootFeature: BmmFeature

    init {
        val flat = rootClass.asFlat()
        require(flat.hasFeature(featureName)) { "Feature_valid: ${rootClass.name}.$featureName" }

        rootFeature = flat.features.getValue(featureName)
        addVertex(rootFeature)
        buildAll(rootClass, rootFeature, mutableSetOf())
    }

    /**
     * Add the redefinitions of [feature] in the descendants of [bmmClass] (which has [feature],
     * declared or inherited), each class visited once per feature it has ([visited]).
     */
    private fun buildAll(bmmClass: BmmClass, feature: BmmFeature, visited: MutableSet<Pair<BmmClass, BmmFeature>>) {
        if (!visited.add(bmmClass to feature))
            return
        bmmClass.immediateDescendants.forEach { descendant ->
            val own = descendant.features[featureName]
            when {
                own != null && own !== feature -> {
                    // the target of an edge is a vertex too (SimpleGraph.addEdge adds only its source)
                    addVertex(own)
                    if (neighbors(feature).none { it -> it === own })
                        addEdge(feature, own)
                    buildAll(descendant, own, visited)
                }
                else -> buildAll(descendant, feature, visited)
            }
        }
    }

    /** True if the feature is redefined in any descendant of [rootClass]. */
    val isRedefined: Boolean
        get() = neighbors(rootFeature).isNotEmpty()

    /** All the redefinitions of [rootFeature] below [rootClass] (the vertices but the root). */
    val redefinitions: Set<BmmFeature>
        get() = vertices() - rootFeature

    /**
     * The lineage depth first from [rootFeature], each feature with its depth (0 for the root)
     * and the feature it redefines (null for the root); a feature with more than one parent
     * appears once, under the first. Redefinitions in the order of the descendants.
     */
    fun depthFirst(): List<BmmFeatureRedefinition> {
        val result = mutableListOf<BmmFeatureRedefinition>()
        val seen = mutableSetOf<BmmFeature>()
        fun visit(feature: BmmFeature, parent: BmmFeature?, depth: Int) {
            if (!seen.add(feature))
                return
            result.add(BmmFeatureRedefinition(feature, parent, depth))
            neighbors(feature).forEach { it -> visit(it, feature, depth + 1) }
        }
        visit(rootFeature, null, 0)
        return result
    }
}

/**
 * A [feature] of a redefinition lineage (see [BmmFeatureGraph.depthFirst]), at [depth] below its
 * root, redefining [redefines] (null for the root).
 */
data class BmmFeatureRedefinition(val feature: BmmFeature, val redefines: BmmFeature?, val depth: Int)
