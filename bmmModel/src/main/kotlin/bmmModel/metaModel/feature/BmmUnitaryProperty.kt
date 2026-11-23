package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.type.BmmUnitaryType

/**
 * Abstract idea of a property definition of a unitary type within a class definition.
 */
class BmmUnitaryProperty(aName: String, aDoc: String, aBmmType: BmmUnitaryType, isNullableFlag: Boolean) :
    BmmProperty(aName, aDoc, aBmmType, isNullableFlag)
{

    // ------------ Initialisation ------------

    constructor(other: BmmUnitaryProperty) :
               this (other.name, other.documentation, other.unitaryBmmType, other.isNullable) {
                   scope = other.scope
               }

    constructor(other: BmmProperty, aBmmType: BmmUnitaryType) :
            this (other.name, other.documentation, aBmmType, other.isNullable) {
                scope = other.scope
            }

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
