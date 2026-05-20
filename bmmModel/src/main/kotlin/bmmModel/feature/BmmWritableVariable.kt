package bmmModel.feature

import bmmModel.type.BmmType

/**
 * Abstract parent meta-type of writable variables within the scope of a routine.
 */
abstract class BmmWritableVariable(name: String, aBmmType: BmmType): BmmVariable(name, aBmmType)
{

}
