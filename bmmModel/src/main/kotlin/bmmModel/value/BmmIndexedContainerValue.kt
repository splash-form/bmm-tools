package bmmModel.value

import definitions.BmmBuiltins
import bmmModel.type.BmmIndexedContainerType
import bmmModel.type.BmmType
import bmmModel.type.BmmUnitaryType
import definitions.BmmDefinitions

/**
 * Instance value for container types.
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
        sb.append("${BmmDefinitions.MAP_LEFT_DELIM}${BmmDefinitions.ARRAY_LEFT_DELIM} + \n")
        value.forEach { (k, v) ->
            sb.append(k.toString())
            sb.append(": ")
            sb.append(v.toString())
            sb.append(", +\n")
        }
        sb.append("${BmmDefinitions.MAP_RIGHT_DELIM}${BmmDefinitions.ARRAY_RIGHT_DELIM} + \n")

        return sb.toString()
    }
}
