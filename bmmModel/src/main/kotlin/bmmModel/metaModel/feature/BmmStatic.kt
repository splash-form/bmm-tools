package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.type.BmmPropertySignature
import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * Parent meta-type of BMM static features, which are defined to be readonly singletons within
 * a class scope.
 */
abstract class BmmStatic(name: String, documentation: String, aBmmType: BmmType):
    BmmInstantiable(name, documentation, aBmmType)
{
    override val signature: BmmPropertySignature = BmmPropertySignature(bmmType)

    override val signatureString: String
        get() = "$name${BmmSyntaxDefinitions.TYPE_DELIMITER}${bmmType.typeSignature}"

    override fun signatureTypeAssociatedClass (formatterFunc: (BmmClass) -> String): String {
        return "$name${BmmSyntaxDefinitions.TYPE_DELIMITER} ${bmmType.typeSignatureAssociatedClass(formatterFunc)}"
    }
}