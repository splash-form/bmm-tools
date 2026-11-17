package org.splashform.app.publisher.ikm

/**
 * A simple RDF template for a single class or enumeration in the IKM meta-model.
 */
object IkmClassTemplate {

    /**
     * ----------------------- Class start -----------------------
     */
    private val classStartTpl: String = """
  <owl:NamedIndividual rdf:about="{{ikmOpenehrRmTypeUri}}/{{modelName}}/{{modelRelease}}/{{className}}">
    <rdf:type rdf:resource="{{ikmOpenehrOntRmTypeUri}}"/>
    <rdfs:label xml:lang="sv">Definition av {{className}}</rdfs:label>
    <rdfs:label xml:lang="en">{{className}} definition</rdfs:label>
    <ikm:thing.dp.kgdisplay>Definition av {{className}}</ikm:thing.dp.kgdisplay>
    <ikm:thing.dp.kguri rdf:datatype="http://www.w3.org/2001/XMLSchema#anyURI">{{ikmOpenehrRmTypeUri}}/{{modelName}}/{{modelRelease}}/{{className}}</ikm:thing.dp.kguri>
    <ehr:openehrobject.op.module rdf:resource="{{ikmUriRoot}}/id/kg__module/openehr-draft-example"/>
    <ehr:modelelement.op.owner rdf:resource="{{ikmOpenehrRmUri}}/{{modelName}}/{{modelRelease}}"/>
    <ehr:rmtype.dp.name rdf:datatype="http://www.w3.org/2001/XMLSchema#string">{{className}}</ehr:rmtype.dp.name>
"""

    fun makeClassStart(
        modelName: String,
        modelRelease: String,
        className: String
    ): String {
        return classStartTpl
            .replace("{{modelName}}", modelName)
            .replace("{{modelRelease}}", modelRelease)
            .replace("{{className}}", iriQuote(className))
            .replace("{{ikmOpenehrRmTypeUri}}", IkmBmmOntologyMetadata.ikmOpenehrRmTypeUri)
            .replace("{{ikmOpenehrOntRmTypeUri}}", IkmBmmOntologyMetadata.ikmOpenehrOntRmTypeUri)
            .replace("{{ikmOpenehrRmAttributeUri}}", IkmBmmOntologyMetadata.ikmOpenehrRmAttributeUri)
            .replace("{{ikmOpenehrRmUri}}", IkmBmmOntologyMetadata.ikmOpenehrRmUri)
            .replace("{{ikmUriRoot}}", IkmBmmOntologyMetadata.ikmUriRoot)
    }

    private val classAttrRefTpl: String = """
    <ehr:rmtype.op.attributes rdf:resource="{{ikmOpenehrRmAttributeUri}}/{{modelName}}/{{modelRelease}}/{{className}}/{{propName}}"/>
"""

    fun makeclassAttrRef(
        modelName: String,
        modelRelease: String,
        className: String,
        propName: String
    ): String {
        return classAttrRefTpl
            .replace("{{modelName}}", modelName)
            .replace("{{modelRelease}}", modelRelease)
            .replace("{{className}}", iriQuote(className))
            .replace("{{propName}}", propName)
            .replace("{{ikmOpenehrRmAttributeUri}}", IkmBmmOntologyMetadata.ikmOpenehrRmAttributeUri)
    }
    /**
     * ------------------ Inheritance row; conditional ------------------
     */
    private val classInheritanceTpl: String = """
    <ehr:rmtype.op.inherits rdf:resource="{{ikmOpenehrRmTypeUri}}/{{modelName}}/{{modelRelease}}/{{parentClassName}}"/>
"""

    fun makeClassInheritanceBlock(
        modelName: String,
        modelRelease: String,
        classes: List<String>
    ): String {
        val resultSb = StringBuilder()
        classes.forEach { cl ->
            resultSb.append(classInheritanceTpl
                .replace("{{modelName}}", modelName)
                .replace("{{modelRelease}}", modelRelease)
                .replace("{{parentClassName}}", iriQuote(cl))
                .replace("{{ikmOpenehrRmTypeUri}}", IkmBmmOntologyMetadata.ikmOpenehrRmTypeUri)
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
  <owl:NamedIndividual rdf:about="{{ikmOpenehrRmAttributeUri}}/{{modelName}}/{{modelRelease}}/{{className}}/{{propName}}">
    <rdf:type rdf:resource="{{ikmOpenehrOntRmAttributeUri}}"/>
    <rdfs:label xml:lang="sv">Attributet {{propName}}</rdfs:label>
    <rdfs:label xml:lang="en">{{propName}} attribute</rdfs:label>
    <ikm:thing.dp.kgdisplay>Attributet {{propName}}</ikm:thing.dp.kgdisplay>
    <ikm:thing.dp.kguri rdf:datatype="http://www.w3.org/2001/XMLSchema#anyURI">{{ikmOpenehrRmAttributeUri}}/{{modelName}}/{{modelRelease}}/{{className}}/{{propName}}</ikm:thing.dp.kguri>
    <ehr:openehrobject.op.module rdf:resource="{{ikmUriRoot}}/id/kg__module/openehr-draft-example"/>
    <ehr:modelelement.op.owner rdf:resource="{{ikmOpenehrRmUri}}/{{modelName}}/{{modelRelease}}"/>
    <ehr:rmattribute.dp.name rdf:datatype="http://www.w3.org/2001/XMLSchema#string">{{propName}}</ehr:rmattribute.dp.name>
    <ehr:modelelement.op.parent rdf:resource="{{ikmOpenehrRmTypeUri}}/{{modelName}}/{{modelRelease}}/{{className}}"/>
    <ehr:rmattribute.op.valuetype rdf:resource="{{ikmOpenehrRmTypeUri}}/{{modelName}}/{{modelRelease}}/{{typeName}}"/>
  </owl:NamedIndividual>
"""

    fun makeProperty(modelName: String,
                        modelRelease: String,
                        className: String,
                        propName: String,
                     typeName: String
    ): String {
        return propertyTpl
            .replace("{{modelName}}", modelName)
            .replace("{{modelRelease}}", modelRelease)
            .replace("{{className}}", iriQuote(className))
            .replace("{{typeName}}", typeName)
            .replace("{{propName}}", propName)
            .replace("{{ikmOpenehrRmTypeUri}}", IkmBmmOntologyMetadata.ikmOpenehrRmTypeUri)
            .replace("{{ikmOpenehrOntRmTypeUri}}", IkmBmmOntologyMetadata.ikmOpenehrOntRmTypeUri)
            .replace("{{ikmOpenehrRmAttributeUri}}", IkmBmmOntologyMetadata.ikmOpenehrRmAttributeUri)
            .replace("{{ikmOpenehrOntRmAttributeUri}}", IkmBmmOntologyMetadata.ikmOpenehrOntRmAttributeUri)
            .replace("{{ikmOpenehrRmUri}}", IkmBmmOntologyMetadata.ikmOpenehrRmUri)
            .replace("{{ikmUriRoot}}", IkmBmmOntologyMetadata.ikmUriRoot)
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

    private fun iriQuote(str: String): String {
        return str.replace("<", "%3C").replace(">", "%3E")
    }
}