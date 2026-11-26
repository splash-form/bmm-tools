package org.splashform.elModel.expression

import elModel.ElDefinitions
import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * Expression meta-type for the type test `operand is_a T` (as Kotlin's `is`), true if the value of
 * the operand is at runtime of [testedType], or of a type conforming to it. In the rest of the
 * expression containing the test, references to the operand are of [testedType]
 * ([ElValueGenerator.narrowedType]).
 */
class ElIsA(operand: ElValueGenerator, testedType: BmmType) : ElPredicate(operand) {

    // ------------ Access ------------

    /**
     * The type tested for.
     */
    val testedType: BmmType = testedType

    // ------------ Output ------------

    override fun toString(): String = "${operand.reference()} ${ElDefinitions.SYM_IS_A} ${testedType.typeName}"
}
