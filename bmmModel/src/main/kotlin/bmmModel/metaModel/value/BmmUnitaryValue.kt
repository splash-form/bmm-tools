package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.metaModel.type.BmmUnitaryType

/**
 * Meta-type for a value of a unitary meta-type.
 */
abstract class BmmUnitaryValue<T : BmmUnitaryType>(aValueLiteral: String) : BmmLiteralValue<T>(aValueLiteral)
