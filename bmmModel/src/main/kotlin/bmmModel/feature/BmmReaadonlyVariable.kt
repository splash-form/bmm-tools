package bmmModel.feature

import bmmModel.type.BmmType

/**
 * Abstract form of a variable within the scope of a routine.
 */
abstract class BmmReadonlyVariable(name: String, aBmmType: BmmType): BmmVariable(name, aBmmType)
{

}
