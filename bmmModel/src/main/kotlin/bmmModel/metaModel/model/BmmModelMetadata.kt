package org.splashform.bmmModel.metaModel.model

/**
 * Model metadata attributes.
 *
 * Converted from Eiffel BMM_MODEL_METADATA class.
 */
interface BmmModelMetadata {

    /**
     * Publisher of the model, e.g. "openehr", "iso13606", "cen".
     */
    var publisher: String

    /**
     * Release version string of the model.
     */
    var release: String

}
