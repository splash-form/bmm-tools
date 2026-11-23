package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.type.BmmContainerType
import org.splashform.grammarUtils.model.MultiplicityInterval

/**
 * Subtype of BmmProperty that represents the meta-type of a container property, i.e.
 * a property whose types is based on one of the inbuilt types List<>, Set<>, Array<>.
 */
open class BmmContainerProperty(aName: String, aDoc: String, aType: BmmContainerType, isNullableFlag: Boolean):
    BmmProperty(aName, aDoc, aType, isNullableFlag)
{

    // ------------ Initialisation ------------

    constructor(other: BmmContainerProperty) :
            this(other.name, other.documentation, other.containerBmmType, other.isContainer) {
                scope = other.scope
            }

    constructor(other: BmmContainerProperty, aBmmType: BmmContainerType) :
            this(other.name, other.documentation, aBmmType, other.isContainer) {
                scope = other.scope
            }

    // ------------ Identification ------------

    /**
     * Dipslayable form of name, typically something like:
     *     employees: List<Person>
     */
    override val displayName: String
        get() = "$name: ${containerBmmType.containerClass.name}${BmmSyntaxDefinitions.GENERIC_LEFT_DELIM}${BmmSyntaxDefinitions.GENERIC_RIGHT_DELIM}"

    // ------------ Access ------------

    /**
     * Formal meta-type of the type of this property as a BmmContainerType.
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

    /**
     * Create a duplicate of this object.
     */
    override fun createDuplicate(): BmmProperty {
        val copy = BmmContainerProperty(this)
        return copy
    }
}
