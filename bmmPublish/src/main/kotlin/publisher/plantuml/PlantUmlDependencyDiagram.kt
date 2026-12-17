package org.splashform.publisher.plantuml

import org.splashform.bmmModel.definitions.BasicDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.metaModel.model.BmmPackage
import org.splashform.bmmModel.metaModel.model.BmmPackageContainer
import org.splashform.splash.SplashComponentType

/**
 * Generator of the UML package dependency diagram of a BMM model, or of a package with packages
 * below it, in PlantUML: the packages in its scope as boxes, nested as in the model, and an arrow
 * from a package to each package its classes depend on, labelled with the number of those
 * dependencies: `is_a`, a class inheriting from a class of the other package (but `Any`), and
 * `use`, a feature of a class typed by a class of the other package (anywhere in its type, e.g.
 * `List<X>`). The dependencies of a package are those of its own classes, not of those below it.
 * Built-in classes are left out, and the classes of representation components (e.g. data types)
 * outside the scope, as in the class diagrams (where they are attributes). The packages outside
 * the scope depended on are shown pale, by their paths.
 *
 * The packages deeper than [maxDepth] below the scope (its top packages being at depth 1;
 * [DEFAULT_MAX_DEPTH] by default) are folded into their ancestor at [maxDepth], with their
 * dependencies; if null, all are shown.
 */
class PlantUmlDependencyDiagram(maxDepth: Int? = DEFAULT_MAX_DEPTH) {

    companion object {
        /** The depth of the packages shown by default: the scope's top packages and those just below them. */
        const val DEFAULT_MAX_DEPTH: Int = 2

        /** The settings of the diagrams, at the start of their text. */
        const val SKIN_PARAMS: String = "skinparam packageStyle folder\n\n"

        /** Colour of the packages outside the scope. */
        const val CITED_COLOUR: String = "#FDFDFD"

        /** Name of a package in the diagram: from its path, e.g. `pkg_ehr_composition` for `ehr.composition`. */
        fun alias(path: String): String = "pkg_" + path.replace(Regex("[^A-Za-z0-9]"), "_")

        /** True if [scope] has a dependency diagram: it has packages below it (a model, at least one). */
        fun hasDiagram(scope: BmmPackageContainer): Boolean =
            when (scope) {
                is BmmModel -> scope.packages.isNotEmpty()
                else -> scope.packages.values.any { it -> !it.isEmpty }
            }
    }

    init {
        require(maxDepth == null || maxDepth > 0) { "maxDepth must be positive: $maxDepth" }
    }

    val maxDepth: Int? = maxDepth

    /** The dependency diagram of [scope], a package of [model] or [model] itself, as a PlantUML document. */
    fun document(model: BmmModel, scope: BmmPackageContainer = model): String =
        PlantUmlPackageDiagram.START + text(model, scope) + PlantUmlPackageDiagram.END

    /** The dependency diagram of [scope]: the text of a PlantUML document, without `@startuml` and `@enduml`. */
    fun text(model: BmmModel, scope: BmmPackageContainer = model): String {
        val scopePackages = linkedSetOf<BmmPackage>()
        scope.doRecursivePackages { it -> scopePackages.add(it) }
        val top = topPackages(scope)

        // dependencies between the packages shown, as (from, to) -> (is_a, use)
        val dependencies = sortedMapOf<Pair<String, String>, IntArray>(compareBy<Pair<String, String>> { it -> it.first }.thenBy { it -> it.second })
        val cited = sortedSetOf<String>()
        scopePackages.forEach { pkg ->
            val from = shownPath(pkg, scope)
            pkg.classes.forEach { cl ->
                cl.inheritanceParents.values
                    .filter { it -> it.typeBaseName != BasicDefinitions.ANY_TYPE_NAME }
                    .forEach { it -> depend(from, it.definingClass, scope, scopePackages, dependencies, cited, 0) }
                cl.features.values.forEach { feature ->
                    feature.bmmType.flattenedTypeList.distinct().mapNotNull { it -> classOf(model, it) }
                        .forEach { it -> depend(from, it, scope, scopePackages, dependencies, cited, 1) }
                }
            }
        }

        val sb = StringBuilder(SKIN_PARAMS)
        top.forEach { it -> appendPackage(it, 1, "", sb) }
        cited.forEach { it -> sb.append("package \"$it\" as ${alias(it)} $CITED_COLOUR {\n}\n") }
        sb.append("\n")
        dependencies.forEach { (fromTo, counts) ->
            val label = listOfNotNull(
                counts[0].takeIf { it > 0 }?.let { it -> "$it is_a" },
                counts[1].takeIf { it > 0 }?.let { it -> "$it use" }
            ).joinToString(", ")
            sb.append("${alias(fromTo.first)} ..> ${alias(fromTo.second)} : $label\n")
        }
        return sb.toString()
    }

    // ---- Implementation ----

    /** The packages at the top of [scope]: those of a model, or the package itself. */
    private fun topPackages(scope: BmmPackageContainer): List<BmmPackage> =
        when (scope) {
            is BmmPackage -> listOf(scope)
            else -> scope.packages.values.toList()
        }

    /** Depth of [pkg] in [scope]: 1 for its top packages. */
    private fun depth(pkg: BmmPackage, scope: BmmPackageContainer): Int {
        var depth = 1
        var csr = pkg
        while (csr !== scope) {
            csr = csr.parent ?: break
            depth++
        }
        return depth
    }

    /** The path of the package shown for [pkg] of [scope]: its own, or that of its ancestor at [maxDepth]. */
    private fun shownPath(pkg: BmmPackage, scope: BmmPackageContainer): String {
        var csr = pkg
        val limit = maxDepth ?: return pkg.path
        var depth = depth(pkg, scope)
        while (depth > limit) {
            csr = csr.parent ?: break
            depth--
        }
        return csr.path
    }

    /** The class named by [typeName] in [model], if any (not a generic parameter, e.g. `T`). */
    private fun classOf(model: BmmModel, typeName: String): BmmClass? =
        if (model.hasClassDefinition(typeName)) runCatching { model.classDefinition(typeName) }.getOrNull() else null

    /** Record a dependency of the package shown at [from] on [target], of [kind] (0: is_a, 1: use). */
    private fun depend(
        from: String, target: BmmClass, scope: BmmPackageContainer, scopePackages: Set<BmmPackage>,
        dependencies: MutableMap<Pair<String, String>, IntArray>, cited: MutableSet<String>, kind: Int
    ) {
        if (target.isBuiltin)
            return
        val targetPackage = target.bmmPackage
        val isInScope = targetPackage in scopePackages
        if (!isInScope && SplashComponentType.isRepresentationComponent(target.component))
            return
        val to = if (isInScope) shownPath(targetPackage, scope) else targetPackage.path
        if (to == from)
            return
        if (!isInScope)
            cited.add(to)
        dependencies.getOrPut(Pair(from, to)) { IntArray(2) }[kind]++
    }

    /** Append [pkg] (at [depth] in the scope) and the packages below it, down to [maxDepth], nested. */
    private fun appendPackage(pkg: BmmPackage, depth: Int, indent: String, sb: StringBuilder) {
        sb.append("${indent}package \"${pkg.name}\" as ${alias(pkg.path)} {\n")
        if (maxDepth == null || depth < maxDepth)
            pkg.packages.values.sortedBy { it -> it.name }.forEach { it -> appendPackage(it, depth + 1, "$indent  ", sb) }
        sb.append("$indent}\n")
    }
}
