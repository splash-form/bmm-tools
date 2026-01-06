package org.splashform.bmmBuilder

import bmmModel.definitions.BmmBuiltins
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumerationString
import bmmModel.metaClass.BmmEnumerationInteger
import bmmModel.metaClass.BmmSimpleClass
import bmmModel.type.BmmParameterType
import bmmModel.type.BmmSimpleType
import bmmModel.type.BmmType

import bmmModel.value.BmmIntegerValue
import bmmModel.value.BmmStringValue
import org.splashform.bmmParser.generated.BmmlParser

class BmmModelBuilderPhase1(bmmModelAstContext: BmmModelAstContext) {

    val bmmModelAstContext: BmmModelAstContext = bmmModelAstContext

    // take care of enums first
    fun processBmmEnums() {
        bmmModelAstContext.bmmEnumAsts.values.forEach { enumCtx ->
            // inheritance
            if (enumCtx.ctx.bmmEnumBaseDecl().simpleTypeId().text.equals(
                    BmmEnumerationString.STRING_ENUM_TYPE_NAME, ignoreCase = true)
            )
                enumCtx.bmmEnumeration.addAncestor(bmmModelAstContext.bmmClassAsts[BmmEnumerationString.STRING_ENUM_TYPE_NAME]!!.bmmClass.type)
            else
                enumCtx.bmmEnumeration.addAncestor(bmmModelAstContext.bmmClassAsts[BmmEnumerationInteger.INTEGER_ENUM_TYPE_NAME]!!.bmmClass.type)

            // add the types to the type table


            // process the enumerations
            enumCtx.ctx.bmmEnumFeatureGroup().bmmEnumFeatureDecl().forEach { ctx ->
                val strEnumDecl = ctx.bmmStringEnumDecl()
                val intEnumDecl = ctx.bmmIntegerEnumDecl()

                // create the enum item
                if (strEnumDecl != null)
                    enumCtx.bmmEnumeration.setItem( strEnumDecl.bmmVarId().text,
                        BmmStringValue(strEnumDecl.STRING().text))
                else if (intEnumDecl != null)
                    enumCtx.bmmEnumeration.setItem( intEnumDecl.bmmVarId().text,
                        BmmIntegerValue(intEnumDecl.INTEGER().text))
            }
        }
    }

    fun processBmmClasses() {
        bmmModelAstContext.bmmClassAsts.values.forEach { classCtx ->
            // inheritance
            val bmmClassInheritDecl = classCtx.ctx.bmmClassInheritDecl()
            if (bmmClassInheritDecl != null)
                // process the inherited types
                bmmClassInheritDecl.typeId().forEach { inhTypeIdCtx ->
                    classCtx.bmmClass.addAncestor(bmmModelAstContext.bmmClassAsts[BmmEnumerationString.STRING_ENUM_TYPE_NAME]!!.bmmClass.type)

                }

            // features
            classCtx.ctx.bmmFeatureGroup().forEach {

            }
        }
    }

    /**
     * Create a new type and add to the type table. For generic types, each base type
     * gets and entry, and so do all generic parameter types, including due to nesting.
     * Thus, the type `map<String, list<Person>>` will create the following types in the
     * table:
     *
     * - "map<String, list<Person>>"
     * - "map"
     * - "String"
     * - "list<Person>"
     * - "Person"
     * - "list"
     */
    fun createBmmType(typeIdCtx:  BmmlParser.TypeIdContext): BmmType {
        var simpleTypeId = typeIdCtx.simpleTypeId()
        var baseClassName: String = ""
        var result: BmmType?

        if (simpleTypeId != null) {
            if (simpleTypeId.text.length > 1) {
                val bmmClass: BmmClass? = bmmModelAstContext.bmmCLass(simpleTypeId.text)
                if (bmmClass != null && bmmClass is BmmSimpleClass) {
                    result = BmmSimpleType(bmmClass)
                    bmmModelAstContext.addType(result)
                    return result
                }
            // it's a bare generic parameter type, e.g. 'T'
            } else {
                return BmmParameterType(simpleTypeId.text)
            }
        } else {
            val genericTypeId = typeIdCtx.genericTypeId()
            simpleTypeId = genericTypeId!!.simpleTypeId()
        //    baseClassName = genericTypeId!!.
            return BmmBuiltins.noneType  // FIXME
        }
        return BmmBuiltins.noneType  // FIXME

    }
}