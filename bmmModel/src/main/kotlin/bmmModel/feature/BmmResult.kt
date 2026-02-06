package bmmModel.feature

import bmmModel.type.BmmType

class BmmResult(aBmmType: BmmType): BmmWritableVariable(RESULT_VARIABLE_NAME, aBmmType) {

    override val name: String
        get() = RESULT_VARIABLE_NAME

    companion object {
        const val RESULT_VARIABLE_NAME = "Result"
    }
}