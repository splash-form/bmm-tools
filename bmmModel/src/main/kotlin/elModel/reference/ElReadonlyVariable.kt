package elModel.reference

import bmmModel.feature.BmmVariable
import bmmModel.type.BmmType

/**
 * Expression meta-type for references to read-only variables, i.e. routine
 * parameters with 'in' direction.
 *
 * Converted from EL_READONLY_VARIABLE class.
 */
class ElReadonlyVariable(definition: BmmVariable): ElVariable() {

    /**
     * The BMM variable definition this expression refers to.
     */
    val definition: BmmVariable = definition

    // ------------ Status Report ------------

    override val isWritable: Boolean
        get() = false

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the variable definition.
     */
    override fun evalType(): BmmType = definition.bmmType
}
