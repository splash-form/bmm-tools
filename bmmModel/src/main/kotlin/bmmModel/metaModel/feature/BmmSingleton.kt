package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * BMM meta-type of singleton feature of a class. A singleton can produce an instance of
 * any type as its result, and uses a normal routine definition to do so, except that it
 * may not depend on non-static members of any class. It is computed once only at the
 * time of first calling.
 */
class BmmSingleton(name: String, documentation: String, aBmmType: BmmType):
    BmmStatic(name, documentation, aBmmType)
{
    constructor(other: BmmSingleton, substType: BmmType):
            this(other.name, other.documentation, substType) {
                scope = other.scope
    }
}