package bmmModel.feature

import bmmModel.type.BmmType

class BmmSelf(aBmmType: BmmType): BmmReadonlyVariable(SELF_VARIABLE_NAME, aBmmType) {

    override val name: String
        get() = SELF_VARIABLE_NAME

    companion object {
        const val SELF_VARIABLE_NAME = "Self"
    }
}