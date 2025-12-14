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
open class BmmContainerProperty : BmmProperty {

    // ------------ Initialisation ------------

    constructor(
        aName: String,
        aDoc: String,
        aType: BmmContainerType,
        isNullableFlag: Boolean,
        isImInfrastructureFlag: Boolean,
        isImRuntimeFlag: Boolean
    ) : super(aName, aDoc, aType, isNullableFlag, isImInfrastructureFlag, isImRuntimeFlag) {
        _cardinality = MultiplicityInterval.makeOpen()
    }

    constructor(other: BmmContainerProperty) : super(other) {
        _cardinality = other._cardinality.copy()
    }

    constructor(other: BmmContainerProperty, aBmmType: BmmContainerType) : super(other, aBmmType) {
        _cardinality = other._cardinality.copy()
    }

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
     * Cardinality of this container property.
     */
    private var _cardinality: MultiplicityInterval = MultiplicityInterval.makeOpen()
    val cardinality: MultiplicityInterval
        get() = _cardinality

    /**
     * Return the effective child object multiplicity of the property definition.
     * Multiplicity is computed as the possible numeric range of child instances
     * under this property at run time, i.e. 0 .. cardinality.upper.
     */
    override val objectMultiplicity: MultiplicityInterval
        get() = if (cardinality.upperUnbounded) {
            MultiplicityInterval.makeUpperUnbounded(0)
        } else {
            MultiplicityInterval.makeBounded(0, cardinality.upper ?: 0)
        }

    // ------------ Modification ------------

    fun setCardinality(aCardinality: MultiplicityInterval) {
        _cardinality = aCardinality
    }

    // ------------ Factory ------------

    override fun createDuplicate(): BmmProperty {
        val copy = BmmContainerProperty(this)
        return copy
    }
}
