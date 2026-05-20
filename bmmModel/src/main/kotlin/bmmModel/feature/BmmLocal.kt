package bmmModel.feature

import bmmModel.type.BmmType

/**
 * BMM meta-type representing a local variable within the scope of a routine.
 */
class BmmLocal(name: String, aBmmType: BmmType) : BmmWritableVariable(name, aBmmType)
