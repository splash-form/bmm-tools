package bmmModel.metaType

import bmmModel.BmmEntity
import bmmModel.metaClass.BmmProperty

/**
 * Types are understood in BMM as the formal generators of instances (where non-abstract), as
 * opposed to classes, which are definitional entities. Types are the basis of static typing
 * in a formal model, and dynamic conformance at execution time, when polymorphic attachment is
 * possible. Most types are specified via the definitions of classes and their constituent parts
 * within a model.
 */
abstract class BmmType(name: String) : BmmEntity(name) {
    /**
     * The formal string form of the type as per UML.
     */
    abstract fun typeName(): String

    /**
     * Returns the signature form of the type, which for generics includes generic parameter constrainer types
     * E.g. Interval<T:Ordered>;
     */
    open fun typeSignature(): String {
        return typeName()
    }

    /**
     * Return the effective, unitary type with any container abstracted away, and any formal parameter replaced by its
     * effective constraint type.
     */
    abstract fun effectiveType(): BmmEffectiveType

    /**
     * Returns the effective unitary type, i.e. abstracting away any containers.
     */
    abstract fun unitaryType(): BmmUnitaryType

    /**
     * Returns the completely flattened list of type names, flattening out all generic parameters.
     */
    abstract fun flattenedTypeList(): MutableList<String>

    abstract fun toDisplayString(): String

    /**
     * Inheritance-flattened list of properties available on this type.
     */
    abstract fun flatProperties(): MutableMap<String, BmmProperty<*>>
}
