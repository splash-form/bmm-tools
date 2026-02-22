package plantuml

class UmlDiagTemplate {

    private val classDiagTpl: String = """
.{{diagTitle}}
[plantuml]
....
skinparam groupInheritance 2

{{umlDiagContents}}
....
"""

    fun makeClassDiag(diagTitle: String, umlDiagContents: String): String {
        return classDiagTpl
            .replace("{{diagTitle}}", diagTitle)
            .replace("{{umlDiagContents}}", umlDiagContents)
    }
}
