package org.splashform.publisher.adoc

import org.splashform.publisher.writer.Formatter

class AsciidocFormatter  {
    companion object : Formatter {

        override fun bold(text: String): String {
            return if (text.trim().isEmpty()) "" else "**${text}**"
        }

        override fun monospace(text: String): String {
            return if (text.trim().isEmpty()) "" else "`${text}`"
        }

        override fun italicMonospace(text: String): String {
            return if (text.trim().isEmpty()) "" else "`_${text}_`"
        }

        override fun italic(text: String): String {
            return if (text.trim().isEmpty()) "" else "__${text}__"
        }

        override fun italicBoldMonospace(text: String): String {
            return if (text.trim().isEmpty()) "" else "`*_${text}_*`"
        }

        override fun boldMonospace(text: String): String {
            return if (text.trim().isEmpty()) "" else "`*${text}*`"
        }

        override fun italicBold(text: String): String {
            return "*_${text}_*"
        }

        override fun hardLineBreak(): String {
            return " +" + System.lineSeparator()
        }

        /**
         * Do any escaping needed for AsciiDoc processing within literal strings occurring in type signatures.
         */
        override fun escapeLiteral(value: String): String {
            return value.replace("|", "&#124;").replace("*", "&#42;").replace("<=", "\\<=")
        }

        /**
         * Do any escaping needed for AsciiDoc processing.
         */
        override fun escape(value: String): String {
            return value.replace("<=", "\\<=")
        }

        /**
         * Convert pipe characters in text to their char code equivalent, to prevent being processed as
         * an AsciiDoc table delimiter.
         */
        override fun escapeColumnSeparator(value: String): String {
            return value.replace("|", "\\|")
        }

        /**
         * Removing leading and trailing spaces from lines, except in literal (code etc) blocks
         * and line continuation lines (i.e. " +")
         */
        override fun normalizeLines(doc: String): String {
            val sb = StringBuilder()
            var inLiteralBlock = false
            for (line in doc.split("\n".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()) {
                if (line.trim().startsWith("----") || line == " +") inLiteralBlock = !inLiteralBlock
                sb.append(if (inLiteralBlock) line else line.trim()).append(System.lineSeparator())
            }
            return sb.toString().trim()
        }

        /**
         * Generate the line of text ".Errors", which will be interpreted by Asciidoctor
         * as a special heading.
         */
        override fun errorDelimiterLine(): String {
            return (System.lineSeparator() + ".Errors" + System.lineSeparator())
        }

        override fun heading(text: String, headingLevel: Int): String {
            val sb = StringBuilder()
            for (i in 0..<headingLevel)
                sb.append('=')
            return sb.toString() + " " + text
        }

        override fun externalLink(text: String, url: String): String {
            val linkTemplate = "link:%s[%s^]"
            return String.format(linkTemplate, url, text)
        }

        override fun internalRef(text: String, ref: String): String {
            return "<<$ref,${text}>>"
        }

        override fun tableColHeader(text: String, mergeCellCount: Int): String {
            return (if (mergeCellCount > 1) mergeCellCount.toString() + "+" else "") + "h|" + bold(text)
        }

        override fun tableColHeaderCentred(text: String, mergeCellCount: Int): String {
            return (if (mergeCellCount > 1) mergeCellCount.toString() + "+" else "") + "^h|" + bold(text)
        }

        override fun tableDelimiter(): String {
            return "|==="
        }

        override fun tableDefinition(colsWidthProportions: String): String {
            return "[cols=\"^" + colsWidthProportions + "\"]"
        }

        /*
     * if mergeCellCount == 1, just output "|text", else output
     * "N+|text"
     */
        override fun tableCell(text: String, mergeCellCount: Int): String {
            return (if (mergeCellCount > 1) mergeCellCount.toString() + "+" else "") + "|" + escapeColumnSeparator(
                normalizeLines(text)
            )
        }

        override fun tableCellPassthrough(text: String, mergeCellCount: Int): String {
            return (if (mergeCellCount > 1) mergeCellCount.toString() + "+" else "") + "a|" +
                    escapeColumnSeparator(
                        normalizeLines(text)
                    )
        }
    }
}