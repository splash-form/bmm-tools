package bmmModel.metaType

import bmmModel.metaType.BmmSignature

open class BmmRoutineType(resultType: BmmType): BmmSignature(resultType) {

    companion object {
        const val nameVal: String = "Routine"
    }

}