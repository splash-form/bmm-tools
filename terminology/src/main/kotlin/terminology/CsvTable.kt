package org.splashform.terminology

import java.io.File

/**
 * The contents of a CSV file of the terminology repositories: UTF-8, a header row, then one row
 * per record; fields are separated by commas, and may be quoted (`"Flow rate, volume"`), a quote
 * in a quoted field being doubled (RFC 4180). Line ends may be LF or CRLF, and a byte order mark
 * at the start is ignored. Rows shorter than the header have empty values for the columns missing.
 */
class CsvTable(header: List<String>, rows: List<List<String>>) {

    // ---- Access ----

    /** The names of the columns, in order. */
    val header: List<String> = header

    /** The rows after the header, in order, each a list of its fields. */
    val rows: List<List<String>> = rows

    /** The rows, each as a map of the column names to its values (empty if missing). */
    val records: List<Map<String, String>>
        get() = rows.map { row -> header.withIndex().associate { it -> it.value to (row.getOrNull(it.index) ?: "") } }

    /** True if the table has the column [name]. */
    fun hasColumn(name: String): Boolean = name in header

    companion object {
        /** The table in [file]. */
        fun read(file: File): CsvTable = parse(file.readText(Charsets.UTF_8))

        /** The table in [text]; empty (no header) if [text] has no rows. */
        fun parse(text: String): CsvTable {
            val all = parseRows(text.removePrefix(BYTE_ORDER_MARK))
            return CsvTable(all.firstOrNull() ?: emptyList(), all.drop(1))
        }

        /** The rows of [text], each a list of its fields; lines with no text are skipped. */
        private fun parseRows(text: String): List<List<String>> {
            val rows = mutableListOf<List<String>>()
            var fields = mutableListOf<String>()
            val field = StringBuilder()
            var isQuoted = false
            var isRowEmpty = true
            var i = 0
            fun endField() {
                fields.add(field.toString())
                field.setLength(0)
            }
            fun endRow() {
                endField()
                if (!isRowEmpty)
                    rows.add(fields)
                fields = mutableListOf()
                isRowEmpty = true
            }
            while (i < text.length) {
                val c = text[i]
                when {
                    isQuoted && c == QUOTE && text.getOrNull(i + 1) == QUOTE -> {
                        field.append(QUOTE)
                        i++
                    }
                    isQuoted && c == QUOTE -> isQuoted = false
                    isQuoted -> field.append(c)
                    c == QUOTE -> {
                        isQuoted = true
                        isRowEmpty = false
                    }
                    c == SEPARATOR -> {
                        endField()
                        isRowEmpty = false
                    }
                    c == '\r' && text.getOrNull(i + 1) == '\n' -> {}
                    c == '\n' -> endRow()
                    else -> {
                        field.append(c)
                        isRowEmpty = false
                    }
                }
                i++
            }
            if (!isRowEmpty || field.isNotEmpty())
                endRow()
            return rows
        }

        private const val QUOTE: Char = '"'
        private const val SEPARATOR: Char = ','
        private const val BYTE_ORDER_MARK: String = "﻿"
    }
}
