package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.type.BmmContainerType
import org.splashform.bmmModel.metaModel.type.BmmPropertySignature
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.grammarUtils.model.MultiplicityInterval

/**
 * Abstract idea of a property definition within a class definition.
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
     * True if this property can be null at execution time.
     * May be interpreted as optionality in subtypes.
     */
    var isNullable: Boolean = isNullableFlag


    /**
     * True if this property represents a logical reference to another
     * entity, rather than a sub-part of this entity. Defaults to false.
     */
    var isReference: Boolean = false

    /**
     * Interval form of 0..1, 1..1 etc, generated from isNullable
     */
    val existence: MultiplicityInterval
        get() = if (isNullable)
            MultiplicityInterval.makeBounded(0, 1)
        else
            MultiplicityInterval.makePoint(1)

    /**
     * Return the effective child object multiplicity of the property definition.
     * By default, the same as `existence`; override in descendants.
     */
    override val objectMultiplicity: MultiplicityInterval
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
        get() {
            val typeSym: String = if (isNullable) BmmSyntaxDefinitions.TYPE_DELIMITER_NULLABLE else BmmSyntaxDefinitions.TYPE_DELIMITER
            return "$name $typeSym ${bmmType.typeSignature}"
        }

    override fun signatureTypeAssociatedClass (formatterFunc: (BmmClass) -> String): String {
        return "$name${BmmSyntaxDefinitions.TYPE_DELIMITER} ${bmmType.typeSignatureAssociatedClass(formatterFunc)}"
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

}
