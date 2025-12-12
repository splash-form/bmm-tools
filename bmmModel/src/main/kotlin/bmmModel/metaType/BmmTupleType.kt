package bmmModel.metaType

import bmmModel.BmmDefinitions

class BmmTupleType: BmmBuiltinType(nameVal) {

    companion object {
        const val nameVal: String = "Tuple"
    }

    var itemTypes: MutableList<BmmType> = ArrayList()

    override fun typeBaseName(): String {
        return nameVal
    }

    /**
     * Return a type name of the form 'Tuple[T1,T2,...TN]'
     */
    override fun typeName(): String {
        val sb: StringBuilder = StringBuilder(typeBaseName())
        sb.append(BmmDefinitions.TUPLE_LEFT_DELIMITER)
        itemTypes.forEachIndexed { index, itemType ->
            sb.append(itemType.typeName())
            if (index < itemTypes.size - 1)
                sb.append(BmmDefinitions.TUPLE_SEPARATOR)
        }
        sb.append(BmmDefinitions.TUPLE_RIGHT_DELIMITER)
        return sb.toString()
    }

    override fun flattenedTypeList(): MutableList<String> {
        val result: MutableList<String> = ArrayList()
        itemTypes.forEachIndexed { index, itemType -> result.add(itemType.typeName()) }
        return result
    }

    override fun toDisplayString(): String {
        return typeName()
    }

}