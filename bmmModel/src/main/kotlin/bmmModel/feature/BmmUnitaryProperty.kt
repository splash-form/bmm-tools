package bmmModel.feature

import bmmModel.type.BmmUnitaryType

/**
 * Abstract idea of a property definition of a unitary type within a class definition.
 *
 * Converted from Eiffel BMM_UNITARY_PROPERTY class.
 */
class BmmUnitaryProperty(aName: String, aDoc: String, aBmmType: BmmUnitaryType, isNullableFlag: Boolean) :
    BmmProperty(aName, aDoc, aBmmType, isNullableFlag)
{

    // ------------ Initialisation ------------

    constructor(other: BmmUnitaryProperty) :
               this (other.name, other.documentation, other.unitaryBmmType, other.isNullable)

    constructor(other: BmmProperty, aBmmType: BmmUnitaryType) :
            this (other.name, other.documentation, aBmmType, other.isNullable)

    // ------------ Access ------------

    /**
     * Get the type as a BmmUnitaryType
     */
    val unitaryBmmType: BmmUnitaryType
        get() = bmmType as BmmUnitaryType

    // ------------ Factory ------------

    override fun createDuplicate(): BmmUnitaryProperty {
        return BmmUnitaryProperty(this)
    }
}
