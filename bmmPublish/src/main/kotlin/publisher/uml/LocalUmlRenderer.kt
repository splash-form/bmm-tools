package org.splashform.publisher.uml

import java.io.ByteArrayOutputStream
import net.sourceforge.plantuml.FileFormat
import net.sourceforge.plantuml.FileFormatOption
import net.sourceforge.plantuml.SourceStringReader
import net.sourceforge.plantuml.error.PSystemError
import net.sourceforge.plantuml.klimt.color.ColorMapper
import org.splashform.publisher.plantuml.PlantUmlDependencyDiagram

/**
 * The renderer of PlantUML texts in the tools (the PlantUML library, its MIT build), with its
 * built-in layout (Smetana, `!pragma layout smetana`, added to texts that choose no layout), so
 * that Graphviz is not needed; nothing is sent anywhere. If [dark], in PlantUML's dark mode (for
 * the screen, e.g. a dark theme; the images of the repositories and sites are light): its own
 * colours made dark, and the boxes of the classes of other packages ([CITED_COLOUR], which it
 * would leave as they are) in [DARK_CITED_COLOUR]; other colours written in the text unchanged.
 */
class LocalUmlRenderer(dark: Boolean = false) : UmlRenderer {
    val dark: Boolean = dark

    override val description: String = "PlantUML (local, Smetana layout${if (dark) ", dark" else ""})"

    override fun render(text: String, format: UmlImageFormat): UmlRenderResult = try {
        val (source, addedLine) = withSmetanaLayout(if (dark) text.replace(CITED_COLOUR, DARK_CITED_COLOUR, ignoreCase = true) else text)
        val reader = SourceStringReader(source)
        val diagram = reader.blocks.firstOrNull()?.diagram
        when {
            diagram == null -> UmlRenderResult.Failed("no diagram: the text has no @startuml ... @enduml")
            diagram is PSystemError -> UmlRenderResult.Failed(errorMessage(diagram, addedLine))
            else -> {
                val out = ByteArrayOutputStream()
                val option = FileFormatOption(if (format == UmlImageFormat.PNG) FileFormat.PNG else FileFormat.SVG)
                reader.outputImage(out, if (dark) option.withColorMapper(ColorMapper.DARK_MODE) else option)
                UmlRenderResult.Rendered(out.toByteArray(), format)
            }
        }
    } catch (e: Exception) {
        UmlRenderResult.Failed("PlantUML: ${e.message ?: e.javaClass.simpleName}")
    }

    /**
     * The message of [error], with the number of its line in the text given (from 1), not
     * counting the line added after the line [addedLine] (0-based; -1 if none).
     */
    private fun errorMessage(error: PSystemError, addedLine: Int): String {
        val first = error.firstError
        val line = first?.lineLocation?.position?.let { it -> if (addedLine in 0 until it) it else it + 1 }
        return listOfNotNull(line?.let { it -> "line $it" }, first?.error ?: error.warningOrError).joinToString(": ")
    }

    /**
     * [text] with the Smetana layout pragma after its `@startuml` line, unless it chooses a
     * layout; and the index of the line after which it was added (-1 if not).
     */
    private fun withSmetanaLayout(text: String): Pair<String, Int> {
        if (LAYOUT_PRAGMA.containsMatchIn(text)) return text to -1
        val start = START_LINE.find(text) ?: return text to -1
        val end = start.range.last + 1
        val startLine = text.substring(0, start.range.first).count { it -> it == '\n' }
        return (text.substring(0, end) + "\n" + SMETANA_PRAGMA + text.substring(end)) to startLine
    }

    companion object {
        const val SMETANA_PRAGMA: String = "!pragma layout smetana"

        /** The colour of the boxes of the classes of other packages, pale, in the texts generated. */
        const val CITED_COLOUR: String = PlantUmlDependencyDiagram.CITED_COLOUR

        /** Their colour in dark mode: between its background (`#1B1B1B`) and its boxes (`#313139`). */
        const val DARK_CITED_COLOUR: String = "#25252B"
        private val LAYOUT_PRAGMA = Regex("""(?m)^\s*!pragma\s+layout\b""")
        private val START_LINE = Regex("""(?m)^\s*@start\w*[^\n]*""")
    }
}
