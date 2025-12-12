package bmmModel.feature

class BmmSelf: BmmVariable(SELF_VARIABLE_NAME) {

    override val name: String
        get() = SELF_VARIABLE_NAME

    companion object {
        const val SELF_VARIABLE_NAME = "Self"
    }
}