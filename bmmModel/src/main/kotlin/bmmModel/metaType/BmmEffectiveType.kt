package bmmModel.metaType

/**
 * Concrete unitary type, i.e. not a formal generic parameter type.
 *
 */
abstract class BmmEffectiveType(name: String) : BmmUnitaryType(name) {
    /**
     * Return the effective conformance type, taking into account formal parameter types.
     */
    override fun effectiveType(): BmmEffectiveType {
        return this
    }

    /**
     * Return the type base-name (i.e. no generic parameters), which is normally the name
     * of the base class (also with no formal generics), or may be a built-in type name.
     */
    abstract fun typeBaseName(): String
}