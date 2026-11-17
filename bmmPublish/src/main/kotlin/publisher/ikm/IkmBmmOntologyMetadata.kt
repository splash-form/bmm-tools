package org.splashform.app.publisher.ikm

object IkmBmmOntologyMetadata {

    var modelId: String = ""

    var modelVersion: String = ""

    const val ikmUriRoot = "http://bki.skane.se/ikm"
    const val ikmOpenehrUriRoot = "${ikmUriRoot}/id/ikmopenehr"

    const val ikmOpenehrRmTypeUri = "${ikmOpenehrUriRoot}:rmtype"
    const val ikmOpenehrRmAttributeUri = "${ikmOpenehrUriRoot}:rmattribute"
    const val ikmOpenehrRmUri = "${ikmOpenehrUriRoot}:referencemodel"

    const val ikmOpenehrOntUriRoot = "${ikmUriRoot}/ont/ikmopenehr"
    const val ikmOpenehrOntRmTypeUri = "${ikmOpenehrOntUriRoot}:rmtype"
    const val ikmOpenehrOntRmAttributeUri = "${ikmOpenehrOntUriRoot}:rmattribute"

    /** Prefix of the name of the ontology of a model. */
    const val ONTOLOGY_NAME_PREFIX: String = "ikm-"

    /** Name of the ontology of the model with [safeModelId] (its file name and the last segment of its IRI), e.g. `ikm-org.openehr_healthcare`. */
    fun ontologyName(safeModelId: String): String = "$ONTOLOGY_NAME_PREFIX$safeModelId"


}