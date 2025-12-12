package bmmModel.metaType

import bmmModel.metaClass.BmmProperty

abstract class BmmBuiltinType(name: String): BmmEffectiveType(name) {

    override fun flatProperties(): MutableMap<String, BmmProperty<*>> {
        return LinkedHashMap()
    }

    override fun isAbstract(): Boolean {
        return false
    }
}