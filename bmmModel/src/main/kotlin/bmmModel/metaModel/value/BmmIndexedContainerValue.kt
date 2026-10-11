package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.type.BmmIndexedContainerType
import org.splashform.bmmModel.metaModel.type.BmmType

/**
 * Meta-type for a literal container value.
 */
class BmmIndexedContainerValue(aValueLiteral: String): BmmLiteralValue<BmmIndexedContainerType>(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmIndexedContainerType = BmmBuiltins.mapType

    private val _value: MutableMap<BmmPrimitiveValue, BmmLiteralValue<out BmmType>> = mutableMapOf()

    /**
     * The actual value
     */
    override val value: Map<BmmPrimitiveValue, BmmLiteralValue<out BmmType>>
        get() {
            return _value
        }

    fun addItem (k: BmmPrimitiveValue, v: BmmLiteralValue<out BmmType>) {
        _value.put(k, v)
    }

    override fun toString(): String {
        val sb = StringBuilder()
        sb.append("${BmmSyntaxDefinitions.MAP_LEFT_DELIM}${BmmSyntaxDefinitions.ARRAY_LEFT_DELIM}\n")
        value.forEach { (k, v) ->
            sb.append(k.toString())
            sb.append(": ")
            sb.append(v.toString())
            sb.append(",\n")
        }
        sb.append("${BmmSyntaxDefinitions.ARRAY_RIGHT_DELIM}${BmmSyntaxDefinitions.MAP_RIGHT_DELIM}\n")

        return sb.toString()
    }
}
