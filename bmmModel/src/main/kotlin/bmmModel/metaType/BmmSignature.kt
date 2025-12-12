package bmmModel.metaType

import bmmModel.BmmDefinitions
import bmmModel.metaClass.BmmProperty

open class BmmSignature(resultType: BmmType): BmmBuiltinType(nameVal) {

    companion object {
        const val nameVal: String = "Signature"
    }

    /**
     * The return type of the feature represented by this signature. In the case of
     * procedures the return type is BmmUnitType.
     */
    open var resultType: BmmType = resultType

    var argumentTypes: BmmTupleType? = null

    override fun typeBaseName(): String {
        return nameVal
    }

    override fun typeName(): String {
        val sb: StringBuilder = StringBuilder(typeBaseName())
        sb.append(BmmDefinitions.GENERIC_LEFT_DELIMITER)
        if (argumentTypes != null) {
            sb.append(argumentTypes!!.typeName())
        }
        sb.append(BmmDefinitions.TUPLE_SEPARATOR)

        sb.append(resultType.typeName())
        sb.append(BmmDefinitions.GENERIC_RIGHT_DELIMITER)
        return sb.toString()
    }

    override fun flattenedTypeList(): MutableList<String> {
        val result = ArrayList<String>()
        if (argumentTypes != null)
            result.addAll(argumentTypes!!.flattenedTypeList())

        result.addAll(resultType.flattenedTypeList())
        return result
    }

    override fun toDisplayString(): String {
        return typeName()
    }

}