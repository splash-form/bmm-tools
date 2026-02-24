package bmmModel.util

import bmmModel.BasicDefinitions
import bmmModel.metaClass.BmmClass
import org.splashform.utils.dataStructures.SimpleGraph

/**
 * Graph of inheritance relationships between classes. Excludes Any class.
 */
class BmmInheritanceGraph (rootClass: BmmClass): SimpleGraph<BmmClass>() {

    /**
     * Root class of the inheritance graph; no included in the actual graph,
     * in order to prevent matching the origin class in calls like hasAncestor()
     */
    val rootClass: BmmClass = rootClass

    init {
        addVertex(rootClass)
        buildAll(rootClass)
    }

    private fun buildAll(child: BmmClass) {
        child.inheritanceParents.forEach { (_, ancType) ->
            // 'Any' might be passed; if so we ignore it
            if (!child.name.equals(BasicDefinitions.ANY_TYPE_NAME, true)) {
                addEdge(child, ancType.definingClass)
                buildAll(ancType.definingClass)
            }
        }
    }

    fun hasAncestor(className: String): Boolean {
        when {
            className == rootClass.name -> return false
            className.equals(BasicDefinitions.ANY_TYPE_NAME, true) -> return true
            else -> return allAncestorNames.any { it -> it == className }
        }
    }

    fun hasImmediateAncestor(className: String): Boolean {
        return if (className == rootClass.name)
            false
        else
            neighbors(rootClass).map {it -> it.name}.contains(className)
    }

    /**
     * All ancestors (i.e. excluding the root class).
     */
    val allAncestors: Set<BmmClass>
        get() {
            val result: MutableSet<BmmClass> = vertices().toMutableSet()
            result.remove(rootClass)
            return result
        }

    val allAncestorNames: Set<String>
        get() {
            return allAncestors.map { it -> it.name }.toSet()
        }
}