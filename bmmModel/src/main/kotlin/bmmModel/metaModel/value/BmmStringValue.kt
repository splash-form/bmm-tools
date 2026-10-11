package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.type.BmmSimpleType

/**
 * Meta-type for a String value, for which type is fixed to the BmmType representing String.
 */
class BmmStringValue(aValueLiteral: String) : BmmPrimitiveValue(aValueLiteral) {

    constructor(aValueLiteral: String, isTripleQuoted: Boolean) : this(aValueLiteral) {
        this.isTripleQuoted = isTripleQuoted
    }

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmSimpleType = BmmBuiltins.stringType

    /**
     * The actual value. Quote marks are not included.
     */
    override val value: String = aValueLiteral

    /**
     * True if the string is enclosed in triple quotes, typically used for multi-line strings and
     * regex strings.
     */
    var isTripleQuoted: Boolean = false

    override fun toString(): String {
        return if (isTripleQuoted) "\"\"\"$value\"\"\"" else "\"$value\""
    }
}
