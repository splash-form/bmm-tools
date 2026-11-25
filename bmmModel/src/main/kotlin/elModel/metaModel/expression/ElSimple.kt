package org.splashform.elModel.expression

/**
 * Expression meta-type for logically atomic (simple) terminal entities.
 */
abstract class ElSimple : ElTerminal() {

    /**
     * Reference form of this entity, e.g. as the scoper of a feature reference
     * (`{"a", "b"}.has(x)`); by default its literal form.
     */
    open fun reference(): String = toString()
}
