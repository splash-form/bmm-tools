package org.splashform.app.publisher.ikm

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.feature.BmmConstant
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.feature.BmmRoutine
import org.splashform.bmmModel.metaModel.feature.BmmTaggedExpression
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumeration
import org.splashform.bmmModel.metaModel.metaClass.BmmFeatureGroup
import org.splashform.publisher.BmmClassWriter
import org.splashform.publisher.adoc.AdocClassTemplate
import kotlin.collections.set

/**
 * Write out IKM RDF XML.
 */
class BmmClassWriterIkm(modelId: String, modelVersion: String) : BmmClassWriter() {

    val modelId: String = modelId
    val modelVersion: String = modelVersion

    val classTpl = IkmClassTemplate()

    // Will be performed on all meta-class types
    override fun enterBmmClass(element: BmmClass) {
        val classDocSb: StringBuilder = StringBuilder()
        val featureDocSb = StringBuilder()

        // Output the main part of the class individual
        classDocSb.append(classTpl.makeClassStart(modelId, modelVersion, element.name))

        element.properties().forEach { (name, prop) ->
            // Then add the ref to the property individual, to the class individual,
            classDocSb.append(classTpl.makeclassAttrRef(modelId, modelVersion, element.name, name))

            // plus create the property individual.
            featureDocSb.append(classTpl.makeProperty(modelId, modelVersion, element.name, name))
        }

        if (element is BmmEnumeration) {
            // ignore for now
        } else {
            if (element.hasAncestors()) {
                // output inheritance relations
            }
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