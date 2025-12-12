package bmmModel.metaType

import bmmModel.metaClass.BmmProperty
import bmmModel.metaType.BmmSignature

class BmmPropertyType: BmmSignature(nameVal) {

    companion object {
        const val nameVal: String = "Property"
    }

    override fun typeBaseName(): String {
        TODO("Not yet implemented")
    }

    override fun typeName(): String {
        TODO("Not yet implemented")
    }

    override fun flattenedTypeList(): MutableList<String> {
        TODO("Not yet implemented")
    }

    override fun toDisplayString(): String {
        TODO("Not yet implemented")
    }

    override fun flatProperties(): MutableMap<String, BmmProperty<*>> {
        TODO("Not yet implemented")
    }

    override fun isAbstract(): Boolean {
        TODO("Not yet implemented")
    }
}