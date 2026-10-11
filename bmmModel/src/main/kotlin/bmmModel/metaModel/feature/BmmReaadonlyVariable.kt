package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * Parent of meta-types for readonly variables within the scope of a routine.
 */
abstract class BmmReadonlyVariable(name: String, aBmmType: BmmType): BmmVariable(name, aBmmType)
{

}
