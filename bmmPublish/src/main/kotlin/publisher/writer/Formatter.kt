package org.splashform.publisher.writer

interface Formatter {

    fun bold(text: String): String

    fun monospace(text: String): String

    fun italic(text: String): String

    fun italicMonospace(text: String): String

    fun boldMonospace(text: String): String

    fun italicBoldMonospace(text: String): String

    fun italicBold(text: String): String

    fun hardLineBreak(): String

    fun escapeLiteral(value: String): String

    fun escape(value: String): String

    fun escapeColumnSeparator(value: String): String

    fun normalizeLines(doc: String): String

    fun errorDelimiterLine(): String

    /**
     * Make text into a heading at headingLevel
     */
    fun heading(text: String, headingLevel: Int): String

    /**
     * Generate the text for an external link in a
     */
    fun externalLink(text: String, url: String): String

    /**
     * Generate a link to a target within the current document.
     */
    fun internalRef(text: String, ref: String): String

    /**
     * Generate text representing a table column header
     */
    fun tableColHeader(text: String, mergeCellCount: Int): String

    /**
     * Generate text representing a centred table column header
     * @param mergeCellCount == 1 for single cell width
     */
    fun tableColHeaderCentred(text: String, mergeCellCount: Int): String

    /**
     * Return a table delimiter
     */
    fun tableDelimiter(): String

    /**
     * Return a table definition taking a string of the form "n,m,..."
     * where "n,m" etc represent relative widths. E.g. "2,3,5"
     * @param colsWidthProportions
     * @return
     */
    fun tableDefinition(colsWidthProportions: String): String

    /**
     * Return a table cell, with optional merged cells
     * @param mergeCellCount == 1 for single cell width
     * @return
     */
    fun tableCell(text: String, mergeCellCount: Int): String

    /**
     * Return a table cell, with optional merged cells, and passthrough of the
     * native formatter marks that may occur in the source text
     * @param mergeCellCount == 1 for single cell width
     * @return
     */
    fun tableCellPassthrough(text: String, mergeCellCount: Int): String
}