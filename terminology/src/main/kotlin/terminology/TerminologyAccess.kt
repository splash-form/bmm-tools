package org.splashform.terminology

/** What a terminology namespace is: a code system of the registry, a code set, or a value set of a terminology. */
enum class TerminologyNamespaceKind {
    CODE_SYSTEM,
    CODE_SET,
    VALUE_SET
}

/**
 * A terminology namespace, as referred to in SPLASH (e.g. BMM, `«iso.iso_639-1»`), by its
 * [qualifiedId] `<issuer>.<code_namespace>`; or a terminology id of an artefact (e.g.
 * `SNOMED-CT(2003)` in `[SNOMED-CT(2003)::22298006]`), resolved to one by
 * [TerminologyAccess.resolve]. [version] is the version in brackets, if any.
 */
class TerminologyRef(id: String, issuer: String, namespace: String, kind: TerminologyNamespaceKind, version: String?) {

    /** The id as written, e.g. `LOINC(2.65)`, `iso.iso_639-1`. */
    val id: String = id

    val issuer: String = issuer

    /**
     * The `code_namespace` of the code system, or the id of the code set or value set of the
     * [issuer], e.g. `loinc`, `normal_statuses`, `setting`.
     */
    val namespace: String = namespace

    val kind: TerminologyNamespaceKind = kind

    /** The version, e.g. `2.65`; null if none. */
    val version: String? = version

    /** The form of reference used in SPLASH: `<issuer>.<code_namespace>`, e.g. `snomed.snomed`, `openehr.setting`. */
    val qualifiedId: String
        get() = "$issuer${TerminologyAccess.NAMESPACE_DELIMITER}$namespace"

    override fun toString(): String = qualifiedId + (version?.let { it -> "($it)" } ?: "")
}

/**
 * Access to the terminologies and units of SPLASH, from a [TerminologyRepository] and a
 * [UnitsRepository]: the code systems, code sets, terminologies and value sets by their
 * namespaces `<issuer>.<code_namespace>` (see [namespace]) or the terminology ids used in
 * artefacts (see [resolve]), the texts and URIs of codes, and the measurable properties and
 * their units.
 */
class TerminologyAccess(terminologies: TerminologyRepository, units: UnitsRepository) {

    // ---- Access ----

    val terminologies: TerminologyRepository = terminologies

    val units: UnitsRepository = units

    /** Why files of the repositories could not be read, if any. */
    val problems: List<String>
        get() = terminologies.problems + units.problems

    // ---- Namespaces ----

    /**
     * The namespace [qualifiedId], of the form `<issuer>.<code_namespace>` (with an optional
     * version in brackets), e.g. `iso.iso_639-1`, `openehr.composition_category`,
     * `openehr.normal_statuses`: matched, ignoring case, with the code systems of [issuer] in the
     * registry, then its code sets, then the value sets of its terminology. Null if none matches,
     * or if [qualifiedId] is not of that form.
     */
    fun namespace(qualifiedId: String): TerminologyRef? {
        val (name, version) = splitVersion(qualifiedId) ?: return null
        val issuer = name.substringBefore(NAMESPACE_DELIMITER, "").trim()
        val namespace = name.substringAfter(NAMESPACE_DELIMITER, "").trim()
        if (issuer.isEmpty() || namespace.isEmpty())
            return null
        val codeSystem = terminologies.codeSystems.firstOrNull { it ->
            it.issuer.equals(issuer, ignoreCase = true) && it.namespace.equals(namespace, ignoreCase = true)
        }
        val codeSet = terminologies.codeSet(issuer, namespace)
        val valueSet = terminologies.terminology(issuer)?.valueSets?.values?.firstOrNull { it -> it.id.equals(namespace, ignoreCase = true) }
        return when {
            codeSystem != null -> TerminologyRef(qualifiedId, codeSystem.issuer, codeSystem.namespace, TerminologyNamespaceKind.CODE_SYSTEM, version)
            codeSet != null -> TerminologyRef(qualifiedId, codeSet.issuer, codeSet.id, TerminologyNamespaceKind.CODE_SET, version)
            valueSet != null -> TerminologyRef(qualifiedId, valueSet.terminology.issuer, valueSet.id, TerminologyNamespaceKind.VALUE_SET, version)
            else -> null
        }
    }

    /** True if [qualifiedId] is a known namespace `<issuer>.<code_namespace>` (see [namespace]). */
    fun isKnownNamespace(qualifiedId: String): Boolean = namespace(qualifiedId) != null

    /**
     * The URI of the namespace [id] (a qualified id or a terminology id, see [resolve]), as in the
     * registry, e.g. `http://iso.org/code_sets/iso_639-1`; null if it is not a code system of the registry.
     */
    fun namespaceUri(id: String): String? = codeSystem(id)?.terminologyUri

    // ---- Terminology ids ----

    /**
     * The namespace of the terminology id [id]: a namespace `<issuer>.<code_namespace>` (see
     * [namespace]), if of that form with a known issuer; or an id as used in artefacts, e.g.
     * `SNOMED-CT`, `LOINC(2.65)`, `openEHR`, `ISO_639-1`, whose version in brackets, if any, is
     * taken off, and the rest matched, ignoring case, with the namespaces of the registry, then
     * the aliases, then the ids of the code sets. Null if none matches.
     */
    fun resolve(id: String): TerminologyRef? {
        val (name, version) = splitVersion(id) ?: return null
        if (terminologies.isIssuer(name.substringBefore(NAMESPACE_DELIMITER, "")))
            return namespace(id)
        val codeSystem = terminologies.codeSystem(name)
        val alias = terminologies.aliases.firstOrNull { it -> it.alias.equals(name, ignoreCase = true) }
        val codeSet = terminologies.allCodeSets.firstOrNull { it -> it.id.equals(name, ignoreCase = true) }
        return when {
            codeSystem != null -> TerminologyRef(id, codeSystem.issuer, codeSystem.namespace, TerminologyNamespaceKind.CODE_SYSTEM, version)
            alias != null -> TerminologyRef(id, alias.issuer, alias.namespace, kindOf(alias.issuer, alias.namespace), version)
            codeSet != null -> TerminologyRef(id, codeSet.issuer, codeSet.id, TerminologyNamespaceKind.CODE_SET, version)
            else -> null
        }
    }

    /** True if [id] is a known terminology id (see [resolve]). */
    fun isKnown(id: String): Boolean = resolve(id) != null

    /** The code system of the terminology id [id] in the registry; null if none (e.g. a code set not in it). */
    fun codeSystem(id: String): CodeSystem? = resolve(id)?.let { it -> terminologies.codeSystem(it.namespace) }

    /** The code set of the terminology id [id]; null if it is not one in the repository. */
    fun codeSet(id: String): CodeSet? = resolve(id)?.let { it -> terminologies.codeSet(it.issuer, it.namespace) }

    /** The concept terminology of the terminology id [id] (e.g. `openehr`); null if it is not one in the repository. */
    fun terminology(id: String): Terminology? =
        resolve(id)?.takeIf { it -> it.namespace.equals(it.issuer, ignoreCase = true) }?.let { it -> terminologies.terminology(it.issuer) }

    // ---- Codes ----

    /**
     * True if [code] is in the code set, terminology or value set of [terminologyId]; false if not,
     * or if none is in the repository.
     */
    fun hasCode(terminologyId: String, code: String): Boolean =
        codeSet(terminologyId)?.has(code) ?: terminology(terminologyId)?.has(code) ?: valueSetOf(terminologyId)?.has(code) ?: false

    /**
     * The text of [code] of [terminologyId] in [language]: its rubric in a concept terminology,
     * or its description in a code set (in its only language); null if none, or if the content
     * of the terminology is not in the repository (e.g. SNOMED).
     */
    fun rubric(terminologyId: String, code: String, language: String): String? =
        terminology(terminologyId)?.rubric(code, language) ?: codeSet(terminologyId)?.description(code) ?:
            valueSetOf(terminologyId)?.takeIf { it -> it.has(code) }?.terminology?.rubric(code, language)

    /** The URI of [code] of [terminologyId], e.g. `http://snomed.info/id/22298006`; null if the code system is not in the registry. */
    fun codeUri(terminologyId: String, code: String): String? = codeSystem(terminologyId)?.codeUri(code)

    // ---- Value sets ----

    /** The value set [valueSetId] (e.g. `setting`) of the terminology [terminologyId] (by default openEHR's); null if none. */
    fun valueSet(valueSetId: String, terminologyId: String = OPENEHR): ValueSet? = terminology(terminologyId)?.valueSet(valueSetId)

    /** The value set of the namespace [id] (e.g. `openehr.setting`); null if it is not a value set. */
    fun valueSetOf(id: String): ValueSet? =
        resolve(id)?.takeIf { it -> it.kind == TerminologyNamespaceKind.VALUE_SET }?.let { it -> terminologies.terminology(it.issuer)?.valueSet(it.namespace) }

    // ---- Units ----

    /** The measurable property of the openEHR concept [openehrCode] (e.g. `122`, Length); null if none. */
    fun property(openehrCode: String): MeasurableProperty? = units.propertyOfOpenehrCode(openehrCode)

    /** True if [symbol] is a unit of the property of the openEHR concept [openehrCode]. */
    fun isUnitOf(symbol: String, openehrCode: String): Boolean =
        property(openehrCode)?.let { it -> units.unit(it, symbol) != null } ?: false

    // ---- Implementation ----

    /** The name and version (in brackets) of the terminology id [id]; null if it is not of that form. */
    private fun splitVersion(id: String): Pair<String, String?>? =
        TERMINOLOGY_ID_REGEX.matchEntire(id.trim())?.let { it ->
            it.groupValues[1].trim() to it.groups[2]?.value?.trim()?.takeIf { version -> version.isNotEmpty() }
        }

    /** The kind of the namespace [namespace] of [issuer], e.g. of an alias. */
    private fun kindOf(issuer: String, namespace: String): TerminologyNamespaceKind =
        when {
            terminologies.codeSystem(namespace) != null -> TerminologyNamespaceKind.CODE_SYSTEM
            terminologies.codeSet(issuer, namespace) != null -> TerminologyNamespaceKind.CODE_SET
            else -> TerminologyNamespaceKind.VALUE_SET
        }

    companion object {
        /** The id of the openEHR terminology. */
        const val OPENEHR: String = "openehr"

        /** The delimiter of the issuer and code namespace of a qualified namespace id: `iso.iso_639-1`. */
        const val NAMESPACE_DELIMITER: Char = '.'

        /** A terminology id, with an optional version in brackets: `LOINC(2.65)`. */
        private val TERMINOLOGY_ID_REGEX: Regex = Regex("""([^()]+)(?:\(([^()]*)\))?""")
    }
}
