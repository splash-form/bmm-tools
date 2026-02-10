open class AdocModuleTemplate {

    /**
     * Heading
     */
    val heading: String = $$"""
=== ${class_name} ${module_meta_type_name}
"""

    /**
     * Table start
     */
    val tableStart: String = $$"""
[cols="^1,3,5"]
|===
"""

    /**
     * Table class rows
     */
    val moduleSectionBlock: String = $$"""
h|*${module_meta_type_name}*
2+^h|*${class_name}*

h|*Description*
2+a|${class_doc}.
"""

    /**
     * Properties section header row (fixed)
     */
    val propertiesSectionRow: String = """
h|*Properties*
^h|*Signature*
^h|*Meaning*
"""

    /**
     * Property row (repeating)
     */
    open val propertyRow: String = ""

    /**
     * Functions section header row (fixed)
     */
    val functionsSectionRow: String = """
h|*Functions*
^h|*Signature*
^h|*Meaning*
"""

    /**
     * Function row (repeating)
     */
    val functionRow: String = $$"""
h|*1..1*
|*${func_name}*: `link:${func_type_link}[${func_type_base}^]${func_type_generics}`
a|${func_doc}
"""

    /**
     * Invariant section row (fixed)
     */
    val invariantSectionRow: String = """
h|*Invariants*
"""

    /**
     * Invariant row (repeating)
     */
    val invariantRow: String = $$"""
2+a|__${inv_name}__: `${inv_expression}`
"""

    /**
     * Table end
     */
    val tableEnd: String = """
|===
"""
}