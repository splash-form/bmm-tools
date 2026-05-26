package org.splashform.bmmModel.model

/**
 * Basic Meta-model model abstraction - 'include' specifier.
 *
 * Converted from Eiffel BMM_INCLUDE_SPEC class.
 */
class BmmIncludeSpec {

    // ------------ Access ------------

    /**
     * Id of the schema to include.
     */
    var id: String = ""

    constructor()

    constructor(aId: String) {
        id = aId
    }
}
