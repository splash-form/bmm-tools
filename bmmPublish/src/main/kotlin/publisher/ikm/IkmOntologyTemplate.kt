package org.splashform.publisher.ikm

import org.splashform.app.publisher.ikm.IkmBmmOntologyMetadata

/**
 * A simple RDF template for a single class or enumeration in the IKM meta-model.
 */
object IkmOntologyTemplate {

    /**
     * ----------------------- Ontology start -----------------------
     */
    private val ontologyStartTopTpl: String = """<?xml version="1.0" encoding="utf-8"?>
<rdf:RDF xml:base="http://bki.skane.se/ikm/id/" xmlns:ehr="http://bki.skane.se/ikm/ont/ikmopenehr:" xmlns:ikm="http://bki.skane.se/ikm/ont/" xmlns:owl="http://www.w3.org/2002/07/owl#" xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#" xmlns:rdfs="http://www.w3.org/2000/01/rdf-schema#">

  <owl:Ontology rdf:about="http://bki.skane.se/ikm/id/ontology/{{ontologyName}}">
    <owl:versionInfo>0.5.0</owl:versionInfo>
    <owl:imports rdf:resource="http://bki.skane.se/ikm/id/ontology/ikmopenehr/_history/20261110-openehr1"/>
    <rdfs:label xml:lang="sv">{{modelName}} i IKM</rdfs:label>
    <rdfs:label xml:lang="en"> {{modelName}} in IKM</rdfs:label>
    <rdfs:comment xml:lang="sv">{{modelName}}-typer, egenskaper och arvrelationer.</rdfs:comment>
    <rdfs:comment xml:lang="en">{{modelName}} types, properties and inheritance relations.</rdfs:comment>
    <rdfs:comment xml:lang="sv">Alla instans-PURI:er följer IKM:s id-namnrymd och konkreta typ.</rdfs:comment>
    <rdfs:comment xml:lang="en">All instance PURIs use the IKM id namespace and concrete types.</rdfs:comment>
  </owl:Ontology>
  
  <owl:NamedIndividual rdf:about="http://bki.skane.se/ikm/id/ikmopenehr:referencemodel/{{modelName}}/{{modelRelease}}">
    <rdf:type rdf:resource="http://bki.skane.se/ikm/ont/ikmopenehr:referencemodel"/>
    <rdfs:label xml:lang="sv">{{modelName}} {{modelRelease}}</rdfs:label>
    <rdfs:label xml:lang="en">{{modelName}} {{modelRelease}}</rdfs:label>
    <ikm:thing.dp.kgdisplay>{{modelName}} {{modelRelease}}</ikm:thing.dp.kgdisplay>
    <ikm:thing.dp.kguri rdf:datatype="http://www.w3.org/2001/XMLSchema#anyURI">http://bki.skane.se/ikm/id/ikmopenehr:referencemodel/{{modelName}}/{{modelRelease}}</ikm:thing.dp.kguri>
    <ehr:openehrobject.op.module rdf:resource="http://bki.skane.se/ikm/id/kg__module/openehr-draft-example"/>
    <ehr:referencemodel.dp.version rdf:datatype="http://www.w3.org/2001/XMLSchema#string">{{modelRelease}}</ehr:referencemodel.dp.version>
"""

    fun makeOntologyStartTop(
        modelName: String,
        modelRelease: String,
        modelPublisher: String
    ): String {
        return ontologyStartTopTpl
            .replace("{{ontologyName}}", IkmBmmOntologyMetadata.ontologyName(modelName))
            .replace("{{modelName}}", modelName)
            .replace("{{modelRelease}}", modelRelease)
            .replace("{{modelPublisher}}", modelPublisher)
    }


    /**
     * ----------------------- Ref in Ontology to each class -----------------------
     */
    private val ontologyTopTypeRefTpl: String = """
      <ehr:referencemodel.op.types rdf:resource="{{ikmOpenehrRmTypeUri}}/{{modelName}}/{{modelRelease}}/{{className}}"/>
"""

    fun makeOntologyTopTypeRef(
        modelName: String,
        modelRelease: String,
        className: String
    ): String {
        return ontologyTopTypeRefTpl
            .replace("{{modelName}}", modelName)
            .replace("{{modelRelease}}", modelRelease)
            .replace("{{className}}", className)
            .replace("{{ikmOpenehrRmTypeUri}}", IkmBmmOntologyMetadata.ikmOpenehrRmTypeUri)
    }

    /**
     * ----------------------- Ontology end -----------------------
     */
    private val ontologyStartBottomTpl: String = """
  </owl:NamedIndividual>
"""

    fun makeOntologyStartBottom(): String {
        return ontologyStartBottomTpl
    }

    /**
     * ----------------------- Ontology end -----------------------
     */
    private val ontologyEndTpl: String = """
</rdf:RDF>
"""

    fun makeOntologyEnd(): String {
        return ontologyEndTpl
    }

}