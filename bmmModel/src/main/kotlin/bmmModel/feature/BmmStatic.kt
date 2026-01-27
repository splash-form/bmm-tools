package bmmModel.feature

import bmmModel.definitions.BmmDefinitions
import bmmModel.type.BmmPropertySignature

abstract class BmmStatic(name: String, documentation: String): BmmInstantiable(name, documentation) {

    override val signature: BmmPropertySignature = BmmPropertySignature(bmmType)

    override val signatureString: String
        get() = "$name${BmmDefinitions.TYPE_DELIMITER}${bmmType.typeSignature}"

}