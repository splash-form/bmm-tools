package org.splashform.publisher.plantuml

class UmlDiagTemplate {

    private val classDiagTpl: String = """
.{{diagTitle}}
[plantuml,opts=interactive,link=self]
....
skinparam groupInheritance 2
skinparam citedClassColor #FDFDFD

{{umlDiagContents}}
....
"""

    fun makeClassDiag(diagTitle: String, umlDiagContents: String): String {
        return classDiagTpl
            .replace("{{diagTitle}}", diagTitle)
            .replace("{{umlDiagContents}}", umlDiagContents)
    }
}
