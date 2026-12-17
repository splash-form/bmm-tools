package org.splashform.publisher.plantuml

/** The AsciiDoc block of a PlantUML diagram: its title, and the text of the diagram (see [PlantUmlPackageDiagram.text]). */
class UmlDiagTemplate {

    private val classDiagTpl: String = """
.{{diagTitle}}
[plantuml,opts=interactive,link=self]
....
{{umlDiagContents}}
....
"""

    fun makeClassDiag(diagTitle: String, umlDiagContents: String): String {
        return classDiagTpl
            .replace("{{diagTitle}}", diagTitle)
            .replace("{{umlDiagContents}}", umlDiagContents)
    }
}
