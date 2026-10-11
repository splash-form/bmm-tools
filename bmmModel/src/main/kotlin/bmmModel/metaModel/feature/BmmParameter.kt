package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * BMM meta-type of a call parameter referenceable within the scope of a routine.
 */
class BmmParameter(name: String, aBmmType: BmmType) : BmmReadonlyVariable(name, aBmmType) {

    // ------------ Access ------------

    /**
     * Direction of the parameter (in, out, inout).
     */
    var direction: BmmParameterDirection = BmmParameterDirection.IN
}
