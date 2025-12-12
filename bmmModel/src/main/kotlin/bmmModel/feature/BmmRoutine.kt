package bmmModel.feature

import bmmModel.metaClass.BmmClass
import bmmModel.metaType.BmmRoutineType
import bmmModel.type.BmmSignature
import bmmModel.type.BmmTupleType
import bmmModel.type.BmmType

/**
 * Ancestor meta-type of routine definition types.
 *
 * Converted from Eiffel BMM_ROUTINE class.
 */
abstract class BmmRoutine(name: String, documentation: String) : BmmFeature(name, documentation)
{

    // ------------ Access ------------

    /**
     * Routine parameters.
     */
    var parameters: MutableList<BmmParameter> = mutableListOf()

    /**
     * Routine local variables.
     */
    var locals: MutableList<BmmLocal> = mutableListOf()

    /**
     * Class in which this routine is defined.
     */
    var scope: BmmClass? = null
}
