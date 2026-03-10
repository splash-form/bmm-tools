package elModel.reference

import bmmModel.feature.BmmVariable
import bmmModel.feature.BmmWritableVariable
import bmmModel.type.BmmType

/**
 * Expression meta-type for references to writable variables, i.e. local
 * variables and routine parameters with 'out' or 'inout' direction.
 */
class ElWritableVariableRef(name: String): ElVariableRef(name) {

    // ------------ Status Report ------------

    override val isWritable: Boolean
        get() = true

}
