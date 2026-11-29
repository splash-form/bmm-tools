package org.splashform.terminology

/**
 * A concept terminology of an [issuer] (e.g. openEHR's): concepts, identified by their ids (e.g.
 * `253`), with a rubric (display text) in each of its [languages], read from
 * `<issuer>/terminology/descriptions-<language>.csv`; and its value sets, each a list of its
 * concepts, read from `<issuer>/value_sets/<id>/definition.csv`.
 */
class Terminology(issuer: String, rubrics: Map<String, Map<String, String>>, valueSetMembers: Map<String, List<String>>) {

    // ---- Access ----

    /** The issuer, e.g. `openehr`: also the id of the terminology. */
    val issuer: String = issuer

    /** The rubrics of the concepts, by language (ISO 639-1 code), then by concept id. */
    val rubrics: Map<String, Map<String, String>> = rubrics

    /** The languages of the rubrics, e.g. `en`, `es`. */
    val languages: Set<String>
        get() = rubrics.keys

    /** The ids of the concepts, in the order of the first language. */
    val conceptIds: Set<String>
        get() = rubrics.values.firstOrNull()?.keys ?: emptySet()

    /** The value sets, by id (e.g. `setting`), in order of id. */
    val valueSets: Map<String, ValueSet> =
        valueSetMembers.entries.sortedBy { it -> it.key }.associate { it -> it.key to ValueSet(it.key, this, it.value) }

    /** True if [conceptId] is a concept of the terminology. */
    fun has(conceptId: String): Boolean = rubrics.values.any { it -> conceptId in it }

    /** The rubric of [conceptId] in [language]; null if none. */
    fun rubric(conceptId: String, language: String): String? = rubrics[language]?.get(conceptId)

    fun hasValueSet(id: String): Boolean = id in valueSets

    /** The value set [id]; null if none. */
    fun valueSet(id: String): ValueSet? = valueSets[id]

    /** The value sets of which [conceptId] is a member. */
    fun valueSetsOf(conceptId: String): List<ValueSet> = valueSets.values.filter { it -> it.has(conceptId) }

    override fun toString(): String = issuer

    companion object {
        const val TERMINOLOGY_DIR: String = "terminology"
        const val VALUE_SETS_DIR: String = "value_sets"
        const val DESCRIPTIONS_FILE_PREFIX: String = "descriptions-"
        const val DEFINITION_FILE: String = "definition.csv"
        const val CONCEPT_ID: String = "concept_id"
        const val RUBRIC: String = "rubric"
        const val CONCEPT: String = "concept"
    }
}
