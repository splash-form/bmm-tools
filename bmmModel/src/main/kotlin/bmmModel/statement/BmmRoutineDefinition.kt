package org.splashform.bmmModel.statement

/**
 * Class representing a regular inline routine definition, i.e. 'code'.
 */
class BmmRoutineDefinition: BmmRoutineSpecification() {

    val body: MutableList<BmmStatement> = mutableListOf()

    fun addStatement(statement: BmmStatement) {body.add(statement)}
}