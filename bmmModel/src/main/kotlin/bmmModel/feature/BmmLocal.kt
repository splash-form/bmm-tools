package org.splashform.bmmModel.feature

import org.splashform.bmmModel.type.BmmType

/**
 * BMM meta-type representing a local variable within the scope of a routine.
 */
class BmmLocal(name: String, aBmmType: BmmType) : BmmWritableVariable(name, aBmmType)
