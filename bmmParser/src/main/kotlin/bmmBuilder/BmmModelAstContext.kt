package org.splashform.bmmBuilder

import bmmModel.BasicDefinitions
import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmSimpleClass
import bmmModel.type.BmmType
import org.splashform.bmmParser.generated.BmmlParser

data class BmmModelAstContext(
    var bmmClassAsts: MutableMap<String, BmmClassAstContext> = mutableMapOf(),
    var bmmEnumAsts: MutableMap<String, BmmEnumAstContext> = mutableMapOf(),
    var bmmTypes: MutableMap<String, BmmType> = mutableMapOf()

)
{
    fun bmmCLass(className: String): BmmClass? {

        if (bmmClassAsts.containsKey(className))
            return bmmClassAsts[className]!!.bmmClass
        else if (bmmEnumAsts.containsKey(className))
            return bmmEnumAsts[className]!!.bmmEnumeration
        else
            return null
    }

    fun hasBmmClass(className: String): Boolean {
        return bmmClassAsts.containsKey(className) || bmmEnumAsts.containsKey(className)
    }

    fun addType(type: BmmType) {
        bmmTypes[type.typeName] = type
    }
}