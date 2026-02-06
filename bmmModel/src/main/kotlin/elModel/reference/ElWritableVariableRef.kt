package elModel.reference

import bmmModel.feature.BmmVariable
import bmmModel.feature.BmmWritableVariable
import bmmModel.type.BmmType

/**
 * Expression meta-type for references to writable variables, i.e. local
 * variables and routine parameters with 'out' or 'inout' direction.
 *
 * Converted from EL_WRITABLE_VARIABLE class.
 */
class ElWritableVariableRef(definition: BmmWritableVariable): ElVariableRef(definition) {

    /**
     * The BMM variable definition this expression refers to.
     */
    override val definition: BmmWritableVariable = definition

    // ------------ Status Report ------------

    override val isWritable: Boolean
        get() = true

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the variable definition.
     */
    override fun evalType(): BmmType = definition.bmmType
}
