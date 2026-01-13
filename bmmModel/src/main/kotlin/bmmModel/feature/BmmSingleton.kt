package bmmModel.feature

import bmmModel.type.BmmType

class BmmSingleton: BmmStatic {

    constructor(name: String,
                documentation: String,
                aBmmType: BmmType
    ): super (name, documentation) {
        assignBmmType(aBmmType)
        isNullable = false
    }

    constructor(other: BmmSingleton, substType: BmmType):
            this(other.name, other.documentation, substType) {
    }
}