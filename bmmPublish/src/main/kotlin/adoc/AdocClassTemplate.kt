package adoc

import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmClass
import bmmModel.type.BmmModelType
import bmmModel.type.BmmType
import bmmSerialiser.BmmSyntaxDefinitions
import splash.SplashDefinitions

/**
 * A simple Asciidoc template for a single class or enumeration.
 */
open class AdocClassTemplate {

    /**
     * ----------------------- Class preamble -----------------------
     */
    private val classPreambleTpl: String = """
[cols="^1,3,5"]
|===
"""

    fun makeClassPreamble(): String {
        return classPreambleTpl
    }
    
    /**
     * ----------------------- Class start -----------------------
     */
    private val classStartTpl: String = """
3+^h|{{builtinModifier}} {{abstractModifier}} *{{moduleMetaTypeName}} {{className}}*

h|*Description*
2+a|{{classDoc}}
"""

    fun makeClassStart(
        builtinModifier: String,
        abstractModifier: String,
        className: String,
        moduleMetaTypeName: String,
        classDoc: String
    ): String {
        return classStartTpl
            .replace("{{builtinModifier}}", builtinModifier)
            .replace("{{abstractModifier}}", abstractModifier)
            .replace("{{className}}", className)
            .replace("{{moduleMetaTypeName}}", moduleMetaTypeName)
            .replace("{{classDoc}}", classDoc)
    }

    /**
     * ------------------ Inheritance row; conditional ------------------
     */
    private val classInheritanceTpl: String = """
h|*Inherit*
2+|{{moduleInheritanceItems}}
"""

    fun makeClassInheritanceBlock(classes: List<String>): String {
        val str = classes.joinToString(",")
        return classInheritanceTpl.replace("{{moduleInheritanceItems}}", str)
    }

    /**
     * Inheritance row; conditional
     */
    private val classInheritanceItemTpl: String = "{{classNameLink}}"

    fun makeClassInheritanceItem(classNameLink: String): String {
        return classInheritanceItemTpl
            .replace("{{classNameLink}}", classNameLink)
    }

    /**
     * ------------------ FeatureGroup section header row ------------------
     */
    private val featureGroupTpl: String = """
h|
2+^h|*Feature Group "{{featureGroup}}"*
"""

    fun makeFeatureGroup(featureGroup: String): String {
        return featureGroupTpl
            .replace("{{featureGroup}}", featureGroup)
    }

    /**
     * ------------------ Property row (repeating) ------------------
     */
    private val propertyTpl: String = """
h|{{metaType}} +
  {{propMultiplicity}}
|*{{propName}}*: {{propType}}
a|{{propDoc}}
"""

    fun makePropertyRow(metaType: String,
                        propName: String,
                        propType: String,
                        propMultiplicity: String,
                        propDoc: String): String
    {
        return propertyTpl
            .replace("{{metaType}}", metaType)
            .replace("{{propName}}",  propName)
            .replace("{{propType}}",  propType)
            .replace("{{propMultiplicity}}", propMultiplicity)
            .replace("{{propDoc}}", propDoc)
    }
    
    /**
     * ------------------ Function row (repeating) ------------------
     */
    private val functionTpl: String = """
h|{{abstract}} {{metaType}}
|*{{routName}}* {{routParams}}: {{routType}}
a|{{routDoc}}
"""

    fun makeFunctionRow(abstractFlag: Boolean,
                        metaType: String,
                        routName: String,
                        routParams: List<String>,
                        routType: String,
                        routDoc: String): String
    {
        val routParamsStr = if (routParams.size > 1) "( +\n" + routParams.joinToString(", +\n") + ")" else ""
        return functionTpl
            .replace("{{abstract}}", if (abstractFlag) BmmSyntaxDefinitions.SYM_ABSTRACT else "")
            .replace("{{metaType}}", metaType)
            .replace("{{routName}}", routName)
            .replace("{{routParams}}", routParamsStr)
            .replace("{{routType}}", routType)
            .replace("{{routDoc}}", routDoc)
    }

    /**
     * ------------------ Procedure row (repeating) ------------------
     */
    private val procedureTpl: String = """
h|{{abstract}} {{metaType}}
|*{{routName}}* {{routParams}}
a|{{routDoc}}
"""

    fun makeProcedureRow(abstractFlag: Boolean,
                        metaType: String,
                         routName: String,
                         routParams: List<String>,
                        routDoc: String): String
    {
        val routParamsStr = if (routParams.size > 1) "( +\n" + routParams.joinToString(", +\n") + ")" else ""

        return procedureTpl
            .replace("{{abstract}}", if (abstractFlag) BmmSyntaxDefinitions.SYM_ABSTRACT else "")
            .replace("{{metaType}}", metaType)
            .replace("{{routName}}", routName)
            .replace("{{routParams}}", routParamsStr)
            .replace("{{routDoc}}", routDoc)
    }

    /**
     * ------------------ Enum types - value row (repeating) ------------------
     */
    private val enumValueTpl: String = """
h|
|*{{itemName}}* = {{itemValue}}
a|{{itemDoc}}
"""

    fun makeEnumValue(itemName: String,
                      itemValue: String,
                      itemDoc: String): String
    {
        return enumValueTpl
            .replace("{{itemName}}", itemName)
            .replace("{{itemValue}}", itemValue)
            .replace("{{itemDoc}}", itemDoc)
    }

    /**
     * ------------------ Invariant section row (fixed) ------------------
     */
    private val invariantSectionTpl: String = """
h|*Invariants*
"""

    fun makeInvariantSection(className: String, moduleMetaTypeName: String): String {
        return invariantSectionTpl
            .replace("{{className}}", className)
            .replace("{{moduleMetaTypeName}}", moduleMetaTypeName)
    }
    
    /**
     * Invariant row (repeating)
     */
    private val invariantTpl: String = """
2+a|__{{invName}}__: `{{invExpression}}`
"""

    fun makeInvariant(invName: String, invExpression: String): String {
        return invariantTpl
            .replace("{{invName}}", invName)
            .replace("{{invExpression}}", invExpression)
    }
    
    /**
     * ------------------ Table end ------------------
     */
    private val classEndTpl: String = """
|===
"""

    fun makeClassEnd(): String {
        return classEndTpl
    }

    companion object {
        const val ADOC_TABLE_SEP = "|"
        const val ADOC_TABLE_SEP_QUOTED = "\\|"
    }

}