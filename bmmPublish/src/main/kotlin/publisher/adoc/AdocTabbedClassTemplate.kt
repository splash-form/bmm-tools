package org.splashform.publisher.adoc

/**
 * A simple Asciidoc template for a tabbed block containing multiple views
 * of a class, enumeration or other.
 */
open class AdocTabbedClassTemplate {

    /**
     * ----------------------- Heading ------------------------------
     */
    val classSectionTabbed: String = """
=== {{moduleMetaTypeName.sc}} {{className}}

[tabs]
======
Source::
+
include::{{className}}.adoc[]

Flat::
+
include::{{className}}-flat.adoc[]

Props::
+
include::{{className}}-properties.adoc[]

Props(flat)::
+
include::{{className}}-properties-flat.adoc[]

{{bmml}}
======
"""

    val bmmlTpl: String = """
BMML::
+
[source,bmml]
----
include::{{className}}.bmml[]
----
"""

    fun makeClassSectionTabbed(
        moduleMetaTypeName: String,
        className: String,
        includeBmml: Boolean
    ): String {
        val bmmlSection = if (includeBmml) bmmlTpl.replace("{{className}}", className) else ""

        return classSectionTabbed
            .replace("{{moduleMetaTypeName.sc}}", moduleMetaTypeName.replaceFirstChar { it.uppercase() })
            .replace("{{className}}", className)
            .replace("{{bmml}}", bmmlSection)
    }

}