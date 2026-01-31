package bmmModel.feature

import bmmModel.definitions.BmmDefinitions
import bmmModel.type.BmmPropertySignature
import bmmModel.type.BmmType

abstract class BmmStatic(name: String, documentation: String, aBmmType: BmmType):
    BmmInstantiable(name, documentation, aBmmType)
{
    override val signature: BmmPropertySignature = BmmPropertySignature(bmmType)

    override val signatureString: String
        get() = "$name${BmmDefinitions.TYPE_DELIMITER}${bmmType.typeSignature}"
}