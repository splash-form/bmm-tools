package org.splashform.elModel.expression

import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.bmmModel.metaModel.value.BmmLiteralValue

/**
 * Expression meta-type for literal values, e.g. integers, strings, etc.
 */
class ElLiteral(value: BmmLiteralValue<out BmmType>): ElSimple() {

    /**
     * The literal value.
     */
    val value: BmmLiteralValue<out BmmType> = value

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the literal value.
     */
    override fun evalType(): BmmType = value.bmmType

    override fun toString(): String {
        return value.toString()
    }
}
