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

    fun makeClassInheritanceBlock(classes: List<BmmClass>): String {
        val str = classes.joinToString(",") { it ->
            linkForClass(it)
        }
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
|*{{propName}}*: {{propTypeLink}}{{propTypeGenerics}}
a|{{propDoc}}
"""

    fun makePropertyRow(metaType: String,
                        propName: String,
                        propTypeClass: BmmClass?,
                        propTypeGenerics: List<String>,
                        propMultiplicity: String,
                        propDoc: String): String
    {
        var genParamsStr: String = propTypeGenerics.joinToString(separator = ",")
        if (genParamsStr.isNotEmpty())
            genParamsStr = "<$genParamsStr>"

        return propertyTpl
            .replace("{{metaType}}", metaType)
            .replace("{{propName}}", propName)
            .replace("{{propTypeLink}}", if (propTypeClass != null) linkForClass(propTypeClass) else "")
            .replace("{{propTypeGenerics}}", genParamsStr)
            .replace("{{propMultiplicity}}", propMultiplicity)
            .replace("{{propDoc}}", propDoc)
    }
    
    /**
     * ------------------ Function row (repeating) ------------------
     */
    private val functionTpl: String = """
h|{{abstract}} {{metaType}}
|*{{funcName}}*{{funcParams}}: {{funcTypeLink}}{{funcTypeGenerics}}
a|{{funcDoc}}
"""

    fun makeFunctionRow(abstractFlag: Boolean,
                        metaType: String,
        funcName: String,
        funcParams: List<String>,
                        funcTypeClass: BmmClass?,
        funcTypeGenerics: List<String>,
        funcDoc: String): String
    {
        var paramsStr: String = funcParams.joinToString(separator = ",")
        if (paramsStr.length > 1)
            paramsStr = "(${paramsStr})"
        var genParamsStr: String = funcTypeGenerics.joinToString(separator = ",")
        if (genParamsStr.isNotEmpty())
            genParamsStr = "<$genParamsStr>"


        return functionTpl
            .replace("{{abstract}}", if (abstractFlag) BmmSyntaxDefinitions.SYM_ABSTRACT else "")
            .replace("{{metaType}}", metaType)
            .replace("{{funcName}}", funcName)
            .replace("{{funcParams}}", paramsStr)
            .replace("{{funcTypeLink}}", if (funcTypeClass != null) linkForClass(funcTypeClass) else "")
            .replace("{{funcTypeGenerics}}", genParamsStr)
            .replace("{{funcDoc}}", funcDoc)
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

    /**
     * convert a type to a link pointing to the documentation of its class
     */
    private fun linkForClass (bmmClass: BmmClass): String {
        val pkgChain = bmmClass.packagePath.split(BmmDefinitions.PACKAGE_NAME_DELIMITER)
        val xrefTail = ".adoc#_class_${bmmClass.name.lowercase()}[${bmmClass.name}]"

        //
        // In the SPLASH system, the 'domain' level has top-level packages that are the names of
        // domains, e.g. 'healthcare'; the names of pages for this level follow the structure
        //   domain:domain-healthcare-care_record.adoc, where the first 'domain' is an Antora
        // component name.
        //
        // For other levels, the pattern is:
        //   foundation:foundation-social_entity.adoc
        //
        val xrefHead =
            if (pkgChain[0] == SplashDefinitions.DOMAIN_COMPONENT_NAME)
                "xref:${pkgChain[0]}:${pkgChain[0]}-${pkgChain[1]}-${pkgChain[2]}"
            else
                "xref:${pkgChain[0]}:${pkgChain[0]}-${pkgChain[1]}"

        return "$xrefHead$xrefTail"
    }
}