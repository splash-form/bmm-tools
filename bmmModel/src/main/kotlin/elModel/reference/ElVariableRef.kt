package elModel.reference

import bmmModel.feature.BmmVariable
import bmmModel.type.BmmType
import elModel.expression.ElValueGenerator

/**
 * Abstract expression meta-type for references to variables.
 */
abstract class ElVariableRef (name: String) : ElValueGenerator(name) {

    /**
     * The BMM variable definition this expression refers to.
     */
    open lateinit var definition: BmmVariable

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the variable definition.
     */
    override fun evalType(): BmmType = definition.bmmType

    override fun toString(): String {
        return name
    }
}
