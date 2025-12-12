package bmmModel.metaType

/**
 * Parent of meta-types that may be used as the type of any instantiated object that is not a container object.
 *
 */
abstract class BmmUnitaryType(name: String) : BmmType(name) {
    /**
     * Returns the effective unitary type, i.e. abstracting away any containers.
     */
    override fun unitaryType(): BmmUnitaryType {
        return this
    }


}
