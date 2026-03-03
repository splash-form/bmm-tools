package bmmModel.feature

import bmmModel.definitions.BmmDefinitions
import bmmModel.feature.BmmResult.Companion.RESULT_VARIABLE_NAME
import bmmModel.metaClass.BmmClass
import bmmModel.model.BmmFormalElement
import bmmModel.type.BmmPropertySignature
import bmmModel.type.BmmSignature
import bmmModel.type.BmmType

/**
 * Abstract form of a variable within the scope of a routine.
 *
 * Converted from Eiffel BMM_VARIABLE class.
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
        get() = "$name${BmmDefinitions.TYPE_DELIMITER} ${bmmType.typeSignature}"

    override fun signatureTypeAssociatedClass (func: (BmmClass) -> String): String {
        return "$name${BmmDefinitions.TYPE_DELIMITER} ${bmmType.typeSignatureAssociatedClass(func)}"
    }

}
