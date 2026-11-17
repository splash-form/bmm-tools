package org.splashform.bmmOntology

/**
 * The IRIs of the IKM (Informatics Knowledge Models) vocabulary, of the openEHR catalogue ontology
 * (`ikmopenehr`) based on it, and of the individuals and ontologies made with them, all under
 * [uriRoot] (by default [DEFAULT_URI_ROOT]):
 *  - IKM terms: `<root>/ont/<name>`, e.g. `…/ont/resource`, `…/ont/thing.dp.kguri`;
 *  - classes and properties of the catalogue: `<root>/ont/ikmopenehr:<name>`, e.g.
 *    `…/ont/ikmopenehr:rmtype`, `…/ont/ikmopenehr:rmtype.op.inherits`;
 *  - individuals of the catalogue: `<root>/id/ikmopenehr:<concrete type>/<segment>/…`, e.g.
 *    `…/id/ikmopenehr:rmtype/org.openehr_healthcare/1.1.0/COMPOSITION`, each segment
 *    percent-encoded (see [iriSegment]);
 *  - ontologies: `<root>/id/ontology/<name>`, and their versions `<root>/id/ontology/<name>/_history/<version>`;
 *  - modules (`kg__module`): `<root>/id/kg__module/<id>`.
 *
 * The colon ending the catalogue namespaces is intentional (the convention of the IKM ontologies).
 */
class IkmIriScheme(uriRoot: String = DEFAULT_URI_ROOT) {

    companion object {
        const val DEFAULT_URI_ROOT: String = "http://bki.skane.se/ikm"

        /** Name of the openEHR catalogue ontology, and prefix of its classes and individuals. */
        const val CATALOGUE_NAME: String = "ikmopenehr"

        /** Version of the catalogue ontology imported by the ontologies made with it. */
        const val CATALOGUE_VERSION: String = "20261110-openehr1"

        const val ONTOLOGY_SEGMENT: String = "ontology"
        const val HISTORY_SEGMENT: String = "_history"
        const val MODULE_SEGMENT: String = "kg__module"

        /** The scheme with the [DEFAULT_URI_ROOT]. */
        val default: IkmIriScheme = IkmIriScheme()

        /**
         * [text] as one segment of an IRI path: each character other than a letter or digit of
         * ASCII, or one of `-._~:@`, percent-encoded (as UTF-8), so that e.g. `/` and `[`, `]`
         * (in archetype paths), `<`, `>` (in generic types) and `&` (unsafe in XML) do not occur.
         */
        fun iriSegment(text: String): String =
            buildString {
                text.toByteArray(Charsets.UTF_8).forEach { it ->
                    val ch = (it.toInt() and 0xFF).toChar()
                    when {
                        ch.isAsciiLetterOrDigit() || ch in UNENCODED_PUNCTUATION -> append(ch)
                        else -> append("%%%02X".format(it.toInt() and 0xFF))
                    }
                }
            }

        private const val UNENCODED_PUNCTUATION: String = "-._~:@"

        private fun Char.isAsciiLetterOrDigit(): Boolean = this in 'a'..'z' || this in 'A'..'Z' || this in '0'..'9'
    }

    /** Root of all the IRIs, e.g. `http://bki.skane.se/ikm`. */
    val uriRoot: String = uriRoot.trimEnd('/')

    /** Namespace of the IKM terms (prefix `ikm`). */
    val ikmNamespace: String = "${this.uriRoot}/ont/"

    /** Namespace of the classes and properties of the catalogue (prefix `ehr`). */
    val catalogueNamespace: String = "${ikmNamespace}$CATALOGUE_NAME:"

    /** Base of the IRIs of individuals and ontologies (the `xml:base` of the ontologies). */
    val idBase: String = "${this.uriRoot}/id/"

    /** Namespace of the individuals of the catalogue. */
    val catalogueIdNamespace: String = "${idBase}$CATALOGUE_NAME:"

    /** IRI of the IKM term [name], e.g. `resource`. */
    fun ikmTerm(name: String): String = "$ikmNamespace$name"

    /** IRI of the catalogue class or property [name], e.g. `rmtype` or `rmtype.op.inherits`. */
    fun catalogueTerm(name: String): String = "$catalogueNamespace$name"

    /** IRI of the individual of the catalogue class [concreteType] identified by [segments] (each encoded, see [iriSegment]). */
    fun individual(concreteType: String, vararg segments: String): String =
        "$catalogueIdNamespace$concreteType" + segments.joinToString("") { it -> "/" + iriSegment(it) }

    /** IRI of the ontology [name]. */
    fun ontology(name: String): String = "${idBase}$ONTOLOGY_SEGMENT/${iriSegment(name)}"

    /** IRI of the [version] of the ontology [name]. */
    fun ontologyVersion(name: String, version: String): String = "${ontology(name)}/$HISTORY_SEGMENT/${iriSegment(version)}"

    /** IRI of the catalogue ontology version imported by the ontologies made with it ([CATALOGUE_VERSION]). */
    val catalogueOntologyVersion: String = ontologyVersion(CATALOGUE_NAME, CATALOGUE_VERSION)

    /** IRI of the module (`kg__module`) [id]. */
    fun module(id: String): String = "${idBase}$MODULE_SEGMENT/${iriSegment(id)}"
}
