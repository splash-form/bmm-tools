package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.metaModel.type.BmmSimpleType

/**
 * Meta-type for a value of a builtin type.
 */
abstract class BmmPrimitiveValue(aValueLiteral: String) : BmmLiteralValue<BmmSimpleType>(aValueLiteral) {

}
