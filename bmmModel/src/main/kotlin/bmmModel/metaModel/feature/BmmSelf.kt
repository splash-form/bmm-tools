package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * BMM meta-type of the special variable 'Self', that represents the current object, and
 * is available within any routine scope.
 */
class BmmSelf(aBmmType: BmmType): BmmReadonlyVariable(SELF_VARIABLE_NAME, aBmmType) {

    override val name: String
        get() = SELF_VARIABLE_NAME

    companion object {
        const val SELF_VARIABLE_NAME = "Self"
    }
}