package bmmModel.metaType

import bmmModel.BmmDefinitions
import bmmModel.metaClass.BmmGenericClass
import bmmModel.metaClass.BmmProperty

/**
 * Meta-type that specifies linear containers with a generic parameter corresponding
 * to the type of contained item, and whose container type is a generic type such as
 * List<T>, Set<T> etc.
 */
open class BmmContainerType(containerClass: BmmGenericClass, itemType: BmmUnitaryType) : BmmType() {

    /**
     * The type of the container. This converts to the root_type in BmmGenericType.
     */
    val containerClass: BmmGenericClass = containerClass

    /**
     * The container item type
     */
    val itemType: BmmUnitaryType = itemType

    /**
     * Return full type name, e.g. 'List<Node>'.
     */
    override fun typeName(): String {
        return containerClass.name +
                BmmDefinitions.GENERIC_LEFT_DELIMITER +
                itemType.typeName() +
                BmmDefinitions.GENERIC_RIGHT_DELIMITER
    }

    /**
     * completely flattened list of type names, with container_type removed because
     * we are trying to match the type of an object as being a valid member of the container.
     */
    override fun flattenedTypeList(): MutableList<String> {
        return itemType.flattenedTypeList()
    }

    /**
     * Return the effective conformance type, taking into account formal parameter types.
     */
    override fun effectiveType(): BmmEffectiveType {
        return itemType.effectiveType()
    }

    /**
     * Returns the effective unitary type, i.e. abstracting away any containers.
     */
    override fun unitaryType(): BmmUnitaryType {
        return itemType
    }

    override fun toDisplayString(): String {
        return typeName()
    }

    override fun flatProperties(): MutableMap<String, BmmProperty<*>> {
        return itemType.flatProperties()
    }
}