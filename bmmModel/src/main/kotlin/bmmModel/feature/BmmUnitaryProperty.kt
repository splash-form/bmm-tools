package bmmModel.feature

import bmmModel.type.BmmUnitaryType

/**
 * Abstract idea of a property definition of a unitary type within a class definition.
 *
 * Converted from Eiffel BMM_UNITARY_PROPERTY class.
 */
class BmmUnitaryProperty : BmmProperty {

    // ------------ Initialisation ------------

    constructor(
        aName: String,
        aDoc: String,
        aBmmType: BmmUnitaryType,
        isNullableFlag: Boolean,
        isImInfrastructureFlag: Boolean,
        isImRuntimeFlag: Boolean
    ) : super(aName, aDoc, aBmmType, isNullableFlag, isImInfrastructureFlag, isImRuntimeFlag)

    constructor(other: BmmUnitaryProperty) : super(other)

    constructor(other: BmmProperty, aBmmType: BmmUnitaryType) : super(other, aBmmType)

    // ------------ Access ------------

    /**
     * Get the type as a BmmUnitaryType
     */
    val unitaryBmmType: BmmUnitaryType
        get() = bmmType as BmmUnitaryType

    // ------------ Factory ------------

    override fun createDuplicate(): BmmProperty {
        return BmmUnitaryProperty(this)
    }
}
