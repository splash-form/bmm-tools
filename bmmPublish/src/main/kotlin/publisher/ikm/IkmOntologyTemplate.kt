package org.splashform.publisher.ikm

import org.splashform.bmmOntology.RmOntologyIris

/**
 * A simple RDF template for the ontology of a BMM model in the IKM meta-model: its header, and
 * its reference model individual, with the IRIs of [RmOntologyIris].
 */
object IkmOntologyTemplate {

    /** Id of the module (`kg__module`) of all the individuals. FIXME: hard-coded; should be from the BMM repository. */
    const val MODULE_ID: String = "openehr-draft-example"

    /** IRI of the module of all the individuals of the ontology with [iris]. */
    fun moduleIri(iris: RmOntologyIris): String = iris.scheme.module(MODULE_ID)

    /**
     * ----------------------- Ontology start -----------------------
     */
    private val ontologyStartTopTpl: String = """<?xml version="1.0" encoding="utf-8"?>
<rdf:RDF xml:base="{{idBase}}" xmlns:ehr="{{catalogueNamespace}}" xmlns:ikm="{{ikmNamespace}}" xmlns:owl="http://www.w3.org/2002/07/owl#" xmlns:rdf="http://www.w3.org/1999/02/22-rdf-syntax-ns#" xmlns:rdfs="http://www.w3.org/2000/01/rdf-schema#">

  <owl:Ontology rdf:about="{{ontologyIri}}">
    <owl:versionIRI rdf:resource="{{ontologyVersionIri}}"/>
    <owl:versionInfo>{{modelRelease}}</owl:versionInfo>
    <owl:imports rdf:resource="{{catalogueOntologyVersionIri}}"/>
    <rdfs:label xml:lang="sv">{{modelName}} i IKM</rdfs:label>
    <rdfs:label xml:lang="en">{{modelName}} in IKM</rdfs:label>
    <rdfs:comment xml:lang="sv">{{modelName}}-typer, egenskaper och arvrelationer.</rdfs:comment>
    <rdfs:comment xml:lang="en">{{modelName}} types, properties and inheritance relations.</rdfs:comment>
    <rdfs:comment xml:lang="sv">Alla instans-PURI:er följer IKM:s id-namnrymd och konkreta typ.</rdfs:comment>
    <rdfs:comment xml:lang="en">All instance PURIs use the IKM id namespace and concrete types.</rdfs:comment>
  </owl:Ontology>

  <owl:NamedIndividual rdf:about="{{referenceModelIri}}">
    <rdf:type rdf:resource="{{referenceModelClassIri}}"/>
    <rdfs:label xml:lang="sv">{{modelName}} {{modelRelease}}</rdfs:label>
    <rdfs:label xml:lang="en">{{modelName}} {{modelRelease}}</rdfs:label>
    <ikm:thing.dp.kgdisplay>{{modelName}} {{modelRelease}}</ikm:thing.dp.kgdisplay>
    <ikm:thing.dp.kguri rdf:datatype="http://www.w3.org/2001/XMLSchema#anyURI">{{referenceModelIri}}</ikm:thing.dp.kguri>
    <ehr:openehrobject.op.module rdf:resource="{{moduleIri}}"/>
    <ehr:referencemodel.dp.version rdf:datatype="http://www.w3.org/2001/XMLSchema#string">{{modelRelease}}</ehr:referencemodel.dp.version>
"""

    fun makeOntologyStartTop(iris: RmOntologyIris): String {
        val scheme = iris.scheme
        return ontologyStartTopTpl
            .replace("{{idBase}}", scheme.idBase)
            .replace("{{catalogueNamespace}}", scheme.catalogueNamespace)
            .replace("{{ikmNamespace}}", scheme.ikmNamespace)
            .replace("{{ontologyIri}}", iris.ontologyIri)
            .replace("{{ontologyVersionIri}}", iris.ontologyVersionIri)
            .replace("{{catalogueOntologyVersionIri}}", scheme.catalogueOntologyVersion)
            .replace("{{referenceModelIri}}", iris.referenceModelIri)
            .replace("{{referenceModelClassIri}}", scheme.catalogueTerm(RmOntologyIris.REFERENCE_MODEL))
            .replace("{{moduleIri}}", moduleIri(iris))
            .replace("{{modelName}}", iris.safeModelId)
            .replace("{{modelRelease}}", iris.release)
    }


    /**
     * ----------------------- Ref in Ontology to each class -----------------------
     */
    private val ontologyTopTypeRefTpl: String = """
      <ehr:referencemodel.op.types rdf:resource="{{rmTypeIri}}"/>
"""

    fun makeOntologyTopTypeRef(iris: RmOntologyIris, className: String): String {
        return ontologyTopTypeRefTpl
            .replace("{{rmTypeIri}}", iris.rmTypeIri(className))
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
