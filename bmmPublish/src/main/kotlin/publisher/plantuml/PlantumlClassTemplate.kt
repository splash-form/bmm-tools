package org.splashform.publisher.plantuml

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions

/**
 * A simple PlantUML template for a single class or enumeration.
 */
object PlantumlClassTemplate {

    /**
     * ----------------------- Class preamble -----------------------
     */
    private val classPreambleTpl: String = """
"""

    fun makeClassPreamble(): String {
        return classPreambleTpl
    }

    /**
     * ----------------------- Class start -----------------------
     */
    private val classStartTpl: String = """{{abstract}}{{classMetaType}} {{className}}{{classLink}} {
"""

    fun makeClassStart(
        classAbstract: Boolean,
        classMetaType: String,
        className: String,
        classLink: String?
        ): String {
        require(plantUmlMetaTypes.containsKey(classMetaType)){"BMM metatype $classMetaType does not exist"}
        return classStartTpl
            .replace("{{abstract}}", if (classAbstract) "abstract " else "")
            .replace("{{classMetaType}}", plantUmlMetaTypes[classMetaType]!!)
            .replace("{{className}}", className)
            .replace("{{classLink}}", classLink?.let { it -> " [[$it]]" } ?: "")
    }

    /**
     * ------------------ Inheritance row; conditional ------------------
     */
    private val classInheritanceTpl: String = """{{classInheritanceItems}}
"""

    fun makeClassInheritanceBlock(className: String, ancestorClassNames: List<String>): String {
        val str: String = ancestorClassNames.joinToString(separator = "\n") {
            it -> makeClassInheritanceItem(it, className)
        }
        return classInheritanceTpl.replace("{{classInheritanceItems}}", str)
    }

    /**
     * Inheritance row; conditional
     */
    private val classInheritanceItemTpl: String = """
{{className}} -[#gray]up-|> {{ancestorClassName}}
"""

    fun makeClassInheritanceItem(ancestorClassName: String,
                                 className: String): String
    {
        return classInheritanceItemTpl
            .replace("{{ancestorClassName}}", ancestorClassName)
            .replace("{{className}}", className)
    }

    /**
     * ------------------ Feature group ------------------
     */
    private val featureGroupTpl: String = """        .. {{featureGroup}} ..
"""

    fun makeFeatureGroup(featureGroup: String): String {
        return featureGroupTpl
            .replace("{{featureGroup}}", featureGroup)
    }

    /**
     * ------------------ Property row (repeating) ------------------
     */
    private val propertyTpl: String = """        {{propSignature}}
"""

    fun makeProperty(propSignature: String): String
    {
        return propertyTpl
            .replace("{{propSignature}}", propSignature)
    }

    private val propertyRelationSingleTpl: String = """
{{sourceClassName}} *--> "{{propMultiplicity}} {{propertyName}}" {{targetClassName}}
"""

    fun makePropertyRelationSingle(
        sourceClassName: String,
        propertyName: String,
        propMultiplicity: String,
        targetClassName: String): String
    {
        return propertyRelationSingleTpl
            .replace("{{sourceClassName}}", sourceClassName)
            .replace("{{propertyName}}", propertyName)
            .replace("{{propMultiplicity}}", propMultiplicity)
            .replace("{{targetClassName}}", targetClassName)
    }

    private val propertyRelationMultipleTpl: String = """
{{sourceClassName}} *--> "0..* {{propertyName}}" {{targetClassName}}
"""

    fun makePropertyRelationMultiple(
        sourceClassName: String,
        propertyName: String,
        targetClassName: String): String
    {
        return propertyRelationMultipleTpl
            .replace("{{sourceClassName}}", sourceClassName)
            .replace("{{propertyName}}", propertyName)
            .replace("{{targetClassName}}", targetClassName)
    }

    /**
     * ------------------ Function row (repeating) ------------------
     */
    private val functionTpl: String = """        {{funcSignature}}
"""

    fun makeFunction(funcSignature: String): String
    {
        return functionTpl
            .replace("{{funcSignature}}", funcSignature)
    }

    /**
     * ------------------ Enum types - value row (repeating) ------------------
     */
    private val enumValueTpl: String = """        {{itemName}}
"""

    fun makeEnumValue(itemName: String,
                      itemValue: String): String
    {
        return enumValueTpl
            .replace("{{itemName}}", itemName)
            .replace("{{itemValue}}", itemValue)
    }

    /**
     * ------------------ Invariant section row (fixed) ------------------
     */
    private val invariantSectionTpl: String = """
"""

    fun makeInvariantSection(className: String, classMetaTypeName: String): String {
        return invariantSectionTpl
            .replace("{{className}}", className)
            .replace("{{classMetaTypeName}}", classMetaTypeName)
    }

    /**
     * Invariant row (repeating)
     */
    private val invariantTpl: String = """        {{invName}}: {{invExpression}}
"""

    fun makeInvariant(invName: String, invExpression: String): String {
        return invariantTpl
            .replace("{{invName}}", invName)
            .replace("{{invExpression}}", invExpression)
    }

    /**
     * ------------------ Class end ------------------
     */
    private val classEndTpl: String = """}
"""

    fun makeClassEnd(): String {
        return classEndTpl
    }

    /**
     * ----------------------- Empty class -----------------------
     */
    private val emptyClassTpl: String = """{{abstract}}{{classMetaType}} "{{classPackage}}.\n{{classSignature}}" as {{className}}{{classLink}} #FDFDFD {
}
"""

    fun makeEmptyClass(
        classPackage: String,
        classAbstract: Boolean,
        classMetaType: String,
        className: String,
        classLink: String?,
        classSignature: String = className
    ): String {
        require(plantUmlMetaTypes.containsKey(classMetaType)){"BMM metatype $classMetaType does not exist"}
        return emptyClassTpl
            .replace("{{classPackage}}", classPackage)
            .replace("{{classSignature}}", classSignature)
            .replace("{{abstract}}", if (classAbstract) "abstract " else "")
            .replace("{{classMetaType}}", plantUmlMetaTypes[classMetaType]!!)
            .replace("{{className}}", className)
            .replace("{{classLink}}", classLink?.let { it -> "  [[$it]]" } ?: "")
    }

    /**
     * Convert BMM metatypes to PlantUml metatypes.
     * TODO: create dedicated PlantUml constants class
     */
    val plantUmlMetaTypes: Map<String, String> = mutableMapOf(
        BmmSyntaxDefinitions.SYM_CLASS to "class",
        BmmSyntaxDefinitions.SYM_ENUMERATION to "enum"
    )

}