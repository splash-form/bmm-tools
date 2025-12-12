package bmmModel.type

import bmmModel.metaType.BmmFunctionType

class BmmPropertySignature(aResultType: BmmType): BmmSignature(aResultType) {

    override fun createDuplicate(): BmmType {
        return BmmPropertySignature(resultType.createDuplicate())
    }

    companion object {
        const val VALUE_META_TYPE_NAME = "Property"
    }
}