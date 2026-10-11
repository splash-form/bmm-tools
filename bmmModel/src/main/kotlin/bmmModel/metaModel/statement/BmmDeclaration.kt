package org.splashform.bmmModel.metaModel.statement

import org.splashform.bmmModel.metaModel.type.BmmType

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
