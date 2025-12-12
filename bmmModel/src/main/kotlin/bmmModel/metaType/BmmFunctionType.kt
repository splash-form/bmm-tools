package bmmModel.metaType

import bmmModel.metaType.BmmSignature

class BmmFunctionType(resultType: BmmType): BmmSignature(resultType) {

    companion object {
        const val nameVal: String = "Function"
    }

}