package org.splashform.elModel.expression

/**
 * Expression meta-type for value-generating entities, i.e. entities that
 * reference a model element and may generate a value at runtime. This includes
 * variables, feature references, and type references.
 */
abstract class ElValueGenerator(name: String) : ElSimple() {

    // ------------ Access ------------

    /**
     * Name of the referent of this value generator.
     */
    open val name: String = name

    // ------------ Status Report ------------

    /**
     * True if this value generator refers to a writable entity.
     */
    abstract val isWritable: Boolean

    /**
     * True if the referent of this value generator has been found, i.e. its definition is set;
     * a reference is built unresolved if the name could not be resolved.
     */
    open val isResolved: Boolean
        get() = true

    // ------------ Access ------------

    /**
     * Reference form of this value generator, typically the name.
     */
    override fun reference(): String = name

    override fun toString(): String {
        return reference()
    }
}
