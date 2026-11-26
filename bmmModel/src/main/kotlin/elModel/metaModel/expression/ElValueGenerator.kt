package org.splashform.elModel.expression

import org.splashform.bmmModel.metaModel.type.BmmType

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

    /**
     * The type of the referent assumed after a type test of it earlier in the expression
     * (`x is_a T ∧ x.f`, [ElIsA]), if any, overriding the type of its definition in [evalType].
     */
    var narrowedType: BmmType? = null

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
