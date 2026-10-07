package org.splashform.elModel.reference

/**
 * Expression meta-type for references to read-only variables, i.e. routine
 * parameters with 'in' direction.
 */
class ElReadonlyVariableRef(name: String): ElVariableRef(name) {

    // ------------ Status Report ------------

    override val isWritable: Boolean
        get() = false

}
