package bmmModel.value

import bmmModel.type.BmmUnitaryType

/**
 * Instance value for unitary types.
 *
 * Converted from Eiffel BMM_UNITARY_VALUE class.
 */
abstract class BmmUnitaryValue<T : BmmUnitaryType>(aValueLiteral: String) : BmmLiteralValue<T>(aValueLiteral)
