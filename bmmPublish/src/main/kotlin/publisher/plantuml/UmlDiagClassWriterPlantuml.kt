package org.splashform.publisher.plantuml

import org.splashform.bmmModel.definitions.BasicDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmRoutine
import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumeration
import org.splashform.bmmModel.metaModel.metaClass.BmmFeatureGroup
import org.splashform.bmmModel.metaModel.type.BmmContainerType
import org.splashform.bmmModel.metaModel.type.BmmGenericType
import org.splashform.bmmModel.metaModel.type.BmmModelType
import org.splashform.bmmModel.metaModel.type.BmmParameterType
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.publisher.writer.BmmClassWriter
import org.splashform.splash.SplashComponentType

/**
 * Writer of a class as PlantUML, for a class diagram of its package: its box (features, enumeration
 * values), its inheritance, and its associations. The classes of other packages it refers to (its
 * ancestors, the targets of its associations) are added to [citedClasses], for the diagram to show
 * them in short form; each class box links to [classLink] of its class, if any. An enumeration
 * inherits only from the generic type of its values (`Enumeration<String>`), added to
 * [citedGenericTypes]; not from its base type (`String`).
 */
class UmlDiagClassWriterPlantuml(
    classLink: (BmmClass) -> String? = { _ -> null },
    citedClasses: MutableSet<BmmClass> = mutableSetOf(),
    citedGenericTypes: MutableMap<String, BmmGenericType> = mutableMapOf()
): BmmClassWriter() {

    companion object {
        /** The name of the box of the generic type [type] in a diagram, e.g. `Enumeration_String` for `Enumeration<String>`. */
        fun genericTypeAlias(type: BmmGenericType): String = type.typeName.replace(Regex("[^A-Za-z0-9_]+"), "_").trimEnd('_')
    }

    val classLink: (BmmClass) -> String? = classLink

    /** The classes of other packages referred to by the classes written, in short form in the diagram. */
    val citedClasses: MutableSet<BmmClass> = citedClasses

    /** The generic types inherited by the enumerations written (`Enumeration<String>`), by their names in the diagram ([genericTypeAlias]). */
    val citedGenericTypes: MutableMap<String, BmmGenericType> = citedGenericTypes

    /**
     * The inheritance of the class written, (class name, ancestor name) for each ancestor shown: the
     * diagram writes those of all its classes first, parents before children, for inheritance to run
     * down the page.
     */
    var inheritanceLinks: List<Pair<String, String>> = listOf()
        private set

    /** The box of the class written (with its features), without its relations. */
    var classBoxDoc: String = ""
        private set

    /** The associations of the class written. */
    val associationsDoc: String get() = relationsDoc

    // Will be performed on all meta-class types
    override fun enterBmmClass(element: BmmClass) {
        bmmClass = element

        classStartDoc = PlantumlClassTemplate.makeClassStart(
            element.isAbstract,
            element.metaTypeName,
            element.type.typeSignature,
            classLink(element))

        if (element is BmmEnumeration) {
            enumerationInheritance(element)
            return
        }

        // class inheritance row(s)
        val ancList: List<BmmModelType> = element.inheritanceParents.values
            .toList()
            .filter{it -> outputInheritanceAncestor(it)}


        inheritanceLinks = if (outputInheritance(element)) ancList.map { it -> bmmClass.name to it.typeBaseName } else listOf()
        if (outputInheritance (element)) {
            inheritanceDoc = PlantumlClassTemplate.makeClassInheritanceBlock(
                bmmClass.name,
                ancList.map {it -> it.typeBaseName})
        }

        // If the target class is not in the same package,
        // we need to output an empty class decl for it, so that the abstract status
        // shows up correctly.
        ancList.forEach { anc -> cite(anc.definingClass, true) }

    }

    /**
     * The inheritance of [element]: only from the generic type of its values (`Enumeration<String>`),
     * if the model has one; its base type (`String`), also a parent, is that type's parameter.
     */
    private fun enumerationInheritance(element: BmmEnumeration) {
        val parents = element.inheritanceParents.values.filterIsInstance<BmmGenericType>()
        parents.forEach { it -> citedGenericTypes[genericTypeAlias(it)] = it }
        inheritanceLinks = parents.map { it -> element.name to genericTypeAlias(it) }
        inheritanceDoc = if (parents.isEmpty()) "" else PlantumlClassTemplate.makeClassInheritanceBlock(element.name, parents.map { it -> genericTypeAlias(it) })
    }

    // Called after enterBmmClass, before enterBmmFeatureGroup
    override fun enterBmmEnumeration(element: BmmEnumeration) {
        val enumDocSb: StringBuilder = StringBuilder()
        enumDocSb.append(PlantumlClassTemplate.makeFeatureGroup(BmmSyntaxDefinitions.BMM_ENUM_VALUES_GROUP))
        element.values.forEach { it ->
            enumDocSb.append(PlantumlClassTemplate.makeEnumValue(it.name, element.primitiveValue(it)?.valueLiteral ?: ""))
        }
        featureGroupsDoc[BmmSyntaxDefinitions.BMM_ENUM_VALUES_GROUP] = enumDocSb.toString()
    }

    override fun exitBmmClass(element: BmmClass) {
        val sb: StringBuilder = StringBuilder()

        sb.append (PlantumlClassTemplate.makeClassPreamble())
        sb.append (classStartDoc)
        featureGroupsDoc.forEach { fgName, fgDoc ->
            sb.append (fgDoc)
        }

        // FIXME: invariants

        sb.append(PlantumlClassTemplate.makeClassEnd())
        classBoxDoc = sb.toString()

        // in PlantUML, inheritance is a relationship between classes, so
        // we add after the class def
        sb.append(inheritanceDoc)

        // same with associations
        sb.append(relationsDoc)

        textDoc = sb.toString()
    }

    private var currentFgName: String = ""

    override fun enterBmmFeatureGroup(element: BmmFeatureGroup) {
        currentFgName = element.name
        featureGroupsDoc[currentFgName] = PlantumlClassTemplate.makeFeatureGroup(currentFgName)
    }

    override fun enterBmmFeature(element: BmmFeature) {
        // feature documentation block comment
        val featureDocSb: StringBuilder = StringBuilder(featureGroupsDoc[currentFgName])
        val relsDocSb: StringBuilder = StringBuilder(relationsDoc)

        when {
            element is BmmRoutine -> {
                // TODO: see if there are aliases

                // TODO: output pre- and post-conditions

                // we only output one parameter per function in UML
                var funcSig = element.signatureString
                if (element.parameters.size > 1) {
                    funcSig = funcSig.replaceRange (
                        funcSig.indexOfFirst {it == ','} + 1,
                        funcSig.indexOfLast {it == ')'},
                        " ...")
                }
                featureDocSb.append(PlantumlClassTemplate.makeFunction(funcSig))
            }
            isUmlAttributeType (element.bmmType) -> {
                featureDocSb.append(PlantumlClassTemplate.makeProperty(element.signatureString))
            }
            isUmlUnitaryRelationType (element.bmmType) && element.override == null -> {
                val targBmmType = (element.bmmType as BmmModelType)
                cite(targBmmType.definingClass)
                relsDocSb.append(
                    PlantumlClassTemplate.makePropertyRelationSingle(
                        bmmClass.name,
                        element.name,
                        element.objectMultiplicity.toString(),
                        targBmmType.typeBaseName)
                )
            }
            isUmlContainerRelationType (element.bmmType) && element.override == null -> {
                val targBmmType = (element.bmmType as BmmContainerType).itemType
                (targBmmType as? BmmModelType)?.let { it -> cite(it.definingClass) }

                relsDocSb.append(
                    PlantumlClassTemplate.makePropertyRelationMultiple(bmmClass.name,
                        element.name, targBmmType.typeBaseName)
                )
            }
        }

        featureGroupsDoc[currentFgName] = featureDocSb.toString()
        relationsDoc = relsDocSb.toString()
    }

    /**
     * ----------------- UML publishing rules -------------------
     */

    /**
     * Treat as a UML attribute, i.e. inside the class box, for various reasons.
     */
    private fun isUmlAttributeType (bmmType: BmmType): Boolean {
        return bmmType.isBuiltin
            || bmmType is BmmParameterType
            || bmmType is BmmContainerType && isUmlAttributeType(bmmType.itemType)
            || bmmType is BmmModelType &&
                SplashComponentType.isRepresentationComponent(bmmType.definingClass.component) &&
                !bmmClass.bmmPackage.hasClass(bmmType.definingClass.name) &&
                bmmType.definingClass !is BmmEnumeration
    }

    private fun isUmlUnitaryRelationType (bmmType: BmmType): Boolean {
        return bmmType is BmmModelType
    }

    private fun isUmlContainerRelationType (bmmType: BmmType): Boolean {
        return bmmType is BmmContainerType
    }

    /**
     * Output inheritance (of the classes other than enumerations: see [enumerationInheritance]).
     */
    private fun outputInheritance (element: BmmClass): Boolean {
        return element.hasAncestors()
    }

    /**
     * Rule for determining if an inheritance ancestor should be output; the basic rule here
     * just omits the Any class.
     */
    private fun outputInheritanceAncestor (bmmType: BmmModelType): Boolean {
        return bmmType.typeName != BasicDefinitions.ANY_TYPE_NAME
    }

    /**
     * For the class being processed (bmmClass), is the class aClass from outside its package, i.e.
     * 'cited' from an external package?
     */
    private fun isUmlCitedClass (aClass: BmmClass): Boolean {
        return !bmmClass.bmmPackage.hasClass(aClass.name) && !aClass.isBuiltin
    }

    /**
     * Add [aClass] to the [citedClasses] if it is from another package (see [isUmlCitedClass]); if
     * [isAncestor], even if built-in: the inheritance is drawn to it.
     */
    private fun cite (aClass: BmmClass, isAncestor: Boolean = false) {
        if (isUmlCitedClass(aClass) || isAncestor && !bmmClass.bmmPackage.hasClass(aClass.name))
            citedClasses.add(aClass)
    }


}