package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * BMM meta-type of the special Result variable that is automatically available
 * within any function declaration, and whose type is the return type of the
 * function.
 */
class BmmResult(aBmmType: BmmType): BmmWritableVariable(RESULT_VARIABLE_NAME, aBmmType) {

    override val name: String
        get() = RESULT_VARIABLE_NAME

    companion object {
        const val RESULT_VARIABLE_NAME = "Result"
    }
}