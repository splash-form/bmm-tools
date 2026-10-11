package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.type.BmmContainerType
import org.splashform.bmmModel.metaModel.type.BmmUnitaryType

/**
 * Meta-type for a literal container value.
 */
class BmmContainerValue(aValueLiteral: String): BmmLiteralValue<BmmContainerType>(aValueLiteral) {

    // ------------ Access ------------

    /**
     * Declared or inferred static type of the entity
     */
    override var bmmType: BmmContainerType = BmmBuiltins.listType

    private val _value: MutableList<BmmLiteralValue<out BmmUnitaryType>> = mutableListOf()

    /**
     * The actual value
     */
    override val value: List<BmmLiteralValue<out BmmUnitaryType>>
        get() {
            return _value
        }

    fun addItem (v: BmmLiteralValue<out BmmUnitaryType>) {
        _value.add(v)
    }

    override fun toString(): String {
        val sb = StringBuilder()

        // FIXME: we need to support arrays and sets; for now, we only support lists
        sb.append(BmmSyntaxDefinitions.LIST_LEFT_DELIM)
        sb.append(value.joinToString (", ") {item  -> item.toString()})
        sb.append(BmmSyntaxDefinitions.LIST_RIGHT_DELIM)
        return sb.toString()
    }
}
