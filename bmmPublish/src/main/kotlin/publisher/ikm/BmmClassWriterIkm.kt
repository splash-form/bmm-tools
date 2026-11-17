package org.splashform.app.publisher.ikm

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumeration
import org.splashform.bmmModel.metaModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaModel.type.BmmParameterType
import org.splashform.bmmModel.metaModel.type.BmmUnitaryType
import org.splashform.publisher.writer.BmmClassWriter
import kotlin.String
import kotlin.collections.set

/**
 * Write out IKM RDF XML.
 */
class BmmClassWriterIkm(modelName: String, modelRelease: String) : BmmClassWriter() {

    val modelName: String = modelName
    val modelRelease: String = modelRelease

    // Will be performed on all meta-class types
    override fun enterBmmClass(element: BmmClass) {
        val classDocSb: StringBuilder = StringBuilder()
        val featureDocSb = StringBuilder()

        // Output the main part of the class individual
        classDocSb.append(IkmClassTemplate.makeClassStart(modelName, modelRelease, element.name))

        element.properties().forEach { (name, prop) ->
            // Then add the property reference to the class individual,
            classDocSb.append(IkmClassTemplate.makeclassAttrRef(modelName, modelRelease, element.name, name))

            // plus create the property individual; its value type is the class of its (unitary)
            // type, or for a generic parameter, of the type it conforms to (Any if unconstrained)
            featureDocSb.append(IkmClassTemplate.makeProperty(modelName, modelRelease, element.name, name, valueTypeName(element, prop.bmmType.unitaryType)))
        }

        if (element is BmmEnumeration) {
            // ignore for now
        } else {
            if (element.hasAncestors())
                // output inheritance relations, to the classes of the parent types (e.g. VERSIONED_OBJECT, not VERSIONED_OBJECT<COMPOSITION>)
                classDocSb.append(IkmClassTemplate.makeClassInheritanceBlock(modelName, modelRelease,
                    element.inheritanceParents.values.map { it -> it.typeBaseName }.distinct()))
        }

        classStartDoc = classDocSb.toString()
        classEndDoc = IkmClassTemplate.makeClassEnd()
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

    /**
     * Name of the class of [type], the unitary type of a property of [element]; for a generic
     * parameter of [element], of the type it conforms to as declared by [element] (Any if
     * unconstrained), since that of the property itself has no constraint.
     */
    private fun valueTypeName(element: BmmClass, type: BmmUnitaryType): String =
        when (type) {
            is BmmParameterType -> ((element as? BmmGenericClass)?.genericParameters?.get(type.name) ?: type).effectiveType.typeBaseName
            else -> type.typeBaseName
        }

    companion object {
        val FG_NAME_ALL = "all"
    }

}