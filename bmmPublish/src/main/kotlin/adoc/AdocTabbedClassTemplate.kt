package adoc

/**
 * A simple Asciidoc template for a tabbed block containing multiple views
 * of a class, enumeration or other.
 */
open class AdocTabbedClassTemplate {

    /**
     * ----------------------- Heading ------------------------------
     */
    val classSectionTabbed: String = """
=== {{moduleMetaTypeName}} {{className}}

[tabs]
======
Diff::
+
include::{{className}}.adoc[]

Flat::
+
include::{{className}}-flat.adoc[]

Props(diff)::
+
include::{{className}}-properties.adoc[]

Props(flat)::
+
include::{{className}}-properties-flat.adoc[]
======
"""
    
    fun makeClassSectionTabbed(
        moduleMetaTypeName: String,
        className: String
    ): String {
        return classSectionTabbed
            .replace("{{moduleMetaTypeName}}", moduleMetaTypeName)
            .replace("{{className}}", className)
    }

    companion object {
        const val ANTORA_MODULE_ROOT = "ROOT:example\$bmm"
    }
}