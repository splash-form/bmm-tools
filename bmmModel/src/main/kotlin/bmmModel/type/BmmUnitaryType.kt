package bmmModel.type

/**
 * Parent of meta-types that may be used as the type of any instantiated
 * object that is not a container object.
 *
 * Converted from Eiffel BMM_UNITARY_TYPE class.
 */
abstract class BmmUnitaryType : BmmType() {

    // ------------ Access ------------

    /**
     * Base type, excluding container - returns self for unitary types
     */
    override val unitaryType: BmmUnitaryType
        get() = this

    /**
     * Name of base generator class, i.e. excluding any generic parts if present
     */
    abstract val typeBaseName: String
}
