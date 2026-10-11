package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * BMM meta-type representing a local variable within the scope of a routine.
 */
class BmmLocal(name: String, aBmmType: BmmType) : BmmWritableVariable(name, aBmmType)
