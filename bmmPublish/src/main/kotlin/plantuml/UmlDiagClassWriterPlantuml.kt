package plantuml

import bmmModel.BasicDefinitions
import bmmModel.metaClass.BmmClass
import bmmModel.feature.BmmFeature
import bmmModel.feature.BmmFunction
import bmmModel.metaClass.BmmEnumeration
import bmmModel.metaClass.BmmFeatureGroup
import bmmModel.type.BmmContainerType
import bmmModel.type.BmmGenericType
import bmmModel.type.BmmModelType
import bmmModel.type.BmmParameterType
import org.splashform.app.BmmClassWriter

class UmlDiagClassWriterPlantuml: BmmClassWriter() {

    // Will be performed on all meta-class types
    override fun enterBmmClass(element: BmmClass) {
        bmmClass = element

        classStartDoc = PlantumlClassTemplate.makeClassStart(
            element.isAbstract,
            element.metaTypeName,
            element.name)

        // class inheritance row(s)
        val ancList: List<BmmModelType> = element.ancestors.values
            .toList()
            .filter{it -> outputInheritanceAncestor(it)}


        if (outputInheritance (element)) {
            inheritanceDoc = PlantumlClassTemplate.makeClassInheritanceBlock(
                bmmClass.name,
                ancList.map {it -> it.typeBaseName})
        }

        // If the target class is not in the same package,
        // we need to output an empty class decl for it, so that the abstract status
        // shows up correctly.
        ancList.forEach { anc ->
            if (isUmlCitedClass(anc.definingClass))
                UmlDiagPackageContext.addExtraClass(anc.definingClass)
        }

    }

    // Called after enterBmmClass, before enterBmmFeatureGroup
    override fun enterBmmEnumeration(element: BmmEnumeration) {
        val enumDocSb: StringBuilder = StringBuilder()
        enumDocSb.append(PlantumlClassTemplate.makeFeatureGroup("values"))
        element.itemNames.forEachIndexed { index, name ->
            enumDocSb.append(PlantumlClassTemplate.makeEnumValue(name, element.itemValues[index].valueLiteral))
        }
        featureGroupsDoc["values"] = enumDocSb.toString()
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


        val featureTypeGenerics = mutableListOf<String>()
        if (element.bmmType is BmmGenericType)
            featureTypeGenerics.addAll ((element.bmmType as BmmGenericType).genericParameters
                .map {it -> it.typeName}
                .toList())

        when {
            element is BmmFunction -> {
                // TODO: see if there are aliases

                // TODO: output pre- and post-conditions

                featureDocSb.append(PlantumlClassTemplate.makeFunction(element.signatureString))
            }
            isUmlAttribute (element) -> {
                featureDocSb.append(PlantumlClassTemplate.makeProperty(element.signatureString))
            }
            isUmlUnitaryRelation (element) -> {
                val targBmmType = (element.bmmType as BmmModelType)
                relsDocSb.append(
                    PlantumlClassTemplate.makePropertyRelationSingle(bmmClass.name,
                        element.name, targBmmType.typeBaseName)
                )

                // If the target class is not in the same package,
                // we need to output an empty class decl for it, so that the abstract status
                // shows up correctly.
                if (isUmlCitedClass(targBmmType.definingClass))
                    UmlDiagPackageContext.addExtraClass(targBmmType.definingClass)
            }
            isUmlContainerRelation (element) -> {
                val targBmmType = (element.bmmType as BmmContainerType).itemType

                relsDocSb.append(
                    PlantumlClassTemplate.makePropertyRelationMultiple(bmmClass.name, element.name, targBmmType.typeBaseName)
                )

                // If the target class is not in the same package,
                // we need to output an empty class decl for it, so that the abstract status
                // shows up correctly.
                if (targBmmType is BmmModelType && isUmlCitedClass(targBmmType.definingClass))
                    UmlDiagPackageContext.addExtraClass(targBmmType.definingClass)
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
    private fun isUmlAttribute (element: BmmFeature): Boolean {
        return element.bmmType.isBuiltin
                || element.bmmType is BmmParameterType
                || element.bmmType is BmmModelType &&
                   !bmmClass.bmmPackage.hasClass((element.bmmType as BmmModelType).definingClass.name)
    }

    private fun isUmlUnitaryRelation (element: BmmFeature): Boolean {
        return element.bmmType is BmmModelType
    }

    private fun isUmlContainerRelation (element: BmmFeature): Boolean {
        return element.bmmType is BmmContainerType
    }

    /**
     * Output inheritance except for Enum types.
     */
    private fun outputInheritance (element: BmmClass): Boolean {
        return element.hasAncestors() && element !is BmmEnumeration
    }

    private fun outputInheritanceAncestor (bmmType: BmmModelType): Boolean {
        return !bmmType.typeName.equals(BasicDefinitions.ANY_TYPE_NAME, ignoreCase = true)
    }

    private fun isUmlCitedClass (aClass: BmmClass): Boolean {
        return !bmmClass.bmmPackage.hasClass(aClass.name) && !aClass.isBuiltin
    }
}