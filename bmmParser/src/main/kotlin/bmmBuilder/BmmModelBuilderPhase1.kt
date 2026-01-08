package org.splashform.bmmBuilder

import bmmModel.definitions.BmmBuiltins
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumerationString
import bmmModel.metaClass.BmmEnumerationInteger
import bmmModel.metaClass.BmmFeatureGroup
import bmmModel.metaClass.BmmGenericClass
import bmmModel.metaClass.BmmSimpleClass
import bmmModel.type.BmmGenericType
import bmmModel.type.BmmModelType
import bmmModel.type.BmmParameterType
import bmmModel.type.BmmSimpleType
import bmmModel.type.BmmType
import bmmModel.type.BmmUnitaryType

import bmmModel.value.BmmIntegerValue
import bmmModel.value.BmmStringValue
import org.splashform.bmmParser.generated.BmmlParser
import org.splashform.util.BmmBuilderException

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

            // add the type to the type table
            bmmModelAstContext.addType(enumCtx.bmmEnumeration.type)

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
            bmmClassInheritDecl?.typeId()?.forEach { inhTypeIdCtx ->
                val inhType = createBmmType(inhTypeIdCtx)
                if (inhType is BmmModelType) {
                    if (!inhType.definingClass.hasAncestor(classCtx.bmmClass.name))
                        classCtx.bmmClass.addAncestor(inhType)
                    else
                        throw BmmBuilderException(
                            "Error: adding type ${inhType.definingClass.name} as ancestor of ${classCtx.bmmClass.name} will create a cycle")
                }
                else
                    throw BmmBuilderException("Error: could not create type for inherited type ${inhTypeIdCtx.text}")
            }

            // features
            classCtx.ctx.bmmFeatureGroup().forEach { featureGroupCtx ->
                val bmmFeatureGroup = BmmFeatureGroup(featureGroupCtx.bmmFeatureGroupDecl().STRING().text)
                classCtx.bmmClass.addFeatureGroup(bmmFeatureGroup)

                // do the features
                featureGroupCtx.bmmFeatureDecl().forEach { featureCtx ->
                    when {
                        featureCtx.constantDecl() != null -> {}
                        featureCtx.bmmPropertyDecl() != null -> {

                        }
                        featureCtx.bmmSingletonDecl() != null -> {}
                        featureCtx.bmmRoutineDecl() != null -> {}
                    }
                }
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
        var result: BmmType = BmmBuiltins.noneType

        if (simpleTypeId != null) {
            if (simpleTypeId.text.length > 1) {
                val bmmClass: BmmClass? = bmmModelAstContext.bmmClass(simpleTypeId.text)
                if (bmmClass != null && bmmClass is BmmSimpleClass) {
                    result = BmmSimpleType(bmmClass)
                    bmmModelAstContext.addType(result)
                    return result
                } else
                    return result  // should never happen
            } else { // it's a bare generic parameter type, e.g. 'T'
                return BmmParameterType(simpleTypeId.text)
            }
        } else { // it's a generic type name like 'Xxxx<T>'
            val genericTypeId = typeIdCtx.genericTypeId()
            simpleTypeId = genericTypeId!!.simpleTypeId()

            val bmmClass: BmmClass? = bmmModelAstContext.bmmClass(simpleTypeId.text)
            if (bmmClass != null && bmmClass is BmmGenericClass) {
                result = BmmGenericType(bmmClass)
                bmmModelAstContext.addType(result)

                // now do all the parameters
                genericTypeId.typeId().forEach { paramTypeId ->
                    val parmType = createBmmType(paramTypeId)
                    if (parmType is BmmUnitaryType)
                        result.addGenericParameter(parmType)
                }
            } else
                return result  // should never happen
        }
        return result

    }

}