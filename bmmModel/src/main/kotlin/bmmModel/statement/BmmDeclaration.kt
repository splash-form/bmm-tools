package org.splashform.bmmModel.statement

import org.splashform.bmmModel.type.BmmType
import org.splashform.elModel.expression.ElExpression
import org.splashform.elModel.expression.ElValueGenerator

/**
 * Statement type representing declaration of a variable.
 */
class BmmDeclaration(name: String, type: BmmType) : BmmSimpleStatement() {

    // ------------ Access ------------

    /**
     * Variable name.
     */
    var name: String = name ;

    /**
     * The declared type of the variable.
     */
    var type: BmmType = type

}
