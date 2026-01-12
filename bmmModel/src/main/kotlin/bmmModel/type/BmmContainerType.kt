package bmmModel.type

import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmEntity
import bmmModel.metaClass.BmmGenericClass
import bmmModel.feature.BmmProperty
import bmmModel.feature.BmmConstant


/**
 * Meta-type that specifies linear containers with a generic parameter corresponding
 * to the type of contained item, and whose container type is a generic type such as
 * `List<T>`, `Set<T>` etc..
 *
 * Converted from Eiffel BMM_CONTAINER_TYPE class.
 */
open class BmmContainerType(aBaseType: BmmUnitaryType, aContainerClass: BmmGenericClass) : BmmType() {

    // ------------ Access ------------

    /**
     * The container item type
     */
    var itemType: BmmUnitaryType = aBaseType
        private set

    /**
     * The type of the container. This converts to the root_type in BMM_GENERIC_TYPE
     */
    val containerClass: BmmGenericClass = aContainerClass

    // ------------ Identification ------------

    /**
     * Formal name of the type in the form "Container<V>"
     */
    override val typeName: String
        get() = "${containerClass.name}${BmmDefinitions.GENERIC_LEFT_DELIM}${itemType.typeName}${BmmDefinitions.GENERIC_RIGHT_DELIM}"

    override val entityMetatype: String
        get() = BmmEntity.ENTITY_METATYPE_CONTAINER

    // ------------ Access ------------

    /**
     * Effective unitary type
     */
    override val unitaryType: BmmUnitaryType
        get() = itemType

    /**
     * Effective conformance type, taking into account formal parameter types
     */
    override val effectiveType: BmmEffectiveType
        get() = itemType.effectiveType

    /**
     * Completely flattened list of type names, with container_type removed
     * because we are trying to match the type of an object as being a valid
     * member of the container, e.g. ELEMENT in List<ELEMENT>
     */
    override val flattenedTypeList: List<String>
        get() = itemType.flattenedTypeList

    /**
     * List of all properties defined by this entity
     */
    override val properties: Map<String, BmmProperty>
        get() = itemType.properties

    /**
     * List of all constants defined by this entity
     */
    override val constants: Map<String, BmmConstant>
        get() = itemType.constants

    /**
     * List of all properties of an instance of this entity
     */
    override val flatProperties: Map<String, BmmProperty>
        get() = itemType.flatProperties

    // ------------ Status Report ------------

    /**
     * Abstract status of this class or type
     */
    override val isAbstract: Boolean
        get() = itemType.isAbstract || containerClass.isAbstract

    /**
     * True if this entity corresponds to a primitive type
     */
    override val isBuiltin: Boolean
        get() = itemType.isBuiltin

    override val hasSubtypes: Boolean
        get() = containerClass.hasDescendants || itemType.hasSubtypes

    /**
     * True if there is any occurrence of [aGenTypeName] in the type structure
     */
    override fun hasFormalGenericType(aGenTypeName: String): Boolean {
        return itemType.hasFormalGenericType(aGenTypeName)
    }

    // ------------ Factory ------------

    /**
     * Create a copy of this type object
     */
    override fun createDuplicate(): BmmType {
        return BmmContainerType(itemType.createDuplicate() as BmmUnitaryType, containerClass)
    }

    // ------------ Modification ------------

    /**
     * Substitute any occurrence of [aGenTypeName] in the type structure with [aSubType]
     */
    override fun substituteFormalGenericType(aGenTypeName: String, aSubType: BmmType) {
        if (aSubType is BmmEffectiveType) {
            when {
                itemType is BmmParameterType && (itemType as BmmParameterType).name == aGenTypeName -> {
                    itemType = aSubType
                }
                itemType is BmmGenericType -> {
                    (itemType as BmmGenericType).substituteFormalGenericType(aGenTypeName, aSubType)
                }
            }
        }
    }
}
