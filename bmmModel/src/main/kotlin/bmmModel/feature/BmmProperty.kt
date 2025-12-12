package bmmModel.feature

import bmmModel.definitions.BmmDefinitions
import bmmModel.type.BmmContainerType
import bmmModel.type.BmmPropertySignature
import bmmModel.type.BmmSignature
import bmmModel.type.BmmType
import util.MultiplicityInterval

/**
 * Abstract idea of a property definition within a class definition.
 *
 * Converted from Eiffel BMM_PROPERTY class.
 */
abstract class BmmProperty : BmmInstantiable {

    // ------------ Initialisation ------------

    protected constructor(
        aName: String,
        aDoc: String,
        aBmmType: BmmType,
        isNullableFlag: Boolean,
        isImInfrastructureFlag: Boolean,
        isImRuntimeFlag: Boolean
    ) : super(aName, aDoc) {
        assignBmmType(aBmmType)
        isNullable = isNullableFlag
        isImInfrastructure = isImInfrastructureFlag
        isImRuntime = isImRuntimeFlag
    }

    protected constructor(other: BmmProperty) : super(other.name, other.documentation) {
        assignBmmType(other.bmmType)
        isNullable = other.isNullable
        isImInfrastructure = other.isImInfrastructure
        isImRuntime = other.isImRuntime
    }

    protected constructor(other: BmmProperty, aBmmType: BmmType) : super(other.name, other.documentation) {
        assignBmmType(aBmmType)
        isNullable = other.isNullable
        isImInfrastructure = other.isImInfrastructure
        isImRuntime = other.isImRuntime
    }

    // ------------ Identification ------------

    /**
     * Name of this attribute to display in screen form, grid etc
     */
    open val displayName: String
        get() = name

    // ------------ Access ------------

    /**
     * Interval form of 0..1, 1..1 etc, generated from isNullable
     */
    val existence: MultiplicityInterval
        get() = if (isNullable) {
            MultiplicityInterval.makeBounded(0, 1)
        } else {
            MultiplicityInterval.makePoint(1)
        }

    /**
     * Return the effective child object multiplicity of the property definition.
     * By default, the same as `existence`; override in descendants.
     */
    open val objectMultiplicity: MultiplicityInterval
        get() = existence

    /**
     * String name of pixmap for attribute
     */
    val multiplicityKeyString: String
        get() = buildString {
            append("property")
            append(".${objectMultiplicity.asQuantifierText()}")
        }

    /**
     * Signature of this feature.
     */
    override val signature: BmmPropertySignature
        get() = BmmPropertySignature( bmmType)

    /**
     * Formal signature of this element, in the form 'name: Type'
     */
    val signatureString: String
        get() = "$name${BmmDefinitions.TYPE_DELIMITER}${bmmType.typeSignature}"

    // ------------ Status Report ------------

    /**
     * True if this property is mandatory (existence = 1..1)
     */
    val isMandatory: Boolean
        get() = !isNullable

    /**
     * True if this property is info model 'infrastructure' rather than 'data'
     */
    var isImInfrastructure: Boolean = false
        private set

    /**
     * True if this property is info model 'runtime' property
     */
    var isImRuntime: Boolean = false
        private set

    /**
     * True if type is a container type
     */
    val isContainer: Boolean
        get() = bmmType is BmmContainerType

    /**
     * True if this property was synthesised due to generic substitution
     */
    var isSynthesisedGeneric: Boolean = false
        private set

    // ------------ Factory ------------

    /**
     * Create a copy of this property object
     */
    abstract fun createDuplicate(): BmmProperty

    // ------------ Comparison ------------

    /**
     * True if this property conforms to `other` such that it could be used to override it
     */
    fun bmmConformsTo(other: BmmProperty): Boolean {
        // FIXME: to be implemented
        return true
    }

    // ------------ Modification ------------

    /**
     * Set `isSynthesisedGeneric`
     */
    fun setIsSynthesisedGeneric() {
        isSynthesisedGeneric = true
    }
}
