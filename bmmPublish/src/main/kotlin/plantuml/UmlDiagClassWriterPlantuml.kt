package plantuml

import bmmModel.BasicDefinitions
import bmmModel.definitions.BmmDefinitions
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

    val classTpl: PlantumlClassTemplate = PlantumlClassTemplate()

    // Will be performed on all meta-class types
    override fun enterBmmClass(element: BmmClass) {
        className = element.name

        classStartDoc = classTpl.makeClassStart(
            element.isAbstract,
            element.metaTypeName,
            element.name)

        // class inheritance row
        if (element.hasAncestors()) {
            inheritanceDoc = classTpl.makeClassInheritanceBlock(
                className,
                element.ancestors.values
                    .toList()
                    .filter{it -> !it.typeName.equals(BasicDefinitions.ANY_TYPE_NAME, ignoreCase = true)}
                    .map {it -> it.typeBaseName})
        }
    }

    // Called after enterBmmClass, before enterBmmFeatureGroup
    override fun enterBmmEnumeration(element: BmmEnumeration) {
        val enumDocSb: StringBuilder = StringBuilder()
        enumDocSb.append(classTpl.makeFeatureGroup("values"))
        element.itemNames.forEachIndexed { index, name ->
            enumDocSb.append(classTpl.makeEnumValue(name, element.itemValues[index].valueLiteral))
        }
        featureGroupsDoc["values"] = enumDocSb.toString()
    }

    override fun exitBmmClass(element: BmmClass) {
        val sb: StringBuilder = StringBuilder()

        sb.append (classTpl.makeClassPreamble())
        sb.append (classStartDoc)
        featureGroupsDoc.forEach { fgName, fgDoc ->
            sb.append (fgDoc)
        }

        // FIXME: invariants

        sb.append(classTpl.makeClassEnd())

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
        featureGroupsDoc[currentFgName] = classTpl.makeFeatureGroup(currentFgName)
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

                featureDocSb.append(classTpl.makeFunction(element.signatureString))
            }
            element.bmmType.isBuiltin || element.bmmType is BmmParameterType -> {
                featureDocSb.append(classTpl.makeProperty(element.signatureString))
            }
            element.bmmType is BmmModelType -> {
                relsDocSb.append(
                    classTpl.makePropertyRelationSingle(className,
                        element.name,
                        (element.bmmType as BmmModelType).typeBaseName
                    )
                )
            }
            element.bmmType is BmmContainerType -> {
                relsDocSb.append(
                    classTpl.makePropertyRelationMultiple(className,
                        element.name,
                        (element.bmmType as BmmContainerType).itemType.typeBaseName
                    )
                )
            }
        }

        featureGroupsDoc[currentFgName] = featureDocSb.toString()
        relationsDoc = relsDocSb.toString()
    }
}