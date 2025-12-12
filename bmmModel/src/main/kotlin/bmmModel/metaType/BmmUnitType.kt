package bmmModel.metaType

import bmmModel.BmmDefinitions
import bmmModel.metaClass.BmmProperty

class BmmUnitType: BmmBuiltinType(nameVal) {

    companion object {
        const val nameVal: String = "Unit"
    }

    override fun typeBaseName(): String {
        return nameVal
    }

    override fun typeName(): String {
        return nameVal
    }

    override fun flattenedTypeList(): MutableList<String> {
        val result: ArrayList<String> = ArrayList()
        result.add(typeName())
        return result
    }

    override fun toDisplayString(): String {
        return typeName()
    }

}