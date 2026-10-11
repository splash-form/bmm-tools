package org.splashform.publisher.adoc

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions

/**
 * A simple Asciidoc template for a single class or enumeration.
 */
open class AdocClassTemplate {

    /**
     * ----------------------- Class preamble -----------------------
     */

    //
    // Original table header in openEHR is [cols="^1,3.5"]
    //
    private val classPreambleTpl: String = """
[%autowidth.stretch]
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

    private val classStartTplTerse: String = """
3+^h|{{builtinModifier}} {{abstractModifier}} *{{moduleMetaTypeName}} {{className}}*

"""

    fun makeClassStart(
        builtinModifier: String,
        abstractModifier: String,
        className: String,
        moduleMetaTypeName: String,
        classDoc: String
    ): String {
        return (if (!classDoc.isEmpty()) classStartTpl else classStartTplTerse)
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
2+^h|*{{featureGroup}}*
"""

    fun makeFeatureGroup(featureGroup: String): String {
        return featureGroupTpl
            .replace("{{featureGroup}}", featureGroup)
    }

    /**
     * ------------------ Property row (repeating) ------------------
     */
    private val propertyTpl: String = """
h|{{override}}{{metaType}} +
  {{propMultiplicity}}
|*{{propName}}*: {{propType}}
a|{{propDoc}}
"""

    private val tersePropertyTpl: String = """
h|{{propMultiplicity}}
|*{{propName}}*: {{propType}}
a|{{propDoc}}
"""

    fun makePropertyRow(isOverride: Boolean,
                        metaType: String,
                        propName: String,
                        propType: String,
                        propMultiplicity: String,
                        propDoc: String): String
    {
        val tpl = if (metaType.isEmpty()) tersePropertyTpl else propertyTpl
        return tpl
            .replace("{{override}}", if (isOverride) "${BmmSyntaxDefinitions.SYM_OVERRIDE} " else "")
            .replace("{{metaType}}", metaType)
            .replace("{{propName}}",  propName)
            .replace("{{propType}}",  propType)
            .replace("{{propMultiplicity}}", propMultiplicity)
            .replace("{{propDoc}}", propDoc)
    }

    private val constTpl: String = """
h|{{metaType}} +
  {{propMultiplicity}}
|*{{propName}}*: {{propType}} = +
  {{propValue}}
a|{{propDoc}}
"""

    fun makeConstRow(metaType: String,
                        propName: String,
                        propType: String,
                        propMultiplicity: String,
                        propDoc: String,
                        propValue: String): String
    {
        return constTpl
            .replace("{{metaType}}", metaType)
            .replace("{{propName}}",  propName)
            .replace("{{propType}}",  propType)
            .replace("{{propMultiplicity}}", propMultiplicity)
            .replace("{{propDoc}}", propDoc)
            .replace("{{propValue}}", AsciidocFormatter.escapeColumnSeparator (propValue))
    }

    /**
     * ------------------ Pre and post-conditions ------------------
     */
    private val precondTpl: String = """ +
 +
  *pre_cond* +
{{conds}}
"""

    private val postcondTpl: String = """ +
 +
  *post_cond* +
{{conds}}
"""

    private val aliasesTpl: String = """ +
  *alias* {{aliases}}
"""

    /**
     * ------------------ Function row (repeating) ------------------
     */
    private val functionTpl: String = """
h|{{override}}{{abstract}}{{metaType}}
|*{{routName}}* {{routParams}}: {{routType}}{{aliases}}{{preconds}}{{postconds}}
a|{{routDoc}}
"""

    fun makeFunctionRow(isOverride: Boolean,
                        abstractFlag: Boolean,
                        metaType: String,
                        routName: String,
                        routParams: List<String>,
                        routType: String,
                        routDoc: String,
                        preconds: List<String>,
                        postconds: List<String>,
                        aliases: String
    ): String
    {
        val routParamsStr = if (routParams.size > 0) "( +\n" + routParams.joinToString(", +\n") + ")" else ""

        val precondsStr =
            if (preconds.isNotEmpty())
                precondTpl.replace("{{conds}}", preconds.joinToString("; +\n    ", "    ", ";"))
            else ""

        val postcondsStr =
            if (postconds.isNotEmpty())
                postcondTpl.replace("{{conds}}", postconds.joinToString("; +\n    ", "    ", ";"))
            else ""

        val aliasesStr =
            if (aliases.isNotEmpty())
                aliasesTpl.replace("{{aliases}}", aliases)
            else ""

        return functionTpl
            .replace("{{override}}", if (isOverride) "${BmmSyntaxDefinitions.SYM_OVERRIDE} " else "")
            .replace("{{abstract}}", if (abstractFlag) "${BmmSyntaxDefinitions.SYM_ABSTRACT} " else "")
            .replace("{{metaType}}", metaType)
            .replace("{{routName}}", routName)
            .replace("{{routParams}}", routParamsStr)
            .replace("{{routType}}", routType)
            .replace("{{routDoc}}", routDoc)
            .replace("{{preconds}}", precondsStr)
            .replace("{{postconds}}", postcondsStr)
            .replace("{{aliases}}", aliasesStr)

    }

    /**
     * ------------------ Procedure row (repeating) ------------------
     */
    private val procedureTpl: String = """
h|{{override}}{{abstract}}{{metaType}}
|*{{routName}}* {{routParams}}{{preconds}}{{postconds}}
a|{{routDoc}}
"""

    fun makeProcedureRow(isOverride: Boolean,
                         abstractFlag: Boolean,
                        metaType: String,
                         routName: String,
                         routParams: List<String>,
                        routDoc: String,
                         preconds: List<String>,
                         postconds: List<String>
    ): String
    {
        val routParamsStr = if (routParams.size > 0) "( +\n" + routParams.joinToString(", +\n") + ")" else ""

        val precondsStr =
            if (preconds.isNotEmpty())
                precondTpl.replace("{{conds}}", preconds.joinToString("; +\n    ", "    ", ";"))
            else ""

        val postcondsStr =
            if (postconds.isNotEmpty())
                postcondTpl.replace("{{conds}}", postconds.joinToString("; +\n    ", "    ", ";"))
            else ""

        return procedureTpl
            .replace("{{override}}", if (isOverride) "${BmmSyntaxDefinitions.SYM_OVERRIDE} " else "")
            .replace("{{abstract}}", if (abstractFlag) "${BmmSyntaxDefinitions.SYM_ABSTRACT} " else "")
            .replace("{{metaType}}", metaType)
            .replace("{{routName}}", routName)
            .replace("{{routParams}}", routParamsStr)
            .replace("{{routDoc}}", routDoc)
            .replace("{{preconds}}", precondsStr)
            .replace("{{postconds}}", postcondsStr)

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
2+a|
{{invariants}}
"""

    fun makeInvariantSection(invariants: List<String>): String {
        return invariantSectionTpl
            .replace("{{invariants}}", invariants.joinToString(""))
    }
    
    /**
     * Invariant row (repeating)
     */
    private val invariantTpl: String = """
h|
2+a|{{invExpression}};
"""

    fun makeInvariant(invExpression: String): String {
        return invariantTpl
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