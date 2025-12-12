package bmmModel.metaType

class BmmProcedureType(resultType: BmmType): BmmRoutineType(resultType) {

    companion object {
        const val nameVal: String = "Procedure"
    }

    var resultType: BmmUnitType = resultType

}