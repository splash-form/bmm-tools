package bmmModel.value

import bmmModel.type.BmmSimpleType

/**
 * Meta-type for a value of a builtin type.
 */
abstract class BmmPrimitiveValue(aValueLiteral: String) : BmmLiteralValue<BmmSimpleType>(aValueLiteral) {

}
