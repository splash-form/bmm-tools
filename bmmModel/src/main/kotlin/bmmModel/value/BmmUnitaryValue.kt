package org.splashform.bmmModel.value

import org.splashform.bmmModel.type.BmmUnitaryType

/**
 * Meta-type for a value of a unitary meta-type.
 */
abstract class BmmUnitaryValue<T : BmmUnitaryType>(aValueLiteral: String) : BmmLiteralValue<T>(aValueLiteral)
