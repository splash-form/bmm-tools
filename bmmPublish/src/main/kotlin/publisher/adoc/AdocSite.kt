package org.splashform.publisher.adoc

/**
 * Asciidoc helpers for the generated pages of the terminology and knowledge resources of an Antora
 * site: the start of a page, tables, cells and language tabs.
 */
object AdocSite {

    /** The suffix of the names of generated pages (and navigation files). */
    const val GEN: String = "-gen"

    /** The id of the group of the language tabs: choosing a language in one shows it in all (and is remembered). */
    const val LANGUAGE_SYNC_GROUP: String = "language"

    /** The characters that Asciidoc may take as markup in a cell's text. */
    private val MARKUP: Regex = Regex("""[*_^~#`+\[\]{}<>&\\']""")

    /** The start of a page titled [title]. */
    fun pageStart(title: String): String = "include::ROOT:partial\$includes.adoc[]\n\n= $title\n\n"

    /**
     * A table of columns of [cols] (relative widths, e.g. `1,4`), of [header] (none if empty), and
     * of [rows] (cells already in Asciidoc, e.g. by [cell]).
     */
    fun table(cols: String, header: List<String>, rows: List<List<String>>): String = buildString {
        append("[cols=\"$cols\"${if (header.isNotEmpty()) ",options=\"header\"" else ""}]\n")
        append("|===\n")
        if (header.isNotEmpty())
            append(header.joinToString(" ") { it -> "|$it" }).append("\n\n")
        rows.forEach { row ->
            row.forEach { it -> append("|").append(it).append("\n") }
            append("\n")
        }
        append("|===\n")
    }

    /** [text] as the text of a cell: as it is, unless it has markup characters, then passed through. */
    fun cell(text: String): String {
        val escaped = text.replace("|", "\\|")
        return when {
            MARKUP.containsMatchIn(text) -> "pass:c[${escaped.replace("]", "\\]")}]"
            else -> escaped
        }
    }

    /**
     * Tabs of the languages (the keys of [includes], in order), each the include of its value,
     * synchronised across the pages (see [LANGUAGE_SYNC_GROUP]).
     */
    fun languageTabs(includes: Map<String, String>): String = buildString {
        append("[tabs%sync,sync-group-id=$LANGUAGE_SYNC_GROUP]\n")
        append("====\n")
        includes.forEach { (language, target) ->
            append("$language::\n+\ninclude::$target[]\n\n")
        }
        append("====\n")
    }
}
