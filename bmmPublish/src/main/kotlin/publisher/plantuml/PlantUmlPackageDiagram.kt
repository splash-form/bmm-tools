package org.splashform.publisher.plantuml

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.model.BmmPackage
import org.splashform.bmmModel.util.BmmInheritanceGraph
import org.splashform.bmmModel.visitor.BmmClassIterator
import org.splashform.grammarUtils.Logger

/**
 * Generator of the UML class diagram of a BMM package, in PlantUML: the classes of the package in
 * full (see [UmlDiagClassWriterPlantuml]); the classes of other packages they refer to (ancestors,
 * targets of associations), "cited", in short form (package and name, pale), with the inheritance
 * paths between them; and a box for each leaf package below. Each class box links to
 * [classLink] of its class, if any (e.g. its page in a published site).
 *
 * Holds no state between diagrams: one generator can make the diagrams of any packages, but not of
 * two at once.
 */
class PlantUmlPackageDiagram(classLink: (BmmClass) -> String? = { _ -> null }) {

    companion object {
        /** The settings of the diagrams, at the start of their text. */
        const val SKIN_PARAMS: String = "skinparam groupInheritance 2\nskinparam citedClassColor #FDFDFD\n\n"

        /** Start of a PlantUML document. */
        const val START: String = "@startuml\n"

        /** End of a PlantUML document. */
        const val END: String = "@enduml\n"
    }

    val classLink: (BmmClass) -> String? = classLink

    /** The diagram of [pkg] as a PlantUML document, from `@startuml` to `@enduml`. */
    fun document(pkg: BmmPackage): String = START + text(pkg) + END

    /** The diagram of [pkg]: the text of a PlantUML document, without `@startuml` and `@enduml`. */
    fun text(pkg: BmmPackage): String {
        val classesSb = StringBuilder()
        // the inheritance between cited classes goes first, to improve the PlantUML layout
        val inheritanceSb = StringBuilder()
        val citedClasses = linkedSetOf<BmmClass>()
        val writer = UmlDiagClassWriterPlantuml(classLink, citedClasses)

        pkg.classes.forEach { cl ->
            BmmClassIterator(writer).iterate(cl)
            classesSb.append(writer.textDoc)
        }
        citedClasses.forEach { cl -> classesSb.append(citedClass(cl)) }
        appendCitedInheritance(pkg, citedClasses, inheritanceSb)

        // the packages below, by their leaf packages: PlantUML makes the nesting of their paths
        pkg.leafPackages().forEach { (pkgPath, _) ->
            classesSb.append(PlantumlPackagesTemplate.makePackage(pkgPath))
        }
        return "$SKIN_PARAMS$inheritanceSb$classesSb"
    }

    /**
     * [cl] in short form, as a cited class: its package and signature as label, and its name as
     * alias, as the relations refer to it (not its signature, e.g. `VERSION<T:LOCATABLE>`).
     */
    private fun citedClass(cl: BmmClass): String =
        PlantumlClassTemplate.makeEmptyClass(cl.packagePath, cl.isAbstract, cl.metaTypeName, cl.name, classLink(cl), cl.type.typeSignature)

    /**
     * Append to [sb] the inheritance paths between the [citedClasses] (from one to an ancestor of
     * it also cited), with the classes on them, cited too (but for those cited already, and those
     * of [pkg], shown in full).
     */
    private fun appendCitedInheritance(pkg: BmmPackage, citedClasses: Set<BmmClass>, sb: StringBuilder) {
        val ancGraphs: MutableMap<String, BmmInheritanceGraph> = mutableMapOf()
        citedClasses.forEach { cl ->
            Logger.debug { "Build inheritance graph for  ${cl.name} class" }
            ancGraphs[cl.name] = cl.ancestorsGraph()
        }
        val candInhLinks: MutableSet<Pair<BmmClass, BmmClass>> = linkedSetOf()
        val candInhClasses: MutableSet<BmmClass> = linkedSetOf()
        citedClasses.forEach { cl ->
            Logger.debug { "  Do inheritance check for  ${cl.name} in ancestors of ..." }
            ancGraphs.forEach { (ancName, ancGraph) ->
                // if the ancestors of class ancName include cl, add the inheritance path between them
                Logger.debug { "    class $ancName " }
                if (ancName != cl.name && ancGraph.hasVertex(cl)) {
                    val inhPath: List<BmmClass> = ancGraph.pathBetween(ancGraph.rootClass, cl)
                    Logger.debug { "      inheritance chain ${inhPath.joinToString(separator = " -> ") { it -> it.name }} " }
                    inhPath.forEachIndexed { idx, inhClass ->
                        // hop through the list generating pairs of inheritance links
                        if (idx < inhPath.lastIndex) {
                            candInhLinks.add(Pair(inhClass, inhPath[idx + 1]))
                            // the classes between the first and the last, which are cited already
                            if (idx > 0)
                                candInhClasses.add(inhClass)
                        }
                    }
                }
            }
        }
        candInhClasses.filter { it -> it !in citedClasses && !pkg.hasClass(it.name) }.forEach { cl -> sb.append(citedClass(cl)) }
        candInhLinks.forEach { (inhClass, inhTarget) ->
            sb.append(PlantumlClassTemplate.makeClassInheritanceItem(inhTarget.name, inhClass.name))
        }
    }
}
