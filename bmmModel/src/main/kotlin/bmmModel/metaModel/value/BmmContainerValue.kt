package org.splashform.bmmModel.metaModel.value

import org.splashform.bmmModel.metaModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaModel.type.BmmContainerType
import org.splashform.bmmModel.metaModel.type.BmmUnitaryType

/**
 * Meta-type for a literal linear container value: a list, set or array of literal items, of the
 * container type of its concrete kind ([BmmListValue], [BmmSetValue], [BmmArrayValue]), whose
 * item type is that of its items (see [typeOver]).
 */
abstract class BmmContainerValue(aValueLiteral: String): BmmLiteralValue<BmmContainerType>(aValueLiteral) {

    // ------------ Access ------------

    private val _value: MutableList<BmmLiteralValue<out BmmUnitaryType>> = mutableListOf()

    /**
     * The actual value
     */
    override val value: List<BmmLiteralValue<out BmmUnitaryType>>
        get() {
            return _value
        }

    /** The left delimiter of the literal form of this kind of container. */
    protected abstract val leftDelimiter: Char

    /** The right delimiter of the literal form of this kind of container. */
    protected abstract val rightDelimiter: Char

    // ------------ Modification ------------

    fun addItem (v: BmmLiteralValue<out BmmUnitaryType>) {
        _value.add(v)
    }

    /**
     * Makes [bmmType] the container type of [containerClass] (e.g. the model's own `Set<V>`)
     * over the type of the items, or over that of the current type if there are none.
     */
    fun typeOver(containerClass: BmmGenericClass) {
        val itemType = value.firstOrNull()?.bmmType ?: bmmType.itemType
        bmmType = BmmContainerType(itemType, containerClass)
    }

    // ------------ Output ------------

    override fun toString(): String {
        return value.joinToString(", ", leftDelimiter.toString(), rightDelimiter.toString()) { it -> it.toString() }
    }
}
