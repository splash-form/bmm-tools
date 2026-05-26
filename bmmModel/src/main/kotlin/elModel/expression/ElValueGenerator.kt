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

    // ------------ Access ------------

    /**
     * Reference form of this value generator, typically the name.
     */
    open fun reference(): String = name

    override fun toString(): String {
        return reference()
    }
}
