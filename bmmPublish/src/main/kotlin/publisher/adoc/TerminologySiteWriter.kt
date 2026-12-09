package org.splashform.publisher.adoc

import org.splashform.publisher.adoc.AdocSite.cell
import org.splashform.publisher.adoc.AdocSite.languageTabs
import org.splashform.publisher.adoc.AdocSite.pageStart
import org.splashform.publisher.adoc.AdocSite.table
import org.splashform.terminology.CodeSet
import org.splashform.terminology.CodeSystem
import org.splashform.terminology.Terminology
import org.splashform.terminology.TerminologyRepository
import org.splashform.terminology.ValueSet

/**
 * The pages of the SPLASH terminology [repository] in an Antora site: in the module `terminology`,
 * a page of the code systems (the registry and the aliases), and for each issuer with content (code
 * sets or a concept terminology) a page of the issuer, one of its code sets, one per code set, one
 * of its terminology (a table per language, in tabs) and one per value set (likewise); their tables
 * in `ROOT/examples/terminology/<issuer>/`; and the navigation of the module. Also the page of a
 * terminology resource named in a model ([pageOf], e.g. `iso.iso_639-1`), for links to it.
 */
class TerminologySiteWriter(repository: TerminologyRepository) {

    private val repository: TerminologyRepository = repository

    // ---- Access ----

    /** The issuers with content (code sets or a terminology), in order of name. */
    val issuers: List<String>
        get() = repository.issuers.filter { it -> repository.codeSets(it).isNotEmpty() || repository.terminology(it) != null }

    /**
     * The files of the site, by path from the root of the Antora source (e.g.
     * `modules/terminology/pages/iso-gen.adoc`); the navigation file only if [withNav].
     */
    fun files(withNav: Boolean): Map<String, String> = buildMap {
        put(pagePath(CODE_SYSTEMS_PAGE), codeSystemsPage())
        issuers.forEach { issuer ->
            put(pagePath(issuerPage(issuer)), issuerPageText(issuer))
            val codeSets = repository.codeSets(issuer).values
            if (codeSets.isNotEmpty()) {
                put(pagePath(codeSetsPage(issuer)), codeSetsPageText(issuer, codeSets))
                codeSets.forEach { it ->
                    put(examplePath(issuer, codeSetFragment(it)), codeSetTable(it))
                    put(pagePath(codeSetPage(issuer, it.id)), codeSetPageText(it))
                }
            }
            repository.terminology(issuer)?.let { terminology ->
                languagesOf(terminology).forEach { language ->
                    put(examplePath(issuer, conceptsFragment(language)), conceptsTable(terminology, terminology.conceptIds.sortedWith(CONCEPT_ORDER), language, true))
                    terminology.valueSets.values.forEach { it ->
                        put(examplePath(issuer, valueSetFragment(it.id, language)), conceptsTable(terminology, it.members, language, false))
                    }
                }
                put(pagePath(terminologyPage(issuer)), terminologyPageText(terminology))
                terminology.valueSets.values.forEach { it -> put(pagePath(valueSetPage(issuer, it.id)), valueSetPageText(it)) }
            }
        }
        if (withNav)
            put(NAV_PATH, nav())
    }

    /**
     * The page of the terminology resource [ref], as named in a model: `<issuer>.<id>` (e.g.
     * `iso.iso_639-1`, `openehr.participation_mode`), an alias (e.g. `IANA_media-types`), the id
     * of a code set or value set of only one issuer (e.g. `media_types`), or an issuer (e.g.
     * `openehr`, its terminology); ids matched ignoring case. Null if none.
     */
    fun pageOf(ref: String): String? {
        val dot = ref.indexOf('.')
        val issuers = issuers
        val qualified = when {
            dot > 0 && issuers.contains(ref.substring(0, dot).lowercase()) -> pageIn(ref.substring(0, dot).lowercase(), ref.substring(dot + 1))
            else -> null
        }
        val alias = repository.aliases.firstOrNull { it -> it.alias.equals(ref, ignoreCase = true) }
        return when {
            qualified != null -> qualified
            alias != null -> pageIn(alias.issuer.lowercase(), alias.namespace)
            issuers.contains(ref.lowercase()) -> issuerPage(ref.lowercase())
            else -> issuers.mapNotNull { it -> pageIn(it, ref) }.singleOrNull()
        }
    }

    // ---- Pages ----

    private fun codeSystemsPage(): String = buildString {
        append(pageStart("Code systems"))
        append("The code systems of the terminology repository (`${TerminologyRepository.CODE_SYSTEMS_FILE}`), and their other names (`${TerminologyRepository.ALIASES_FILE}`).\n\n")
        append("== Registry\n\n")
        append(table("2,3,4,4,4", listOf("Issuer", "Namespace", "Description", "URI", "FHIR"),
            repository.codeSystems.map { it -> listOf(issuerCell(it.issuer), namespaceCell(it.issuer, it.namespace), cell(it.description), cell(it.terminologyUri), cell(it.fhirMap)) }))
        if (repository.aliases.isNotEmpty()) {
            append("\n== Aliases\n\n")
            append(table("3,2,3", listOf("Alias", "Issuer", "Namespace"),
                repository.aliases.map { it -> listOf(cell(it.alias), issuerCell(it.issuer), namespaceCell(it.issuer, it.namespace)) }))
        }
    }

    private fun issuerPageText(issuer: String): String = buildString {
        append(pageStart(issuerTitle(issuer)))
        val codeSets = repository.codeSets(issuer).values
        if (codeSets.isNotEmpty()) {
            append("== Code sets\n\n")
            codeSets.forEach { it -> append("* ${xref(codeSetPage(issuer, it.id), it.id)}: ${codeCount(it.codes.size)}\n") }
            append("\n")
        }
        repository.terminology(issuer)?.let { it ->
            append("== Terminology\n\n")
            append("${xref(terminologyPage(issuer), "${issuerTitle(issuer)} terminology")}: ${it.conceptIds.size} concepts, in ${languagesOf(it).joinToString(", ")}; value sets:\n\n")
            it.valueSets.values.forEach { valueSet -> append("* ${xref(valueSetPage(issuer, valueSet.id), valueSet.id)}\n") }
            append("\n")
        }
        val codeSystems = repository.codeSystems.filter { it -> it.issuer.equals(issuer, ignoreCase = true) }
        if (codeSystems.isNotEmpty()) {
            append("== Code systems\n\n")
            append(table("3,4,4", listOf("Namespace", "Description", "URI"),
                codeSystems.map { it -> listOf(namespaceCell(issuer, it.namespace), cell(it.description), cell(it.terminologyUri)) }))
        }
    }

    private fun codeSetsPageText(issuer: String, codeSets: Collection<CodeSet>): String = buildString {
        append(pageStart("Code sets"))
        append("The code sets of ${xref(issuerPage(issuer), issuerTitle(issuer))}.\n\n")
        append(table("3,4,1", listOf("Code set", "Description", "Codes"),
            codeSets.map { it -> listOf(xref(codeSetPage(issuer, it.id), it.id), cell(codeSystemOf(it)?.description.orEmpty()), "${it.codes.size}") }))
    }

    private fun codeSetPageText(codeSet: CodeSet): String = buildString {
        append(pageStart(codeSet.id))
        append("A code set of ${xref(issuerPage(codeSet.issuer), issuerTitle(codeSet.issuer))}: ${codeCount(codeSet.codes.size)}.\n\n")
        codeSystemOf(codeSet)?.let { it -> append(codeSystemTable(it)) }
        val aliases = repository.aliases.filter { it -> it.issuer.equals(codeSet.issuer, ignoreCase = true) && it.namespace.equals(codeSet.id, ignoreCase = true) }
        if (aliases.isNotEmpty())
            append("Also named ${aliases.joinToString(", ") { it -> "`${it.alias}`" }}.\n\n")
        append("== Codes\n\n")
        append("include::$EXAMPLE_INCLUDE${codeSet.issuer}/${codeSetFragment(codeSet)}[]\n")
    }

    private fun terminologyPageText(terminology: Terminology): String = buildString {
        val issuer = terminology.issuer
        append(pageStart("${issuerTitle(issuer)} terminology"))
        append("The concepts of the terminology of ${xref(issuerPage(issuer), issuerTitle(issuer))}, with their rubrics, in each language, and their value sets.\n\n")
        append(languageTabs(languagesOf(terminology).associateWith { it -> "$EXAMPLE_INCLUDE$issuer/${conceptsFragment(it)}" }))
    }

    private fun valueSetPageText(valueSet: ValueSet): String = buildString {
        val issuer = valueSet.terminology.issuer
        append(pageStart(valueSet.id))
        append("A value set of the ${xref(terminologyPage(issuer), "${issuerTitle(issuer)} terminology")}: ${valueSet.members.size} concepts.\n\n")
        append(languageTabs(languagesOf(valueSet.terminology).associateWith { it -> "$EXAMPLE_INCLUDE$issuer/${valueSetFragment(valueSet.id, it)}" }))
    }

    private fun nav(): String = buildString {
        append(".Terminology\n")
        append("* ${xref(CODE_SYSTEMS_PAGE)}\n")
        issuers.forEach { issuer ->
            append("* ${xref(issuerPage(issuer))}\n")
            val codeSets = repository.codeSets(issuer).values
            if (codeSets.isNotEmpty()) {
                append("** ${xref(codeSetsPage(issuer))}\n")
                codeSets.forEach { it -> append("*** ${xref(codeSetPage(issuer, it.id))}\n") }
            }
            repository.terminology(issuer)?.let { it ->
                append("** ${xref(terminologyPage(issuer))}\n")
                it.valueSets.values.forEach { valueSet -> append("*** ${xref(valueSetPage(issuer, valueSet.id))}\n") }
            }
        }
    }

    // ---- Tables ----

    private fun codeSetTable(codeSet: CodeSet): String =
        table("1,4", listOf("Code", "Description"), codeSet.codes.map { (code, description) -> listOf(cell(code), cell(description)) })

    private fun codeSystemTable(codeSystem: CodeSystem): String =
        table("1,4", emptyList(), listOf(
            listOf("*Namespace*", cell(codeSystem.namespace)),
            listOf("*Description*", cell(codeSystem.description)),
            listOf("*URI*", cell(codeSystem.terminologyUri)),
            listOf("*Code URI root*", cell(codeSystem.codeUriRoot)),
            listOf("*FHIR*", cell(codeSystem.fhirMap))
        ).filter { it -> it[1].isNotEmpty() }) + "\n"

    /**
     * The table of the concepts [conceptIds] of [terminology], their rubrics in [language] (else
     * in the default language, in italics), and their value sets if [withValueSets].
     */
    private fun conceptsTable(terminology: Terminology, conceptIds: List<String>, language: String, withValueSets: Boolean): String {
        val header = if (withValueSets) listOf("Concept", "Rubric", "Value sets") else listOf("Concept", "Rubric")
        val rows = conceptIds.map { id ->
            val rubric = terminology.rubric(id, language)?.let { it -> cell(it) }
                ?: terminology.rubric(id, DEFAULT_LANGUAGE)?.let { it -> "_${cell(it)}_ ($DEFAULT_LANGUAGE)" }
                ?: ""
            val row = listOf(cell(id), rubric)
            when {
                withValueSets -> row + terminology.valueSetsOf(id).joinToString(", ") { it -> xref(valueSetPage(terminology.issuer, it.id), it.id) }
                else -> row
            }
        }
        return table(if (withValueSets) "1,5,3" else "1,5", header, rows)
    }

    // ---- Implementation ----

    /** The page of the code set or value set [id] of [issuer] (matched ignoring case); null if none. */
    private fun pageIn(issuer: String, id: String): String? {
        val codeSet = repository.codeSet(issuer, id)
        val valueSet = repository.terminology(issuer)?.valueSets?.keys?.firstOrNull { it -> it.equals(id, ignoreCase = true) }
        return when {
            codeSet != null -> codeSetPage(issuer, codeSet.id)
            valueSet != null -> valueSetPage(issuer, valueSet)
            else -> null
        }
    }

    private fun codeSystemOf(codeSet: CodeSet): CodeSystem? =
        repository.codeSystems.firstOrNull { it -> it.issuer.equals(codeSet.issuer, ignoreCase = true) && it.namespace.equals(codeSet.id, ignoreCase = true) }

    private fun issuerCell(issuer: String): String =
        if (issuers.contains(issuer.lowercase())) xref(issuerPage(issuer.lowercase()), issuer) else cell(issuer)

    private fun namespaceCell(issuer: String, namespace: String): String =
        pageIn(issuer.lowercase(), namespace)?.let { it -> xref(it, namespace) } ?: cell(namespace)

    /** The languages of [terminology], the default first. */
    private fun languagesOf(terminology: Terminology): List<String> =
        terminology.languages.sortedWith(compareBy<String> { it -> it != DEFAULT_LANGUAGE }.thenBy { it -> it })

    companion object {
        const val MODULE: String = "terminology"
        const val NAV_PATH: String = "modules/$MODULE/nav${AdocSite.GEN}.adoc"
        const val PAGES_PATH: String = "modules/$MODULE/pages/"
        const val EXAMPLES_PATH: String = "modules/ROOT/examples/$MODULE/"
        const val CODE_SYSTEMS_PAGE: String = "code_systems"
        const val DEFAULT_LANGUAGE: String = "en"

        private const val EXAMPLE_INCLUDE: String = "ROOT:example\$$MODULE/"

        /** Concept ids in numeric order, then others in order of text. */
        private val CONCEPT_ORDER: Comparator<String> = compareBy<String> { it -> it.toLongOrNull() ?: Long.MAX_VALUE }.thenBy { it -> it }

        /** The names of issuers written otherwise than in capitals. */
        private val ISSUER_TITLES: Map<String, String> = mapOf("openehr" to "openEHR")

        fun issuerPage(issuer: String): String = issuer

        fun codeSetsPage(issuer: String): String = "$issuer-code_sets"

        fun codeSetPage(issuer: String, id: String): String = "$issuer-code_sets-$id"

        fun terminologyPage(issuer: String): String = "$issuer-terminology"

        fun valueSetPage(issuer: String, id: String): String = "$issuer-value_sets-$id"

        /** The cross reference to [page] of the module, its text [text] (the page's title if empty). */
        fun xref(page: String, text: String = ""): String = "xref:$MODULE:$page${AdocSite.GEN}.adoc[${text.replace("]", "\\]")}]"

        fun issuerTitle(issuer: String): String = ISSUER_TITLES[issuer.lowercase()] ?: issuer.uppercase()

        private fun pagePath(page: String): String = "$PAGES_PATH$page${AdocSite.GEN}.adoc"

        private fun examplePath(issuer: String, fragment: String): String = "$EXAMPLES_PATH$issuer/$fragment"

        private fun codeSetFragment(codeSet: CodeSet): String = "code_sets/${codeSet.id}.adoc"

        private fun conceptsFragment(language: String): String = "terminology/concepts-$language.adoc"

        private fun valueSetFragment(id: String, language: String): String = "value_sets/$id-$language.adoc"

        private fun codeCount(count: Int): String = if (count == 1) "1 code" else "$count codes"
    }
}
