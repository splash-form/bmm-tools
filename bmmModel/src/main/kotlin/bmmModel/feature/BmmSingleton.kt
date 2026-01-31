package bmmModel.feature

import bmmModel.type.BmmType

class BmmSingleton(name: String, documentation: String, aBmmType: BmmType):
    BmmStatic(name, documentation, aBmmType)
{
    constructor(other: BmmSingleton, substType: BmmType):
            this(other.name, other.documentation, substType) {
    }
}