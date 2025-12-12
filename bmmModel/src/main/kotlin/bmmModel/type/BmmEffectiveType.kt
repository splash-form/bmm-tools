package bmmModel.type

/**
 * A concrete, unitary meta-type that can be used as an actual parameter
 * type in a generic type declaration.
 *
 * Converted from Eiffel BMM_EFFECTIVE_TYPE class.
 */
abstract class BmmEffectiveType : BmmUnitaryType() {

    // ------------ Access ------------

    /**
     * Effective conformance type, taking into account formal parameter types
     * Returns self for effective types
     */
    override val effectiveType: BmmEffectiveType
        get() = this

    /**
     * Name of base generator type, i.e. excluding any generic parts if present
     */
    abstract val typeBaseName: String
}
