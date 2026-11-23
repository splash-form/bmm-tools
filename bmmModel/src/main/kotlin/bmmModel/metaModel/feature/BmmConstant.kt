package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.elModel.expression.ElExpression

/**
 * BMM class representing meta-type of programming constants A constant is defined as
 * a static (singleton, readonly) feature whose value is created by a generator expression,
 * which may be as simple as a String or Integer value, or may be more complex. The expression
 * may not refer to features of any class, other than other constants, or functions with no
 * dependence on class features other than constants.
 */
class BmmConstant(name: String, documentation: String, aBmmType: BmmType, expression: ElExpression):
    BmmStatic (name, documentation, aBmmType)
{
    // copy constructor
    constructor(other: BmmConstant, substType: BmmType):
            this(other.name, other.documentation, substType, other.generator) {
        scope = other.scope
    }

    /**
     * Generator expression of this constant.
     */
    var generator: ElExpression = expression
}