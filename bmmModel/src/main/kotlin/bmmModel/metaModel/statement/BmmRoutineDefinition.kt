package org.splashform.bmmModel.metaModel.statement

import org.splashform.bmmModel.metaModel.feature.BmmLocal

/**
 * Class representing a regular inline routine definition, i.e. 'code'.
 */
class BmmRoutineDefinition: BmmRoutineSpecification() {

    /**
     * Local variables of the routine, if there is a body defined.
     */
    val locals : List<BmmLocal> = mutableListOf()

    val body: MutableList<BmmStatement> = mutableListOf()

    fun addStatement(statement: BmmStatement) {body.add(statement)}

}