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
    lateinit var definition: BmmVariable

    // ------------ Status Report ------------

    override val isResolved: Boolean
        get() = ::definition.isInitialized

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the variable definition.
     */
    override fun evalType(): BmmType = narrowedType ?: definition.bmmType

}
