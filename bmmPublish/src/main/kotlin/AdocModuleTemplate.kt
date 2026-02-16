/**
 * A simple Asciidoc template for a single module, i.e. class, enumeration
 * or other.
 */
open class AdocModuleTemplate {

    /**
     * ----------------------- Table start -----------------------
     */
    val tableStart: String = """
[cols="^1,3,5"]
|===
"""

    fun makeTableStart(): String {
        return tableStart
    }
    
    /**
     * ----------------------- Table class rows -----------------------
     */
    val moduleSectionBlock: String = """
h|
2+^h|{{builtinModifier}} {{abstractModifier}} *{{moduleMetaTypeName}} {{className}}*

h|*Description*
2+a|{{classDoc}}
"""

    fun makeModuleSectionBlock(
        builtinModifier: String,
        abstractModifier: String,
        className: String,
        moduleMetaTypeName: String,
        classDoc: String
    ): String {
        return moduleSectionBlock
            .replace("{{builtinModifier}}", builtinModifier)
            .replace("{{abstractModifier}}", abstractModifier)
            .replace("{{className}}", className)
            .replace("{{moduleMetaTypeName}}", moduleMetaTypeName)
            .replace("{{classDoc}}", classDoc)
    }

    /**
     * ------------------ Inheritance row; conditional ------------------
     */
    val moduleInheritanceBlock: String = """
h|*Inherit*
2+|`{{moduleInheritanceItems}}`
"""

    fun makeModuleInheritanceBlock(classNames: List<String>): String {
        val str: String = classNames.joinToString(separator = ",") {
            it -> makeModuleInheritanceItem(it)
        }
        return moduleInheritanceBlock.replace("{{moduleInheritanceItems}}", str)
    }

    /**
     * Inheritance row; conditional
     */
    val moduleInheritanceItem: String = "<<{{className}}_class,{{className}}>>"

    fun makeModuleInheritanceItem(className: String): String {
        return moduleInheritanceItem.replace("{{className}}", className)
    }

    /**
     * ------------------ FeatureGroup section header row ------------------
     */
    val featureGroupSectionRow: String = """
3+h|*Feature Group {{featureGroup}}*
"""

    fun makeFeatureGroupSectionRow(featureGroup: String): String {
        return featureGroupSectionRow
            .replace("{{featureGroup}}", featureGroup)
    }

    /**
     * ------------------ Property row (repeating) ------------------
     */
    val propertyRow: String = """
h|*{{propMultiplicity}}*
|*{{propName}}*: `link:{{propTypeLink}}[{{propTypeBase}}^]{{propTypeGenerics}}`
a|{{propDoc}}
"""

    fun makePropertyRow(propName: String,
                        propTypeLink: String,
                        propTypeBase: String,
                        propTypeGenerics: List<String>,
                        propMultiplicity: String,
                        propDoc: String): String
    {
        val genParamsStr: String = propTypeGenerics.joinToString(separator = ",")

        return propertyRow
            .replace("{{propName}}", propName)
            .replace("{{propTypeLink}}", propTypeLink)
            .replace("{{propTypeBase}}", propTypeBase)
            .replace("{{propTypeGenerics}}", genParamsStr)
            .replace("{{propMultiplicity}}", propMultiplicity)
            .replace("{{propDoc}}", propDoc)
    }
    
    /**
     * ------------------ Function row (repeating) ------------------
     */
    val functionRow: String = """
h|
|*{{funcName}}*({{funcParams}}): `link:{{funcTypeLink}}[{{funcTypeBase}}^]{{funcTypeGenerics}}`
a|{{funcDoc}}
"""

    fun makeFunctionRow(funcName: String,
                        funcParams: List<String>,
                        funcTypeLink: String,
                        funcTypeBase: String,
                        funcTypeGenerics: List<String>,
                        funcDoc: String): String
    {
        val paramsStr: String = funcParams.joinToString(separator = ",")
        val genParamsStr: String = funcTypeGenerics.joinToString(separator = ",")

        return functionRow
            .replace("{{funcName}}", funcName)
            .replace("{{funcParams}}", paramsStr)
            .replace("{{funcTypeLink}}", funcTypeLink)
            .replace("{{funcTypeBase}}", funcTypeBase)
            .replace("{{funcTypeGenerics}}", genParamsStr)
            .replace("{{funcDoc}}", funcDoc)
    }

    /**
     * ------------------ Enum types - value row (repeating) ------------------
     */
    val enumValueRow: String = """
h|
|*{{itemName}}* {{itemValue}}`
a|{{itemDoc}}
"""

    fun makeEnumValueRow(itemName: String,
                        itemValue: String,
                        itemDoc: String): String
    {
        return enumValueRow
            .replace("{{itemName}}", itemName)
            .replace("{{itemValue}}", itemValue)
            .replace("{{itemDoc}}", itemDoc)
    }

    /**
     * ------------------ Invariant section row (fixed) ------------------
     */
    val invariantSectionRow: String = """
h|*Invariants*
"""

    fun makeInvariantSectionRow(className: String, moduleMetaTypeName: String): String {
        return invariantSectionRow
            .replace("{{className}}", className)
            .replace("{{moduleMetaTypeName}}", moduleMetaTypeName)
    }
    
    /**
     * Invariant row (repeating)
     */
    val invariantRow: String = """
2+a|__{{invName}}__: `{{invExpression}}`
"""

    fun makeInvariantRow(invName: String, invExpression: String): String {
        return invariantRow
            .replace("{{invName}}", invName)
            .replace("{{invExpression}}", invExpression)
    }
    
    /**
     * ------------------ Table end ------------------
     */
    val tableEnd: String = """
|===
"""

    fun makeTableEnd(): String {
        return tableEnd
    }

    companion object {
        const val ADOC_TABLE_SEP = "|"
        const val ADOC_TABLE_SEP_QUOTED = "\\|"
    }
}