package bmmModel.feature

import bmmModel.definitions.BmmDefinitions
import bmmModel.feature.BmmResult.Companion.RESULT_VARIABLE_NAME
import bmmModel.model.BmmFormalElement
import bmmModel.type.BmmPropertySignature
import bmmModel.type.BmmSignature
import bmmModel.type.BmmType

/**
 * Abstract form of a variable within the scope of a routine.
 */
abstract class BmmWritableVariable(name: String, aBmmType: BmmType): BmmVariable(name, aBmmType)
{

}
