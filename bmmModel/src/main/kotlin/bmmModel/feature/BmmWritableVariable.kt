package bmmModel.feature

import bmmModel.type.BmmType

/**
 * Abstract form of a variable within the scope of a routine.
 */
abstract class BmmWritableVariable(name: String, aBmmType: BmmType): BmmVariable(name, aBmmType)
{

}
