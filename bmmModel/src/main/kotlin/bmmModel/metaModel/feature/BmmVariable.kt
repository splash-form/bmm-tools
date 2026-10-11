package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.model.BmmFormalElement
import org.splashform.bmmModel.metaModel.type.BmmPropertySignature
import org.splashform.bmmModel.metaModel.type.BmmSignature
import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * Abstract parent meta-type of a variable within the scope of a routine.
 */
abstract class BmmVariable(name: String, aBmmType: BmmType):
    BmmFormalElement(name, "", aBmmType)
{
    // ------------ Access ------------

    // Scope is commented out in the Eiffel source
    // var scope: BmmRoutine? = null

    override val signature: BmmSignature
        get() = BmmPropertySignature(bmmType)

    override val signatureString: String
        get() = "$name${BmmSyntaxDefinitions.TYPE_DELIMITER} ${bmmType.typeSignature}"

    override fun signatureTypeAssociatedClass (formatterFunc: (BmmClass) -> String): String {
        return "$name${BmmSyntaxDefinitions.TYPE_DELIMITER} ${bmmType.typeSignatureAssociatedClass(formatterFunc)}"
    }

}
