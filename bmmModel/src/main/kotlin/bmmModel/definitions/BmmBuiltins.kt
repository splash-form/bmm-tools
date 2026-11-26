package org.splashform.bmmModel.definitions

import org.splashform.bmmModel.metaModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaModel.metaClass.BmmSimpleClass
import org.splashform.bmmModel.metaModel.metaClass.BmmSourceArtifact
import org.splashform.bmmModel.metaModel.type.BmmSimpleType
import org.splashform.bmmModel.metaModel.model.BmmPackage
import org.splashform.bmmModel.metaModel.type.BmmContainerType
import org.splashform.bmmModel.metaModel.type.BmmGenericType
import org.splashform.bmmModel.metaModel.type.BmmIndexedContainerType
import org.splashform.bmmModel.metaModel.type.BmmUnitType
import org.splashform.bmmModel.metaModel.value.BmmBooleanValue

/**
 * Definition concepts for built-in types in the basic meta-model.
 */
object BmmBuiltins {

    // ------------ Built-in Type names ------------

    const val BUILTIN_LIST_TYPE_NAME: String = "List"
    const val BUILTIN_SET_TYPE_NAME: String = "Set"
    const val BUILTIN_ARRAY_TYPE_NAME: String = "Array"
    const val BUILTIN_CONTAINER_TYPE_NAME: String = "Container"

    val builtinContainerTypes = arrayOf(BUILTIN_LIST_TYPE_NAME, BUILTIN_SET_TYPE_NAME, BUILTIN_ARRAY_TYPE_NAME)

    const val BUILTIN_MAP_TYPE_NAME: String = "Map"

    /**
     * The name of the builtin class `Enumeration<T>` of a model, if it has one: a parent of each
     * enumeration, over its base type `T`, with features of all enumerations (e.g. `valid_value`).
     */
    const val BUILTIN_ENUMERATION_TYPE_NAME: String = "Enumeration"


    // ------------ Definitions ------------

    val DEFAULT_ANY_PACKAGE_PATH: String = "org.splashform.representation.primitive_types"

    /**
     * A default package for Any if Any class not provided in Model
     */
    val defaultAnyPackage: BmmPackage by lazy {
        BmmPackage(".", DEFAULT_ANY_PACKAGE_PATH, "SPLASH representation.primitive_types package", true)
    }

    /**
     * Built-in class definition corresponding to the top 'Any' class
     */
    val anyClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),BasicDefinitions.ANY_TYPE_NAME, "Built-in Any class (root of type system)", true).apply {
            setPackage(defaultAnyPackage)
        }
    }

    /**
     * Built-in type definition corresponding to the top 'Any' class
     */
    val anyType: BmmSimpleType by lazy {
        BmmSimpleType(anyClass)
    }

    /**
     * Built-in type definition corresponding to the 'Unit' class (used
     * to represent pseudo-return type of procedure calls)
     */
    val unitType: BmmUnitType by lazy {
        BmmUnitType()
    }

    /**
     * Built-in class definition corresponding to the top 'None' class
     */
    val noneClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),BasicDefinitions.NONE_TYPE_NAME, "Built-in None class (non-conforming type)", true)
    }

    val noneType: BmmSimpleType by lazy {
        BmmSimpleType(noneClass)
    }

    // ------------ String Type ------------

    const val STRING_TYPE_NAME: String = "String"

    val stringClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),STRING_TYPE_NAME, "Built-in String class", false)
    }

    val stringType: BmmSimpleType by lazy {
        BmmSimpleType(stringClass)
    }

    // ------------ Character Type ------------

    const val CHARACTER_TYPE_NAME: String = "Character"

    val characterClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),CHARACTER_TYPE_NAME, "Built-in Character class", false)
    }

    val characterType: BmmSimpleType by lazy {
        BmmSimpleType(characterClass)
    }

    // ------------ Integer Type ------------

    const val INTEGER_TYPE_NAME: String = "Integer"

    val integerClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),INTEGER_TYPE_NAME, "Built-in Integer class", false)
    }

    val integerType: BmmSimpleType by lazy {
        BmmSimpleType(integerClass)
    }

    // ------------ Integer Type ------------

    const val DECIMAL_TYPE_NAME: String = "Decimal"

    val decimalClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),DECIMAL_TYPE_NAME, "Built-in Decimal class", false)
    }

    val decimalType: BmmSimpleType by lazy {
        BmmSimpleType(decimalClass)
    }

    // ------------ Date Type ------------

    const val DATE_TYPE_NAME: String = "Date"

    val dateClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),DATE_TYPE_NAME, "Built-in Date class", false)
    }

    val dateType: BmmSimpleType by lazy {
        BmmSimpleType(dateClass)
    }

    // ------------ DateTime Type ------------

    const val DATE_TIME_TYPE_NAME: String = "DateTime"

    val dateTimeClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),DATE_TIME_TYPE_NAME, "Built-in DateTime class", false)
    }

    val dateTimeType: BmmSimpleType by lazy {
        BmmSimpleType(dateTimeClass)
    }

    // ------------ Time Type ------------

    const val TIME_TYPE_NAME: String = "Time"

    val timeClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),TIME_TYPE_NAME, "Built-in Time class", false)
    }

    val timeType: BmmSimpleType by lazy {
        BmmSimpleType(timeClass)
    }

    // ------------ Time Type ------------

    const val DURATION_TYPE_NAME: String = "Duration"

    val durationClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),DURATION_TYPE_NAME, "Built-in Duration class", false)
    }

    val durationType: BmmSimpleType by lazy {
        BmmSimpleType(durationClass)
    }

    // ------------ Boolean Type ------------

    const val BOOLEAN_TYPE_NAME: String = "Boolean"
    const val BOOLEAN_FALSE_VALUE: String = "false"
    const val BOOLEAN_TRUE_VALUE: String = "true"

    val booleanClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),BOOLEAN_TYPE_NAME, "Built-in Boolean class", false)
    }

    val booleanType: BmmSimpleType by lazy {
        BmmSimpleType(booleanClass)
    }

    val booleanFalseValue = BmmBooleanValue(BOOLEAN_FALSE_VALUE)

    // ------------ List<Any> Type ------------

    val listClass: BmmGenericClass by lazy {
        BmmGenericClass(BmmSourceArtifact("builtin"),BUILTIN_LIST_TYPE_NAME, "Built-in List class", false)
    }

    val listType: BmmContainerType by lazy {
        BmmContainerType(anyType, listClass)
    }

    // ------------ Set<Any> Type ------------

    val setClass: BmmGenericClass by lazy {
        BmmGenericClass(BmmSourceArtifact("builtin"), BUILTIN_SET_TYPE_NAME, "Built-in Set class", false)
    }

    val setType: BmmContainerType by lazy {
        BmmContainerType(anyType, setClass)
    }

    // ------------ Array<Any> Type ------------

    val arrayClass: BmmGenericClass by lazy {
        BmmGenericClass(BmmSourceArtifact("builtin"), BUILTIN_ARRAY_TYPE_NAME, "Built-in Array class", false)
    }

    val arrayType: BmmContainerType by lazy {
        BmmContainerType(anyType, arrayClass)
    }

    // ------------ Map<T:Ordered, Any> Type ------------

    val mapClass: BmmGenericClass by lazy {
        BmmGenericClass(BmmSourceArtifact("builtin"),BUILTIN_MAP_TYPE_NAME, "Built-in Map class", false)
    }

    val mapType: BmmIndexedContainerType by lazy {
        BmmIndexedContainerType(anyType, anyType, mapClass)
    }

    // ------------ List<Any> Type ------------

    const val INTERVAL_TYPE_NAME: String = "Interval"

    val intervalClass: BmmGenericClass by lazy {
        BmmGenericClass(BmmSourceArtifact("builtin"),INTERVAL_TYPE_NAME, "Built-in Interval<T> class", false)
    }

    val intervalType: BmmGenericType by lazy {
        BmmGenericType(intervalClass)
    }
}
