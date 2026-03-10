package bmmModel.feature

import bmmModel.type.BmmType

class BmmConstant(name: String, documentation: String, aBmmType: BmmType):
    BmmStatic (name, documentation, aBmmType)
{
    constructor(other: BmmConstant, substType: BmmType):
            this(other.name, other.documentation, substType) {
    }
}