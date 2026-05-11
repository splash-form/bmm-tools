package bmmModel.feature

import bmmModel.type.BmmType
import bmmModel.value.BmmLiteralValue
import elModel.expression.ElExpression

class BmmConstant(name: String, documentation: String, aBmmType: BmmType, expression: ElExpression):
    BmmStatic (name, documentation, aBmmType)
{
    // copy constructor
    constructor(other: BmmConstant, substType: BmmType):
            this(other.name, other.documentation, substType, other.generator) {
    }

    var generator: ElExpression = expression
}