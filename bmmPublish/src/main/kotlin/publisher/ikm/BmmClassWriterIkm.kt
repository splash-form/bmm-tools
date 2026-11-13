package org.splashform.app.publisher.ikm

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumeration
import org.splashform.publisher.BmmClassWriter
import kotlin.String
import kotlin.collections.set

/**
 * Write out IKM RDF XML.
 */
class BmmClassWriterIkm(modelId: String, modelRelease: String) : BmmClassWriter() {

    val modelId: String = modelId
    val modelRelease: String = modelRelease

    val classTpl = IkmClassTemplate()

    // Will be performed on all meta-class types
    override fun enterBmmClass(element: BmmClass) {
        val classDocSb: StringBuilder = StringBuilder()
        val featureDocSb = StringBuilder()

        // Output the main part of the class individual
        classDocSb.append(classTpl.makeClassStart(modelId, modelRelease, element.name))

        element.properties().forEach { (name, prop) ->
            // Then add the property reference to the class individual,
            classDocSb.append(classTpl.makeclassAttrRef(modelId, modelRelease, element.name, name))

            // plus create the property individual.
            featureDocSb.append(classTpl.makeProperty(modelId, modelRelease, element.name, name, prop.bmmType.unitaryType.typeBaseName))
        }

        if (element is BmmEnumeration) {
            // ignore for now
        } else {
            if (element.hasAncestors())
                // output inheritance relations
                classDocSb.append(classTpl.makeClassInheritanceBlock(modelId, modelRelease, element.inheritanceParents.keys.toList()))
        }

        classStartDoc = classDocSb.toString()
        classEndDoc = classTpl.makeClassEnd()
        featureGroupsDoc[FG_NAME_ALL] = featureDocSb.toString()
    }

    //
    // Called after enterBmmClass, before enterBmmFeatureGroup
    //
    override fun enterBmmEnumeration(element: BmmEnumeration) {
        val enumDocSb: StringBuilder = StringBuilder()
    }

    override fun exitBmmClass(element: BmmClass) {
        val sb: StringBuilder = StringBuilder()

        sb.append(classStartDoc)
        sb.append(classEndDoc)

        sb.append(featureGroupsDoc[FG_NAME_ALL])

        textDoc = sb.toString()
    }

    companion object {
        val FG_NAME_ALL = "all"
    }

}