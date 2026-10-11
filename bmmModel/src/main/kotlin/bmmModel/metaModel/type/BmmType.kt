package org.splashform.bmmModel.metaModel.type

import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmEntity
import org.splashform.grammarUtils.model.MultiplicityInterval

/**
 * Abstract idea of specifying a type in some context. This is not the same as 'defining' a class.
 * A type specification is essentially a reference of some kind, that defines the type of an
 * attribute, or function result or argument. It may include generic parameters that might or might
 * not be bound.
 */
abstract class BmmType : BmmEntity {

    // ------------ Identification ------------

    /**
     * Formal string form of the type as per UML
     */
    abstract val typeName: String


    /**
     * Name of base generator class, i.e. excluding any generic parts if present
     */
    abstract val typeBaseName: String

    /**
     * Signature form of the type, which for generics includes generic parameter constrainer types
     * E.g. Interval<T:Ordered>. This form can usually be used directly or easily transformed to
     * a declaration in a programming language.
     */
    open val typeSignature: String
        get() = typeName

    /**
     * Visit all elements of the type, calling formatterFunc on associated class.
     */
    abstract fun typeSignatureAssociatedClass (formatterFunc: (BmmClass) -> String): String

    // ------------ Access ------------

    /**
     * Effective unitary type, excluding container
     */
    abstract val unitaryType: BmmUnitaryType

    /**
     * Effective conformance type, taking into account formal parameter types
     */
    abstract val effectiveType: BmmEffectiveType

    /**
     * Completely flattened list of type names, flattening out all generic parameters
     */
    abstract val flattenedTypeList: List<String>

    /**
     * Completely flattened list of features
     */
    abstract val flatFeatures: Map<String, BmmFeature>

    /**
     * Return the effective child object multiplicity of the type.
     */
    abstract val multiplicity: MultiplicityInterval

    // ------------ Status Report ------------

    /**
     * Determine if there are any type substitutions.
     */
    abstract val hasSubtypes: Boolean

    /**
     * True if there is any occurrence of [aGenTypeName] in the type structure
     */
    open fun hasFormalGenericType(aGenTypeName: String): Boolean = false

    // ------------ Factory ------------

    /**
     * Create a copy of this type object, with common references to BMM_CLASS objects
     */
    abstract fun createDuplicate(): BmmType

    // ------------ Modification ------------

    /**
     * Substitute any occurrence of [aGenTypeName] in the type structure with [aSubType]
     */
    open fun substituteFormalGenericType(aGenTypeName: String, aSubType: BmmType) {
        // default: nothing to do
    }
}
