package org.splashform.bmmOntology

import org.splashform.bmmModel.metaModel.model.BmmModel

/**
 * The IRIs of the IKM ontology of a BMM model (a reference model, RM), identified by its
 * [safeModelId] (e.g. `org.openehr_healthcare`) and [release] (e.g. `1.1.0`), in [scheme]:
 *  - the ontology: `…/id/ontology/ikm-<safe model id>` ([ontologyName]);
 *  - the reference model: `…/id/ikmopenehr:referencemodel/<safe model id>/<release>`;
 *  - each RM type (class): `…/id/ikmopenehr:rmtype/<safe model id>/<release>/<class>`;
 *  - each RM attribute: `…/id/ikmopenehr:rmattribute/<safe model id>/<release>/<class>/<attribute>`,
 *    under the class that declares it (e.g. `AUTHORED_RESOURCE/translations`, not
 *    `COMPOSITION/translations`).
 *
 * Used both to publish the ontology of the model, and to refer to its types and attributes from
 * other ontologies (e.g. of the archetypes based on it).
 */
class RmOntologyIris(safeModelId: String, release: String, scheme: IkmIriScheme = IkmIriScheme.default) {

    companion object {
        /** Catalogue classes of the individuals of an RM ontology. */
        const val REFERENCE_MODEL: String = "referencemodel"
        const val RM_TYPE: String = "rmtype"
        const val RM_ATTRIBUTE: String = "rmattribute"

        /** Prefix of the name of the ontology of a model. */
        const val ONTOLOGY_NAME_PREFIX: String = "ikm-"

        /**
         * Name of the ontology of the model with [safeModelId] (its file name, without extension,
         * and the last segment of its IRI), e.g. `ikm-org.openehr_healthcare`.
         */
        fun ontologyName(safeModelId: String): String = "$ONTOLOGY_NAME_PREFIX$safeModelId"
    }

    /** The IRIs of the ontology of [bmmModel] (its safe model id and release), in [scheme]. */
    constructor(bmmModel: BmmModel, scheme: IkmIriScheme = IkmIriScheme.default) : this(bmmModel.safeModelId, bmmModel.release, scheme)

    init {
        require(safeModelId.isNotEmpty()) { "no model id: the IRIs of its ontology cannot be made" }
        require(release.isNotEmpty()) { "no release of model $safeModelId (see the _repo.json of its BMM repository): the IRIs of its ontology cannot be made" }
    }

    val safeModelId: String = safeModelId

    val release: String = release

    val scheme: IkmIriScheme = scheme

    /** IRI of this version of the ontology (its release). */
    val ontologyVersionIri: String
        get() = scheme.ontologyVersion(ontologyName, release)

    /** Name of the ontology, e.g. `ikm-org.openehr_healthcare`. */
    val ontologyName: String = ontologyName(safeModelId)

    /** IRI of the ontology. */
    val ontologyIri: String = scheme.ontology(ontologyName)

    /** IRI of the reference model individual. */
    val referenceModelIri: String = scheme.individual(REFERENCE_MODEL, safeModelId, release)

    /** IRI of the RM type of the class [className] (a class name, not a type: e.g. `EVENT`, not `EVENT<T>`). */
    fun rmTypeIri(className: String): String = scheme.individual(RM_TYPE, safeModelId, release, className)

    /** IRI of the RM attribute [attributeName] of the class [className] that declares it. */
    fun rmAttributeIri(className: String, attributeName: String): String =
        scheme.individual(RM_ATTRIBUTE, safeModelId, release, className, attributeName)
}
