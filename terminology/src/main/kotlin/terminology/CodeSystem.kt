package org.splashform.terminology

/**
 * A code system of the registry of the terminology repository (a row of `code_systems.csv`): a
 * terminology or code set of an [issuer] (e.g. `iso`), identified by its [namespace] (e.g.
 * `iso_639-1`, `snomed`), with the URI of the system and the root of the URIs of its codes. Its
 * content may be in the repository (a [CodeSet], or a [Terminology]) or not (e.g. SNOMED, LOINC).
 */
class CodeSystem(
    issuer: String,
    namespace: String,
    terminologyUri: String,
    codeUriRoot: String,
    description: String,
    fhirMap: String
) {

    // ---- Access ----

    /** The issuer, e.g. `iso`, `openehr`: also the name of its directory in the repository, if any. */
    val issuer: String = issuer

    /** The id of the code system, e.g. `iso_639-1`, `openehr`, `snomed` (the `code_namespace`). */
    val namespace: String = namespace

    /** The URI of the code system, e.g. `http://snomed.info/sct`. */
    val terminologyUri: String = terminologyUri

    /** The root of the URIs of the codes of the system, e.g. `http://snomed.info/id/`. */
    val codeUriRoot: String = codeUriRoot

    val description: String = description

    /** The URI of the equivalent FHIR value set or code system; empty if none. */
    val fhirMap: String = fhirMap

    /** The URI of [code] of this system, e.g. `http://snomed.info/id/22298006`. */
    fun codeUri(code: String): String = codeUriRoot + code

    override fun toString(): String = "$issuer:$namespace"

    companion object {
        const val ISSUER: String = "issuer"
        const val CODE_NAMESPACE: String = "code_namespace"
        const val TERMINOLOGY_URI: String = "terminology_uri"
        const val TERMINOLOGY_CODE_URI_ROOT: String = "terminology_code_uri_root"
        const val DESCRIPTION: String = "description"
        const val MAP_FHIR: String = "map-fhir"
    }
}
