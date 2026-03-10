package bmmModel.value

import bmmModel.type.BmmSimpleType

/**
 * Instance value for primitive types.
 */
abstract class BmmPrimitiveValue(aValueLiteral: String) : BmmLiteralValue<BmmSimpleType>(aValueLiteral) {

}
