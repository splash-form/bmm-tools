object AdocClassTemplate: AdocModuleTemplate() {

    /**
     * Property row (repeating)
     */
    override val propertyRow: String = $$"""
h|*1..1*
|*${prop_name}*: `link:${prop_type_link}[${prop_type_base}^]${prop_type_generics}`
a|${prop_doc}
"""

}