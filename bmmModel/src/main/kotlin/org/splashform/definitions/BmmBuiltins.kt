package org.splashform.definitions

import org.splashform.bmmModel.BasicDefinitions
import org.splashform.bmmModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaClass.BmmSimpleClass
import org.splashform.bmmModel.metaClass.BmmSourceArtifact
import org.splashform.bmmModel.type.BmmSimpleType
import org.splashform.bmmModel.model.BmmPackage
import org.splashform.bmmModel.type.BmmContainerType
import org.splashform.bmmModel.type.BmmGenericType
import org.splashform.bmmModel.type.BmmIndexedContainerType
import org.splashform.bmmModel.type.BmmUnitType
import org.splashform.bmmModel.value.BmmBooleanValue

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


    // ------------ Definitions ------------

    val DEFAULT_ANY_PACKAGE_PATH: String = "org.splashform.representation.primitive_types"

    /**
     * A default package for Any if Any class not provided in Model
     */
    val defaultAnyPackage: BmmPackage by lazy {
        BmmPackage(DEFAULT_ANY_PACKAGE_PATH, "SPLASH representation.primitive_types package", true)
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

    /**
     * Built-in type definition corresponding to the top 'None' class
     */
    val noneType: BmmSimpleType by lazy {
        BmmSimpleType(noneClass)
    }

    // ------------ String Type ------------

    const val STRING_TYPE_NAME: String = "String"

    /**
     * Built-in class definition corresponding to the 'String' class
     */
    val stringClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),STRING_TYPE_NAME, "Built-in String class", false)
    }

    /**
     * Built-in type definition corresponding to the 'String' class
     */
    val stringType: BmmSimpleType by lazy {
        BmmSimpleType(stringClass)
    }

    // ------------ Character Type ------------

    const val CHARACTER_TYPE_NAME: String = "Character"

    /**
     * Built-in class definition corresponding to the 'String' class
     */
    val characterClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),CHARACTER_TYPE_NAME, "Built-in Character class", false)
    }

    /**
     * Built-in type definition corresponding to the 'String' class
     */
    val characterType: BmmSimpleType by lazy {
        BmmSimpleType(characterClass)
    }

    // ------------ Integer Type ------------

    const val INTEGER_TYPE_NAME: String = "Integer"

    /**
     * Built-in class definition corresponding to the 'Integer' class
     */
    val integerClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),INTEGER_TYPE_NAME, "Built-in Integer class", false)
    }

    /**
     * Built-in type definition corresponding to the 'Integer' class
     */
    val integerType: BmmSimpleType by lazy {
        BmmSimpleType(integerClass)
    }

    // ------------ Integer Type ------------

    const val DECIMAL_TYPE_NAME: String = "Decimal"

    /**
     * Built-in class definition corresponding to the 'Decimal' class
     */
    val decimalClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),DECIMAL_TYPE_NAME, "Built-in Decimal class", false)
    }

    /**
     * Built-in type definition corresponding to the 'Decimal' class
     */
    val decimalType: BmmSimpleType by lazy {
        BmmSimpleType(decimalClass)
    }

    // ------------ Boolean Type ------------

    const val BOOLEAN_TYPE_NAME: String = "Boolean"
    const val BOOLEAN_FALSE_VALUE: String = "false"
    const val BOOLEAN_TRUE_VALUE: String = "true"

    /**
     * Built-in class definition corresponding to the 'Boolean' class
     */
    val booleanClass: BmmSimpleClass by lazy {
        BmmSimpleClass(BmmSourceArtifact("builtin"),BOOLEAN_TYPE_NAME, "Built-in Boolean class", false)
    }

    /**
     * Built-in type definition corresponding to the 'Boolean' class
     */
    val booleanType: BmmSimpleType by lazy {
        BmmSimpleType(booleanClass)
    }

    val booleanFalseValue = BmmBooleanValue(BOOLEAN_FALSE_VALUE)

    // ------------ List<Any> Type ------------

    /**
     * Built-in class definition corresponding to the 'list<>' class
     */
    val listClass: BmmGenericClass by lazy {
        BmmGenericClass(BmmSourceArtifact("builtin"),BUILTIN_LIST_TYPE_NAME, "Built-in List class", false)
    }

    /**
     * Built-in type definition corresponding to the 'List<T>' class
     */
    val listType: BmmContainerType by lazy {
        BmmContainerType(anyType, listClass)
    }

    // ------------ Map<T:Ordered, Any> Type ------------

    /**
     * Built-in class definition corresponding to the 'Map<K,V>' class
     */
    val mapClass: BmmGenericClass by lazy {
        BmmGenericClass(BmmSourceArtifact("builtin"),BUILTIN_MAP_TYPE_NAME, "Built-in Map class", false)
    }

    /**
     * Built-in type definition corresponding to the 'Map<K,V>' class
     */
    val mapType: BmmIndexedContainerType by lazy {
        BmmIndexedContainerType(anyType, anyType, mapClass)
    }

    // ------------ List<Any> Type ------------

    const val INTERVAL_TYPE_NAME: String = "Interval"

    /**
     * Built-in class definition corresponding to the 'list<>' class
     */
    val intervalClass: BmmGenericClass by lazy {
        BmmGenericClass(BmmSourceArtifact("builtin"),INTERVAL_TYPE_NAME, "Built-in Interval<T> class", false)
    }

    /**
     * Built-in type definition corresponding to the 'list<T>' class
     */
    val intervalType: BmmGenericType by lazy {
        BmmGenericType(intervalClass)
    }
}
