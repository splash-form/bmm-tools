package org.splashform.app.publisher.ikm

object IkmBmmModelMetadata {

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


}