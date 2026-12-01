package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * BMM meta-type of the special variable `super` heading a chain of feature references
 * (`super.type_signature`): the current object, as an instance of an ancestor of its class (of
 * type [aBmmType]), so that the features referred to are those of the ancestor, not their
 * redefinitions in the class.
 */
class BmmSuper(aBmmType: BmmType): BmmReadonlyVariable(SUPER_VARIABLE_NAME, aBmmType) {

    override val name: String
        get() = SUPER_VARIABLE_NAME

    companion object {
        const val SUPER_VARIABLE_NAME = "super"
    }
}
