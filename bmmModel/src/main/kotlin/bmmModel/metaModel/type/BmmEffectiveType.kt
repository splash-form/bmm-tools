package org.splashform.bmmModel.metaModel.type

/**
 * A concrete, unitary meta-type that can be used as an actual parameter
 * type in a generic type declaration.
 */
abstract class BmmEffectiveType : BmmUnitaryType() {

    // ------------ Access ------------

    /**
     * Effective conformance type, taking into account formal parameter types
     * Returns self for effective types
     */
    override val effectiveType: BmmEffectiveType
        get() = this

}
