package bmmModel.metaType

import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmProperty


/**
 * Abstract meta-type for types defined in a BMM model, compared to formal parameter types,
 * built-in meta-types. See subtypes.
 */
abstract class BmmModelType (baseClass: BmmClass) : BmmEffectiveType() {

    open val baseClass: BmmClass = baseClass

    /**
     * Return the type base-name (i.e. no generic parameters), which i.e. the name
     * of the base class (also with no formal generics).
     */
    override fun typeBaseName(): String {
        return baseClass.name
    }

    /**
     * Inheritance-flattened list of properties available on this type.
     */
    override fun flatProperties(): MutableMap<String, BmmProperty<*>> {
        return baseClass.flatProperties()
    }
}
