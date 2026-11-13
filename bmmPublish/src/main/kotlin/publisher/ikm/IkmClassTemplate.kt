package org.splashform.app.publisher.ikm

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.publisher.adoc.AsciidocFormatter

/**
 * A simple RDF template for a single class or enumeration in the IKM meta-model.
 */
open class IkmClassTemplate {

    /**
     * ----------------------- Class start -----------------------
     */
    private val classStartTpl: String = """
  <owl:NamedIndividual rdf:about="{{ikmOpenehrRmTypeUri}}/{{modelId}}/{{modelVersion}}/{{className}}">
    <rdf:type rdf:resource="{{ikmOpenehrOntRmTypeUri}}"/>
    <rdfs:label xml:lang="sv">Definition av {{className}}</rdfs:label>
    <rdfs:label xml:lang="en">{{className}} definition</rdfs:label>
    <ikm:thing.dp.kgdisplay>Definition av {{className}}</ikm:thing.dp.kgdisplay>
    <ikm:thing.dp.kguri rdf:datatype="http://www.w3.org/2001/XMLSchema#anyURI">{{ikmOpenehrRmTypeUri}}/{{modelId}}/{{modelVersion}}/{{className}}</ikm:thing.dp.kguri>
    <ehr:openehrobject.op.module rdf:resource="{{ikmUriRoot}}/id/kg__module/openehr-draft-example"/>
    <ehr:modelelement.op.owner rdf:resource="{{ikmOpenehrRmUri}}/{{modelId}}/{{modelVersion}}"/>
    <ehr:rmtype.dp.name rdf:datatype="http://www.w3.org/2001/XMLSchema#string">{{className}}</ehr:rmtype.dp.name>
"""

    fun makeClassStart(
        modelId: String,
        modelVersion: String,
        className: String
    ): String {
        return classStartTpl
            .replace("{{modelId}}", modelId)
            .replace("{{modelVersion}}", modelVersion)
            .replace("{{className}}", className)
            .replace("{{ikmOpenehrRmTypeUri}}", IkmBmmModelMetadata.ikmOpenehrRmTypeUri)
            .replace("{{ikmOpenehrOntRmTypeUri}}", IkmBmmModelMetadata.ikmOpenehrOntRmTypeUri)
            .replace("{{ikmOpenehrRmAttributeUri}}", IkmBmmModelMetadata.ikmOpenehrRmAttributeUri)
            .replace("{{ikmOpenehrRmUri}}", IkmBmmModelMetadata.ikmOpenehrRmUri)
            .replace("{{ikmUriRoot}}", IkmBmmModelMetadata.ikmUriRoot)
    }

    private val classAttrRefTpl: String = """
    <ehr:rmtype.op.attributes rdf:resource="{{ikmOpenehrRmAttributeUri}}/{{modelId}}/{{modelVersion}}/{{className}}/{{propName}}"/>
"""

    fun makeclassAttrRef(
        modelId: String,
        modelVersion: String,
        className: String,
        propName: String
    ): String {
        return classAttrRefTpl
            .replace("{{modelId}}", modelId)
            .replace("{{modelVersion}}", modelVersion)
            .replace("{{className}}", className)
            .replace("{{propName}}", propName)
            .replace("{{ikmOpenehrRmAttributeUri}}", IkmBmmModelMetadata.ikmOpenehrRmAttributeUri)
    }
    /**
     * ------------------ Inheritance row; conditional ------------------
     */
    private val classInheritanceTpl: String = """
    <ehr:rmtype.op.inherits rdf:resource="{{ikmOpenehrRmTypeUri}}/{{modelId}}/{{modelVersion}}/{{parentClassName}}"/>
"""

    fun makeClassInheritanceBlock(
        modelId: String,
        modelVersion: String,
        classes: List<String>
    ): String {
        val resultSb = StringBuilder()
        classes.forEach { cl ->
            resultSb.append(classInheritanceTpl
                .replace("{{modelId}}", modelId)
                .replace("{{modelVersion}}", modelVersion)
                .replace("{{parentClassName}}", cl)
                .replace("{{ikmOpenehrRmTypeUri}}", IkmBmmModelMetadata.ikmOpenehrRmTypeUri)
            )
        }
        return resultSb.toString()
    }

    /**
     * Inheritance row; conditional
     */
    private val classInheritanceItemTpl: String = "{{classNameLink}}"

    fun makeClassInheritanceItem(classNameLink: String): String {
        return classInheritanceItemTpl
            .replace("{{classNameLink}}", classNameLink)
    }

    /**
     * ------------------ Property row (repeating) ------------------
     */
    private val propertyTpl: String = """
  <owl:NamedIndividual rdf:about="{{ikmOpenehrRmAttributeUri}}/{{modelId}}/{{modelVersion}}/{{className}}/{{propName}}">
    <rdf:type rdf:resource="{{ikmOpenehrOntRmAttributeUri}}"/>
    <rdfs:label xml:lang="sv">Attributet {{propName}}</rdfs:label>
    <rdfs:label xml:lang="en">{{propName}} attribute</rdfs:label>
    <ikm:thing.dp.kgdisplay>Attributet {{propName}}</ikm:thing.dp.kgdisplay>
    <ikm:thing.dp.kguri rdf:datatype="http://www.w3.org/2001/XMLSchema#anyURI">{{ikmOpenehrRmAttributeUri}}/{{modelId}}/{{modelVersion}}/{{className}}/{{propName}}</ikm:thing.dp.kguri>
    <ehr:openehrobject.op.module rdf:resource="{{ikmUriRoot}}/id/kg__module/openehr-draft-example"/>
    <ehr:modelelement.op.owner rdf:resource="{{ikmOpenehrRmUri}}/{{modelId}}/{{modelVersion}}"/>
    <ehr:rmattribute.dp.name rdf:datatype="http://www.w3.org/2001/XMLSchema#string">{{propName}}</ehr:rmattribute.dp.name>
    <ehr:modelelement.op.parent rdf:resource="{{ikmOpenehrRmTypeUri}}/{{modelId}}/{{modelVersion}}/{{className}}"/>
    <ehr:rmattribute.op.valuetype rdf:resource="{{ikmOpenehrRmTypeUri}}/{{modelId}}/{{modelVersion}}/{{typeName}}"/>
  </owl:NamedIndividual>
"""

    fun makeProperty(modelId: String,
                        modelVersion: String,
                        className: String,
                        propName: String,
                     typeName: String
    ): String {
        return propertyTpl
            .replace("{{modelId}}", modelId)
            .replace("{{modelVersion}}", modelVersion)
            .replace("{{className}}", className)
            .replace("{{typeName}}", typeName)
            .replace("{{propName}}", propName)
            .replace("{{ikmOpenehrRmTypeUri}}", IkmBmmModelMetadata.ikmOpenehrRmTypeUri)
            .replace("{{ikmOpenehrOntRmTypeUri}}", IkmBmmModelMetadata.ikmOpenehrOntRmTypeUri)
            .replace("{{ikmOpenehrRmAttributeUri}}", IkmBmmModelMetadata.ikmOpenehrRmAttributeUri)
            .replace("{{ikmOpenehrOntRmAttributeUri}}", IkmBmmModelMetadata.ikmOpenehrOntRmAttributeUri)
            .replace("{{ikmOpenehrRmUri}}", IkmBmmModelMetadata.ikmOpenehrRmUri)
            .replace("{{ikmUriRoot}}", IkmBmmModelMetadata.ikmUriRoot)
    }

    /**
     * ------------------ Enum types - value row (repeating) ------------------
     */
    private val enumValueTpl: String = """

"""

    fun makeEnumValue(itemName: String,
                      itemValue: String,
                      itemDoc: String): String
    {
        return enumValueTpl
            .replace("{{itemName}}", itemName)
            .replace("{{itemValue}}", itemValue)
            .replace("{{itemDoc}}", itemDoc)
    }

    /**
     * ------------------ Class end ------------------
     */
    private val classEndTpl: String = """
  </owl:NamedIndividual>
"""

    fun makeClassEnd(): String {
        return classEndTpl
    }

}