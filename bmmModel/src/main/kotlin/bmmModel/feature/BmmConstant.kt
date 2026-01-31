package bmmModel.feature

import bmmModel.definitions.BmmDefinitions
import bmmModel.feature.BmmFunction
import bmmModel.feature.BmmRoutine
import bmmModel.type.BmmParameterType
import bmmModel.type.BmmPropertySignature
import bmmModel.type.BmmSignature
import bmmModel.type.BmmType

class BmmConstant(name: String, documentation: String, aBmmType: BmmType):
    BmmStatic (name, documentation, aBmmType)
{
    constructor(other: BmmConstant, substType: BmmType):
            this(other.name, other.documentation, substType) {
    }
}