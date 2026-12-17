package org.splashform.publisher.uml

import java.io.ByteArrayOutputStream
import net.sourceforge.plantuml.FileFormat
import net.sourceforge.plantuml.FileFormatOption
import net.sourceforge.plantuml.SourceStringReader
import net.sourceforge.plantuml.error.PSystemError

/**
 * The renderer of PlantUML texts in the tools (the PlantUML library, its MIT build), with its
 * built-in layout (Smetana, `!pragma layout smetana`, added to texts that choose no layout), so
 * that Graphviz is not needed; nothing is sent anywhere.
 */
class LocalUmlRenderer : UmlRenderer {
    override val description: String = "PlantUML (local, Smetana layout)"

    override fun render(text: String, format: UmlImageFormat): UmlRenderResult = try {
        val (source, addedLine) = withSmetanaLayout(text)
        val reader = SourceStringReader(source)
        val diagram = reader.blocks.firstOrNull()?.diagram
        when {
            diagram == null -> UmlRenderResult.Failed("no diagram: the text has no @startuml ... @enduml")
            diagram is PSystemError -> UmlRenderResult.Failed(errorMessage(diagram, addedLine))
            else -> {
                val out = ByteArrayOutputStream()
                reader.outputImage(out, FileFormatOption(if (format == UmlImageFormat.PNG) FileFormat.PNG else FileFormat.SVG))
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
        private val LAYOUT_PRAGMA = Regex("""(?m)^\s*!pragma\s+layout\b""")
        private val START_LINE = Regex("""(?m)^\s*@start\w*[^\n]*""")
    }
}
