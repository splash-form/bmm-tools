package elModel.expression

import bmmModel.type.BmmType
import bmmModel.value.BmmLiteralValue

/**
 * Expression meta-type for literal values, e.g. integers, strings, etc.
 *
 * Converted from EL_LITERAL class.
 */
class ElLiteral(value: BmmLiteralValue<BmmType>): ElSimple() {

    /**
     * The literal value.
     */
    val value: BmmLiteralValue<BmmType> = value

    // ------------ Access ------------

    /**
     * Effective type of this expression, obtained from the literal value.
     */
    override fun evalType(): BmmType = value.bmmType
}
