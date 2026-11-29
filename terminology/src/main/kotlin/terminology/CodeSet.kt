package org.splashform.terminology

/**
 * A code set of an [issuer] (e.g. ISO's `iso_639-1`, openEHR's `normal_statuses`): a list of
 * codes, each its own identifier, with an optional description (e.g. `en`: `English`), read from
 * `<issuer>/code_sets/<id>/codes.csv`.
 */
class CodeSet(issuer: String, id: String, codes: Map<String, String>) {

    // ---- Access ----

    val issuer: String = issuer

    /** The id of the code set, e.g. `iso_639-1`: the name of its directory. */
    val id: String = id

    /** The codes of the set, in order, each to its description (empty if none). */
    val codes: Map<String, String> = codes

    /** True if [code] is in the set. */
    fun has(code: String): Boolean = code in codes

    /** The description of [code]; null if it is not in the set, or has none. */
    fun description(code: String): String? = codes[code]?.takeIf { it -> it.isNotEmpty() }

    override fun toString(): String = "$issuer:$id"

    companion object {
        const val CODES_FILE: String = "codes.csv"
        const val CODE: String = "code"
        const val DESCRIPTION: String = "description"
    }
}
