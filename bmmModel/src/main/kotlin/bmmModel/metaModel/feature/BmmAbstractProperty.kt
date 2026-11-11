package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmEntity.Companion.ENTITY_CATEGORY_AXIS_DELIMITER
import org.splashform.bmmModel.metaModel.model.BmmFormalElement
import org.splashform.bmmModel.metaModel.type.BmmPropertySignature
import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * Special meta-type for abstract properties, meaning features that have a property signature,
 * but for which stored or computed representation is not known. Thus, allows a signature to be
 * stated in an inheritance hierarchy, with descendants committing to stord or computed form,
 * by redefining as a normal property or else an argumentless function.
 */
class BmmAbstractProperty(name: String, documentation: String, aBmmType: BmmType) :
    BmmFeature(name, documentation, aBmmType)
{
    // ------------ Access ------------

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
            return "$name ${BmmSyntaxDefinitions.TYPE_DELIMITER} ${bmmType.typeSignature}"
        }

    override fun signatureTypeAssociatedClass (formatterFunc: (BmmClass) -> String): String {
        return "$name${BmmSyntaxDefinitions.TYPE_DELIMITER} ${bmmType.typeSignatureAssociatedClass(formatterFunc)}"
    }

    /**
     * String name of pixmap for attribute
     */
    override val entityCategory: String
        get() = buildString {
            append("${this@BmmAbstractProperty::class.simpleName!!}$ENTITY_CATEGORY_AXIS_DELIMITER${objectMultiplicity.asQuantifierText()}")
        }

    // ------------ Status Report ------------


    // ------------ Modification ------------


}
