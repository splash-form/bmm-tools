package org.splashform.terminology

/**
 * A value set of a [Terminology] (e.g. openEHR's `setting`): some of its concepts, in order, whose
 * rubrics are those of the terminology.
 */
class ValueSet(id: String, terminology: Terminology, members: List<String>) {

    // ---- Access ----

    /** The id of the value set, e.g. `setting`: the name of its directory. */
    val id: String = id

    /** The terminology of the concepts. */
    val terminology: Terminology = terminology

    /** The ids of the concepts in the value set, in order. */
    val members: List<String> = members

    /** True if [conceptId] is in the value set. */
    fun has(conceptId: String): Boolean = conceptId in members

    /** The rubrics of the [members] in [language], in order, by concept id; a concept with none is left out. */
    fun rubrics(language: String): Map<String, String> =
        members.mapNotNull { it -> terminology.rubric(it, language)?.let { rubric -> it to rubric } }.toMap()

    override fun toString(): String = "${terminology.issuer}:$id"
}
