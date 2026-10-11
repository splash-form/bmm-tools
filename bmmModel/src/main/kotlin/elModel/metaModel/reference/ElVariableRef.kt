package org.splashform.elModel.reference

import org.splashform.bmmModel.metaModel.feature.BmmVariable
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.elModel.expression.ElValueGenerator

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

}
