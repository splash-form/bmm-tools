package org.splashform.bmmBuilder

import bmmModel.definitions.BmmBuiltins
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmEnumerationString
import bmmModel.metaClass.BmmEnumerationInteger
import bmmModel.metaClass.BmmFeatureGroup
import bmmModel.metaClass.BmmGenericClass
import bmmModel.metaClass.BmmSimpleClass
import bmmModel.type.BmmContainerType
import bmmModel.type.BmmGenericType
import bmmModel.type.BmmIndexedContainerType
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
     * - "MAP<String, list<Person>>"    -> BmmIndexedContainerType
     * - "MAP"                          -> BmmGenericType
     * - "String"                       -> BmmSimpleType
     * - "LIST<Person>"                 -> BmmContainerType
     * - "Person"                       -> BmmSimpleType
     * - "LIST"                         -> BmmGenericType
     */
    fun createBmmType(typeIdCtx:  BmmlParser.TypeIdContext): BmmType {
        var result: BmmType = BmmBuiltins.noneType

        when {
            // it's a simple type name like 'Xxxx'
            (typeIdCtx.simpleTypeId() != null) -> {
                val simpleTypeId = typeIdCtx.simpleTypeId()

                if (simpleTypeId!!.text.length > 1) {
                    val bmmClass: BmmClass? = bmmModelAstContext.bmmClass(simpleTypeId.text)
                    when {
                        (bmmClass == null) ->
                            BmmBuilderException("No class found for type ${simpleTypeId.text}")

                        (bmmClass !is BmmSimpleClass) ->
                            BmmBuilderException("Class found for type ${simpleTypeId.text} should be BmmSimpleClass")

                        else -> {
                            result = BmmSimpleType(bmmClass)
                            bmmModelAstContext.addType(result)
                        }
                    }
                } else  // it's a bare generic parameter type, e.g. 'T'
                    result = BmmParameterType(simpleTypeId.text)
            }

            // it's a generic type name like 'Xxxx<T>'
            (typeIdCtx.genericTypeId() != null) -> {
                val genericTypeId = typeIdCtx.genericTypeId()
                val simpleTypeName = genericTypeId!!.simpleTypeName().text

                val bmmClass: BmmClass? = bmmModelAstContext.bmmClass(simpleTypeName)
                if (bmmClass != null) {
                    when {
                        // type is Map<String, Thing> or similar
                        (simpleTypeName.equals(BmmBuiltins.BUILTIN_MAP_TYPE_NAME)) -> {
                            when {
                                (bmmClass !is BmmGenericClass) ->
                                    throw BmmBuilderException("Class $simpleTypeName should be generic")

                                (genericTypeId.typeId().size != 2) ->
                                    throw BmmBuilderException("Class $simpleTypeName should have two parameters")

                                else -> {
                                    val bmmBaseType: BmmUnitaryType =
                                        createBmmType(genericTypeId.typeId(1)!!) as BmmUnitaryType
                                    val indexTypeName = genericTypeId.typeId(0)!!.text
                                    val bmmIndexClass: BmmSimpleClass? =
                                        bmmModelAstContext.bmmClass(indexTypeName) as BmmSimpleClass?

                                    if (bmmIndexClass != null) {
                                        val bmmIndexType = BmmSimpleType(bmmIndexClass)

                                        result = BmmIndexedContainerType(bmmBaseType, bmmIndexType, bmmClass)
                                        bmmModelAstContext.addType(bmmIndexType)
                                        bmmModelAstContext.addType(result)
                                    } else
                                        throw BmmBuilderException("Index type param $indexTypeName of class Map<> doesn't exist")
                                }
                            }
                        }

                        // type is List<String> or Set<> or Array<>
                        (BmmBuiltins.builtinContainerTypes.contains(simpleTypeName)) -> {
                            when {
                                (bmmClass !is BmmGenericClass) ->
                                    throw BmmBuilderException("Class $simpleTypeName should be generic")

                                (genericTypeId.typeId().size != 1) ->
                                    throw BmmBuilderException("Class $simpleTypeName should have one parameter")

                                else -> {
                                    val bmmBaseType: BmmUnitaryType =
                                        createBmmType(genericTypeId.typeId(0)!!) as BmmUnitaryType
                                    result = BmmContainerType(bmmBaseType, bmmClass)
                                    bmmModelAstContext.addType(result)
                                }
                            }
                        }

                        // it's not a built-in container type - treat as normal generic type
                        else -> {
                            if (bmmClass is BmmGenericClass) {
                                result = BmmGenericType( bmmClass)

                                // now do all the parameters
                                genericTypeId.typeId().forEach { paramTypeId ->
                                    val parmType = createBmmType(paramTypeId)
                                    if (parmType is BmmUnitaryType)
                                        result.addGenericParameter(parmType)
                                    else
                                        throw BmmBuilderException("FIXME: class $simpleTypeName has non-Unitary paramater type ${parmType.typeName}")
                                }
                                bmmModelAstContext.addType(result)
                            }
                            else
                                throw BmmBuilderException("Class $simpleTypeName should be generic but is not")
                        }
                    }
                } else
                    throw BmmBuilderException("No class found for type $simpleTypeName")
            }

            // it's a function type like '(String) -> Integer'
            (typeIdCtx.functionalTypeId() != null) -> {

            }

            // unknown type error
            else ->
                throw BmmBuilderException("Unknown type error for type ${typeIdCtx.text}")
        }
        return result
    }

}