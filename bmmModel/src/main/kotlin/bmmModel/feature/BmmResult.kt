package bmmModel.feature

class BmmResult: BmmVariable(RESULT_VARIABLE_NAME) {

    override val name: String
        get() = RESULT_VARIABLE_NAME

    companion object {
        const val RESULT_VARIABLE_NAME = "Result"
    }
}