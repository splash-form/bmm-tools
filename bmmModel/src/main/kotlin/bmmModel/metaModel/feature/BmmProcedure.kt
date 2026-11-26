package org.splashform.bmmModel.metaModel.feature

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.type.BmmProcedureType
import org.splashform.bmmModel.metaModel.type.BmmTupleType
import org.splashform.bmmModel.metaModel.type.BmmType
import org.splashform.bmmModel.metaModel.type.BmmUnitType

/**
 * Meta-type representing a procedure definition.
 */
class BmmProcedure (name: String, documentation: String, abstractFlag: Boolean) :
    BmmRoutine(name, documentation, BmmUnitType(), abstractFlag) {

    /**
     * A copy of [other], with the type of each of its parameters substituted by [substitute] (e.g.
     * formal generic parameters replaced by the types bound to them); its scope and assertions are
     * those of [other].
     */
    constructor(other: BmmProcedure, substitute: (BmmType) -> BmmType):
            this(other.name, other.documentation, other.isAbstract)
    {
        scope = other.scope
        other.parameters.values.forEach { it ->
            addParameter(BmmParameter(it.name, substitute(it.bmmType)).also { param -> param.direction = it.direction })
        }
        preConditions.addAll(other.preConditions)
        postConditions.addAll(other.postConditions)
    }

    /**
     * Signature of this model element.
     */
    override val signature: BmmProcedureType
        get() {
            if (parameters.isNotEmpty())
                return BmmProcedureType(BmmTupleType(parameters.values.map { it.bmmType }.toMutableList()))
            else
                return BmmProcedureType()
        }


}
