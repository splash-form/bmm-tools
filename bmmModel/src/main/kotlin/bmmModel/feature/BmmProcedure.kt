package bmmModel.feature

import bmmModel.feature.BmmFunction
import bmmModel.metaType.BmmProcedureType
import bmmModel.metaType.BmmRoutineType
import bmmModel.type.BmmParameterType
import bmmModel.type.BmmTupleType
import bmmModel.type.BmmType
import bmmModel.type.BmmUnitType

/**
 * Meta-type representing a procedure definition.
 *
 * Converted from Eiffel BMM_PROCEDURE class.
 */
class BmmProcedure : BmmRoutine {

    constructor(name: String,
                documentation: String,
                abstractFlag: Boolean
    ): super (name, documentation, abstractFlag) {
        assignBmmType(BmmUnitType())
        isNullable = false
    }

    constructor(other: BmmProcedure, genericParamName: String, substType: BmmType):
            this(other.name, other.documentation, other.isAbstract) {
        parameters.forEach { param ->
            if (param.name == genericParamName)
                param.bmmType.substituteFormalGenericType(genericParamName, substType)
        }
    }

    /**
     * Signature of this model element.
     */
    override val signature: BmmRoutineType
        get() {
            if (parameters.isNotEmpty())
                return BmmProcedureType(BmmTupleType(parameters.map { it.bmmType }.toMutableList()))
            else
                return BmmProcedureType()
        }

}
