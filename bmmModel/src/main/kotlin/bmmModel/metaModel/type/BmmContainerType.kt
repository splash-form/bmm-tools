package org.splashform.bmmModel.metaModel.type

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaModel.feature.BmmFeature
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.grammarUtils.model.MultiplicityInterval


/**
 * Meta-type that specifies linear containers with a generic parameter corresponding
 * to the type of contained item, and whose container type is a generic type such as
 * `List<T>`, `Set<T>` etc..
 */
open class BmmContainerType(itemType: BmmUnitaryType, aContainerClass: BmmGenericClass) : BmmType() {

    // ------------ Access ------------

    /**
     * The container item type
     */
    var itemType: BmmUnitaryType = itemType
        private set

    /**
     * The type of the container. This converts to the root_type in BmmGenericType
     */
    val containerClass: BmmGenericClass = aContainerClass

    // ------------ Identification ------------

    /**
     * Formal name of the type in the form "Container<V>"
     */
    override val typeName: String
        get() = "${containerClass.name}${BmmSyntaxDefinitions.GENERIC_LEFT_DELIM}${itemType.typeName}${BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM}"

    /**
     * Name of base generator class, i.e. excluding any generic parts if present
     */
    override val typeBaseName: String
        get() = containerClass.name

    override fun typeSignatureAssociatedClass (formatterFunc: (BmmClass) -> String): String {
        return "${formatterFunc(containerClass)}${BmmSyntaxDefinitions.GENERIC_LEFT_DELIM}${itemType.typeSignatureAssociatedClass(formatterFunc)}${BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM}"
    }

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
     * List of all features defined by this entity
     */
    override val features: Map<String, BmmFeature>
        get() = itemType.features

    override val flatFeatures: Map<String, BmmFeature>
        get() = itemType.flatFeatures

    /**
     * Return the effective child object multiplicity of the type,
     * which is by default mandatory (i.e. non-void) for Bmm types
     * For BmmProperties, existence can be optional.
     */
    override val multiplicity: MultiplicityInterval
        get() = MultiplicityInterval.makeUpperUnbounded(1)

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
        get() = containerClass.hasDescendants() || itemType.hasSubtypes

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
