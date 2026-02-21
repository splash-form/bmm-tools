package plantuml

class UmlDiagTemplate {

    private val classDiagTpl: String = """
.{{diagTitle}}
[plantuml]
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