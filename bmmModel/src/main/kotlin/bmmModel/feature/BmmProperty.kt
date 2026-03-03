package bmmModel.feature

import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmClass
import bmmModel.type.BmmContainerType
import bmmModel.type.BmmPropertySignature
import bmmModel.type.BmmType
import utils.MultiplicityInterval

/**
 * Abstract idea of a property definition within a class definition.
 *
 * Converted from Eiffel BMM_PROPERTY class.
 */
abstract class BmmProperty(name: String, documentation: String, aBmmType: BmmType, isNullableFlag: Boolean) :
    BmmInstantiable(name, documentation, aBmmType)
{

    // ------------ Initialisation ------------
        // Copy constructor
    protected constructor(other: BmmProperty) :
            this(other.name, other.documentation, other.bmmType, other.isNullable)

    protected constructor(other: BmmProperty, aBmmType: BmmType) :
            this(other.name, other.documentation, aBmmType, other.isNullable)

    // ------------ Identification ------------

    /**
     * Name of this attribute to display in screen form, grid etc
     */
    open val displayName: String
        get() = name

    // ------------ Access ------------


    /**
     * True if this element can be null at execution time.
     * May be interpreted as optionality in subtypes.
     */
    var isNullable: Boolean = isNullableFlag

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
    override val signatureString: String
        get() = "$name${BmmDefinitions.TYPE_DELIMITER} ${bmmType.typeSignature}"

    override fun signatureTypeAssociatedClass (func: (BmmClass) -> String): String {
        return "$name${BmmDefinitions.TYPE_DELIMITER} ${bmmType.typeSignatureAssociatedClass(func)}"
    }

    // ------------ Status Report ------------

    /**
     * True if this property is mandatory (existence = 1..1)
     */
    val isMandatory: Boolean
        get() = !isNullable

    /**
     * True if type is a container type
     */
    val isContainer: Boolean
        get() = bmmType is BmmContainerType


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

}
