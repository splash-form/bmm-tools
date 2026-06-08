package org.splashform.bmmModel.type

import org.splashform.bmmModel.type.BmmFunctionType

/**
 * BMM meta-type of a property signature.
 */
class BmmPropertySignature(aResultType: BmmType): BmmSignature(aResultType) {

    // ------------ Identification ------------

    override val typeBaseName: String = "Property"

    // ------------ Factory ------------

    override fun createDuplicate(): BmmType {
        return BmmPropertySignature(resultType.createDuplicate())
    }

}