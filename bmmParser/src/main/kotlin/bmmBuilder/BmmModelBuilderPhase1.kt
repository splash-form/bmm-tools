package org.splashform.bmmBuilder

import bmmModel.definitions.BmmBuiltins
import bmmModel.feature.BmmConstant
import bmmModel.feature.BmmContainerProperty
import bmmModel.feature.BmmFunction
import bmmModel.feature.BmmIndexedContainerProperty
import bmmModel.feature.BmmOperator
import bmmModel.feature.BmmParameter
import bmmModel.feature.BmmProcedure
import bmmModel.feature.BmmProperty
import bmmModel.feature.BmmSingleton
import bmmModel.feature.BmmUnitaryProperty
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
        bmmModelAstContext.bmmEnumAsts.values.forEach { bmmEnumCtx ->
            // inheritance
            if (bmmEnumCtx.ctx.bmmEnumBaseDecl().simpleTypeId().text.equals(
                    BmmEnumerationString.STRING_ENUM_TYPE_NAME, ignoreCase = true)
            )
                bmmEnumCtx.bmmEnumeration.addAncestor(bmmModelAstContext.bmmClassAsts[BmmEnumerationString.STRING_ENUM_TYPE_NAME]!!.bmmClass.type)
            else
                bmmEnumCtx.bmmEnumeration.addAncestor(bmmModelAstContext.bmmClassAsts[BmmEnumerationInteger.INTEGER_ENUM_TYPE_NAME]!!.bmmClass.type)

            // add the type to the type table
            bmmModelAstContext.addType(bmmEnumCtx.bmmEnumeration.type)

            // process the enumerations
            bmmEnumCtx.ctx.bmmEnumFeatureGroup().bmmEnumFeatureDecl().forEach { ctx ->
                val strEnumDecl = ctx.bmmStringEnumDecl()
                val intEnumDecl = ctx.bmmIntegerEnumDecl()

                // create the enum item
                if (strEnumDecl != null)
                    bmmEnumCtx.bmmEnumeration.setItem( strEnumDecl.bmmVarId().text,
                        BmmStringValue(strEnumDecl.STRING().text))
                else if (intEnumDecl != null)
                    bmmEnumCtx.bmmEnumeration.setItem( intEnumDecl.bmmVarId().text,
                        BmmIntegerValue(intEnumDecl.INTEGER().text))
            }
        }
    }

    fun processBmmClasses() {
        bmmModelAstContext.bmmClassAsts.values.forEach { bmmClassCtx ->

            // inheritance
            val bmmClassInheritDecl = bmmClassCtx.ctx.bmmClassInheritDecl()
            bmmClassInheritDecl?.typeId()?.forEach { inhTypeIdCtx ->
                val inhType = createBmmType(inhTypeIdCtx)
                if (inhType is BmmModelType) {
                    if (!inhType.definingClass.hasAncestor(bmmClassCtx.bmmClass.name))
                        bmmClassCtx.bmmClass.addAncestor(inhType)
                    else
                        throw BmmBuilderException(
                            "Error: adding type ${inhType.definingClass.name} as ancestor of ${bmmClassCtx.bmmClass.name} will create a cycle")
                }
                else
                    throw BmmBuilderException("Error: could not create type for inherited type ${inhTypeIdCtx.text}")
            }

            // features
            bmmClassCtx.ctx.bmmFeatureGroup().forEach { featureGroupCtx ->
                val featGroupName = featureGroupCtx.bmmFeatureGroupDecl().STRING().text
                val bmmFeatureGroup = BmmFeatureGroup(featGroupName)
                bmmClassCtx.bmmClass.addFeatureGroup(bmmFeatureGroup)

                // do the features
                featureGroupCtx.bmmFeatureDecl().forEach { featureCtx ->
                    when {
                        // ------ BmmConstant ------
                        featureCtx.bmmConstantDecl() != null -> {
                            val constDecl = featureCtx.bmmConstantDecl()
                            val featureName = constDecl!!.bmmStaticId().text
                            val bmmType = createBmmType(constDecl.typeId())

                            bmmClassCtx.bmmClass.addConstant(featGroupName, BmmConstant(
                                featureName,
                                bmmClassCtx.featureDoc[featureName]!!,
                                bmmType)
                            )
                        }

                        // ------ properties: BmmIndexedContainerType, BmmIndexedType, BmmUnitaryType ------
                        featureCtx.bmmPropertyDecl() != null -> {
                            val propDecl = featureCtx.bmmPropertyDecl()
                            val featureName = propDecl!!.bmmVarId().text
                            when {
                                // ------ BmmIndexedContainerType ------
                                (isIndexedContainerType (propDecl.typeId())) -> {
                                    val bmmType = createBmmType(propDecl.typeId())
                                    bmmClassCtx.bmmClass.addProperty(featGroupName, BmmIndexedContainerProperty(
                                        featureName, bmmClassCtx.featureDoc[featureName]!!,
                                        bmmType as BmmIndexedContainerType,
                                        propDecl.SYM_NULLABLE_TYPE_DECL() != null)
                                    )
                                }
                                // ------ BmmContainerType ------
                                (isContainerType (propDecl.typeId())) -> {
                                    val bmmType = createBmmType(propDecl.typeId())
                                    bmmClassCtx.bmmClass.addProperty(featGroupName, BmmContainerProperty(
                                        featureName, bmmClassCtx.featureDoc[featureName]!!,
                                        bmmType as BmmContainerType,
                                        propDecl.SYM_NULLABLE_TYPE_DECL() != null)
                                    )
                                }
                                // ------ BmmUnitaryType ------
                                else -> {
                                    val bmmType = createBmmType(propDecl.typeId())
                                    bmmClassCtx.bmmClass.addProperty(featGroupName, BmmUnitaryProperty(
                                        featureName, bmmClassCtx.featureDoc[featureName]!!,
                                        bmmType as BmmUnitaryType,
                                        propDecl.SYM_NULLABLE_TYPE_DECL() != null)
                                    )
                                }
                            }
                        }

                        // ------ BmmSingleton ------
                        featureCtx.bmmSingletonDecl() != null -> {
                            val singletonDecl = featureCtx.bmmSingletonDecl()
                            val featureName = singletonDecl!!.bmmStaticId().text
                            val bmmType = createBmmType(singletonDecl.typeId())

                            bmmClassCtx.bmmClass.addSingleton(featGroupName, BmmSingleton(
                                featureName,
                                bmmClassCtx.featureDoc[featureName]!!,
                                bmmType)
                            )
                        }

                        featureCtx.bmmRoutineDecl() != null -> {
                            val routineDecl = featureCtx.bmmRoutineDecl()
                            val abstractFlag = routineDecl!!.SYM_ABSTRACT() != null
                            when {
                                // ------ BmmFunctionType ------
                                routineDecl.bmmFunctionDecl() != null -> {
                                    val functionDecl = routineDecl.bmmFunctionDecl()
                                    val funcName = functionDecl!!.bmmFeatureName().text
                                    val bmmType = createBmmType(functionDecl.typeId())

                                    // create the function def
                                    val bmmFunction = BmmFunction(
                                        funcName,
                                        bmmClassCtx.featureDoc[funcName]!!,
                                        bmmType, abstractFlag)

                                    // alias
                                    if (functionDecl.bmmAliasBlock() != null) {
                                        val symbols = functionDecl.bmmAliasBlock()!!.bmmAliasId().map { bmmAliasId ->
                                            bmmAliasId.STRING().text
                                        }
                                        bmmFunction.operatorDefinition = BmmOperator (symbols)
                                    }

                                    // parameters
                                    if (functionDecl.bmmParamsDecl() != null) {
                                        functionDecl.bmmParamsDecl()!!.bmmParamDecl().forEach { paramDecl ->
                                            bmmFunction.addParameter(BmmParameter(paramDecl.bmmVarId().text,
                                                createBmmType(paramDecl.typeId())))
                                        }
                                    }

                                    bmmClassCtx.bmmClass.addFunction(featGroupName, bmmFunction)
                                }

                                // ------ BmmProcedureType ------
                                routineDecl.bmmProcedureDecl() != null -> {
                                    val procDecl = routineDecl.bmmProcedureDecl()
                                    val procName = procDecl!!.bmmFeatureName().text

                                    // create the proc def
                                    val bmmProc = BmmProcedure(procName, bmmClassCtx.featureDoc[procName]!!, abstractFlag)

                                    // parameters
                                    if (procDecl.bmmParamsDecl() != null) {
                                        procDecl.bmmParamsDecl()!!.bmmParamDecl().forEach { paramDecl ->
                                            bmmProc.addParameter(BmmParameter(paramDecl.bmmVarId().text,
                                                createBmmType(paramDecl.typeId())))
                                        }
                                    }

                                    bmmClassCtx.bmmClass.addProcedure(featGroupName, bmmProc)
                                }
                            }

                            // pre-conditions
                            if (routineDecl.bmmPrecondBlock() != null) {
                                val preCondition = routineDecl.bmmPrecondBlock()

                            }

                            // do block (statements)

                            // post-conditions

                        }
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
     * - "Map<String, list<Person>>"    -> BmmIndexedContainerType
     * - "Map"                          -> BmmGenericType
     * - "String"                       -> BmmSimpleType
     * - "List<Person>"                 -> BmmContainerType
     * - "Person"                       -> BmmSimpleType
     * - "List"                         -> BmmGenericType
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

    fun isIndexedContainerType (typeId: BmmlParser.TypeIdContext): Boolean {
        val genTypeId = typeId.genericTypeId()
        return if (genTypeId != null)
            genTypeId.simpleTypeName().text.equals(BmmBuiltins.BUILTIN_MAP_TYPE_NAME)
        else
            false
    }

    fun isContainerType (typeId: BmmlParser.TypeIdContext): Boolean {
        val genTypeId = typeId.genericTypeId()
        return if (genTypeId != null)
            BmmBuiltins.builtinContainerTypes.contains(genTypeId.simpleTypeName().text)
        else
            false
    }

}