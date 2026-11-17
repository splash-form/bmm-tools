package org.splashform.app.publisher.ikm

import org.splashform.bmmOntology.RmOntologyIris
import org.splashform.publisher.ikm.IkmOntologyTemplate

/**
 * A simple RDF template for a single class or enumeration in the IKM meta-model: the RM type of
 * the class, and the RM attributes of its properties, with the IRIs of [RmOntologyIris].
 */
object IkmClassTemplate {

    /**
     * ----------------------- Class start -----------------------
     */
    private val classStartTpl: String = """
  <owl:NamedIndividual rdf:about="{{rmTypeIri}}">
    <rdf:type rdf:resource="{{rmTypeClassIri}}"/>
    <rdfs:label xml:lang="sv">Definition av {{className}}</rdfs:label>
    <rdfs:label xml:lang="en">{{className}} definition</rdfs:label>
    <ikm:thing.dp.kgdisplay>Definition av {{className}}</ikm:thing.dp.kgdisplay>
    <ikm:thing.dp.kguri rdf:datatype="http://www.w3.org/2001/XMLSchema#anyURI">{{rmTypeIri}}</ikm:thing.dp.kguri>
    <ehr:openehrobject.op.module rdf:resource="{{moduleIri}}"/>
    <ehr:modelelement.op.owner rdf:resource="{{referenceModelIri}}"/>
    <ehr:rmtype.dp.name rdf:datatype="http://www.w3.org/2001/XMLSchema#string">{{className}}</ehr:rmtype.dp.name>
"""

    fun makeClassStart(iris: RmOntologyIris, className: String): String {
        return classStartTpl
            .replace("{{rmTypeIri}}", iris.rmTypeIri(className))
            .replace("{{rmTypeClassIri}}", iris.scheme.catalogueTerm(RmOntologyIris.RM_TYPE))
            .replace("{{moduleIri}}", IkmOntologyTemplate.moduleIri(iris))
            .replace("{{referenceModelIri}}", iris.referenceModelIri)
            .replace("{{className}}", className)
    }

    private val classAttrRefTpl: String = """
    <ehr:rmtype.op.attributes rdf:resource="{{rmAttributeIri}}"/>
"""

    fun makeclassAttrRef(iris: RmOntologyIris, className: String, propName: String): String {
        return classAttrRefTpl
            .replace("{{rmAttributeIri}}", iris.rmAttributeIri(className, propName))
    }

    /**
     * ------------------ Inheritance row; conditional ------------------
     */
    private val classInheritanceTpl: String = """
    <ehr:rmtype.op.inherits rdf:resource="{{parentRmTypeIri}}"/>
"""

    /** The inheritance rows of a class to the classes [classes] (class names, e.g. `EVENT`, not `EVENT<T>`). */
    fun makeClassInheritanceBlock(iris: RmOntologyIris, classes: List<String>): String {
        val resultSb = StringBuilder()
        classes.forEach { cl ->
            resultSb.append(classInheritanceTpl
                .replace("{{parentRmTypeIri}}", iris.rmTypeIri(cl))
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
  <owl:NamedIndividual rdf:about="{{rmAttributeIri}}">
    <rdf:type rdf:resource="{{rmAttributeClassIri}}"/>
    <rdfs:label xml:lang="sv">Attributet {{propName}}</rdfs:label>
    <rdfs:label xml:lang="en">{{propName}} attribute</rdfs:label>
    <ikm:thing.dp.kgdisplay>Attributet {{propName}}</ikm:thing.dp.kgdisplay>
    <ikm:thing.dp.kguri rdf:datatype="http://www.w3.org/2001/XMLSchema#anyURI">{{rmAttributeIri}}</ikm:thing.dp.kguri>
    <ehr:openehrobject.op.module rdf:resource="{{moduleIri}}"/>
    <ehr:modelelement.op.owner rdf:resource="{{referenceModelIri}}"/>
    <ehr:rmattribute.dp.name rdf:datatype="http://www.w3.org/2001/XMLSchema#string">{{propName}}</ehr:rmattribute.dp.name>
    <ehr:modelelement.op.parent rdf:resource="{{rmTypeIri}}"/>
    <ehr:rmattribute.op.valuetype rdf:resource="{{valueRmTypeIri}}"/>
  </owl:NamedIndividual>
"""

    /** The RM attribute [propName] of the class [className], whose values are of the class [typeName] (a class name). */
    fun makeProperty(iris: RmOntologyIris, className: String, propName: String, typeName: String): String {
        return propertyTpl
            .replace("{{rmAttributeIri}}", iris.rmAttributeIri(className, propName))
            .replace("{{rmAttributeClassIri}}", iris.scheme.catalogueTerm(RmOntologyIris.RM_ATTRIBUTE))
            .replace("{{moduleIri}}", IkmOntologyTemplate.moduleIri(iris))
            .replace("{{referenceModelIri}}", iris.referenceModelIri)
            .replace("{{rmTypeIri}}", iris.rmTypeIri(className))
            .replace("{{valueRmTypeIri}}", iris.rmTypeIri(typeName))
            .replace("{{propName}}", propName)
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
