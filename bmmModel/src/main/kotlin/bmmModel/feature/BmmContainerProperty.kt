package bmmModel.feature

import bmmModel.definitions.BmmDefinitions
import bmmModel.type.BmmContainerType
import utils.MultiplicityInterval

/**
 * Subtype of BMM_PROPERTY that represents a container type based on one of the
 * inbuilt types List<>, Set<>, Array<>.
 *
 * Converted from Eiffel BMM_CONTAINER_PROPERTY class.
 */
open class BmmContainerProperty(aName: String, aDoc: String, aType: BmmContainerType, isNullableFlag: Boolean):
    BmmProperty(aName, aDoc, aType, isNullableFlag)
{

    // ------------ Initialisation ------------

    constructor(other: BmmContainerProperty) :
            this(other.name, other.documentation, other.containerBmmType, other.isContainer)

    constructor(other: BmmContainerProperty, aBmmType: BmmContainerType) :
            this(other.name, other.documentation, aBmmType, other.isContainer)

    // ------------ Identification ------------

    override val displayName: String
        get() = "$name: ${containerBmmType.containerClass.name}${BmmDefinitions.GENERIC_LEFT_DELIM}${BmmDefinitions.GENERIC_RIGHT_DELIM}"

    // ------------ Access ------------

    /**
     * Formal meta-type of this attribute as BmmContainerType.
     */
    val containerBmmType: BmmContainerType
        get() = bmmType as BmmContainerType

    /**
     * Return the effective child object multiplicity of the property definition.
     * Multiplicity is computed as the possible numeric range of child instances
     * under this property at run time, i.e. 0 .. cardinality.upper.
     */
    override val objectMultiplicity: MultiplicityInterval
        get() = MultiplicityInterval.makeUpperUnbounded(0)

    // ------------ Factory ------------

    override fun createDuplicate(): BmmProperty {
        val copy = BmmContainerProperty(this)
        return copy
    }
}
