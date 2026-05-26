package org.splashform.bmmModel.feature

import org.splashform.bmmModel.feature.BmmFunction
import org.splashform.bmmModel.type.BmmProcedureType
import org.splashform.bmmModel.type.BmmRoutineType
import org.splashform.bmmModel.type.BmmParameterType
import org.splashform.bmmModel.type.BmmTupleType
import org.splashform.bmmModel.type.BmmType
import org.splashform.bmmModel.type.BmmUnitType

/**
 * Meta-type representing a procedure definition.
 */
class BmmProcedure (name: String, documentation: String, abstractFlag: Boolean) :
    BmmRoutine(name, documentation, BmmUnitType(), abstractFlag) {

    constructor(other: BmmProcedure, genericParamName: String, substType: BmmType):
            this(other.name, other.documentation, other.isAbstract) {
        parameters.values.forEach { param ->
            if (param.name == genericParamName)
                param.bmmType.substituteFormalGenericType(genericParamName, substType)
        }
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
