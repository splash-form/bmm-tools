package org.splashform.publisher.plantuml

/**
 * The AsciiDoc of a UML diagram, with its title: its image ([makeImage], interactive, so that its
 * links work), or the block of its PlantUML text, rendered when the site is built ([makeClassDiag]).
 */
class UmlDiagTemplate {

    private val classDiagTpl: String = """
.{{diagTitle}}
[plantuml,opts=interactive,link=self]
....
{{umlDiagContents}}
....
"""

    private val imageTpl: String = """
.{{diagTitle}}
image::{{imageId}}[{{diagTitle}},opts=interactive]
"""

    /** The image [imageId] (an Antora resource id), titled [diagTitle]. */
    fun makeImage(diagTitle: String, imageId: String): String =
        imageTpl.replace("{{diagTitle}}", diagTitle).replace("{{imageId}}", imageId)

    fun makeClassDiag(diagTitle: String, umlDiagContents: String): String {
        return classDiagTpl
            .replace("{{diagTitle}}", diagTitle)
            .replace("{{umlDiagContents}}", umlDiagContents)
    }
}
