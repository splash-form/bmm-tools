package org.splashform.bmmOntology

/**
 * The IRIs of the IKM (Informatics Knowledge Models) vocabulary, of the openEHR catalogue ontology
 * (`ikmopenehr`) based on it, and of the individuals and ontologies made with them, as in the IKM
 * openEHR package, under two roots, each settable in the config file and on the command line of
 * the tools:
 *  - [tirsIkmRoot], the root of the tool and base ontologies, IKM and TIRS, and of the
 *    individuals and ontologies made with them (by default [DEFAULT_TIRS_IKM_ROOT],
 *    `http://bki.skane.se`; [org.splashform.grammarUtils.config.SplashConfig.TIRS_IKM_ROOT_IRI]);
 *  - [orgRoot], the root of the organisation whose ontology the catalogue is (by default
 *    [DEFAULT_ORG_ROOT], `http://kg.uid.regionstockholm.se`;
 *    [org.splashform.grammarUtils.config.SplashConfig.KG_ORG_ROOT_URI]).
 *
 * The IRIs:
 *  - IKM terms: `<tirs ikm root>/ikm/ont/<name>`, e.g. `…/ikm/ont/thing.dp.kguri`; the versions of
 *    the IKM ontology `<tirs ikm root>/ikm/_history/<version>`;
 *  - TIRS terms: `<tirs ikm root>/tirs/ont/<name>`; the versions of the TIRS ontology
 *    `<tirs ikm root>/tirs/ont/_history/<version>`;
 *  - classes and properties of the catalogue: `<org root>/kg/ont/ikmopenehr#<name>`, e.g.
 *    `…/kg/ont/ikmopenehr#rmtype`, `…/kg/ont/ikmopenehr#rmtype.op.inherits`;
 *  - the catalogue ontology: `<org root>/kg/ont/ontology/ikmopenehr`, its versions
 *    `…/ikmopenehr/_history/<version>`;
 *  - individuals of the catalogue: `<tirs ikm root>/ikm/id/ikmopenehr:<concrete type>/<segment>/…`,
 *    e.g. `…/ikm/id/ikmopenehr:rmtype/org.openehr_healthcare/1.1.0/COMPOSITION`, each segment
 *    percent-encoded (see [iriSegment]);
 *  - the ontologies made with the catalogue (of RMs, of archetype libraries):
 *    `<tirs ikm root>/ikm/id/ontology/<name>`, and their versions `…/<name>/_history/<version>`;
 *  - modules (`kg__module`): `<tirs ikm root>/ikm/id/kg__module/<id>`.
 */
class IkmIriScheme(orgRoot: String = DEFAULT_ORG_ROOT, tirsIkmRoot: String = DEFAULT_TIRS_IKM_ROOT) {

    companion object {
        /** The default root URI of the organisation. */
        const val DEFAULT_ORG_ROOT: String = "http://kg.uid.regionstockholm.se"

        /** The default root IRI of the tool and base ontologies (IKM, TIRS). */
        const val DEFAULT_TIRS_IKM_ROOT: String = "http://bki.skane.se"

        /** Segment of the IKM vocabulary under the TIRS/IKM root. */
        const val IKM_SEGMENT: String = "ikm"

        /** Segment of the TIRS vocabulary under the TIRS/IKM root. */
        const val TIRS_SEGMENT: String = "tirs"

        /** Segment of the knowledge graph under the organisation root. */
        const val KG_SEGMENT: String = "kg"

        /** Segment of the vocabularies under their roots. */
        const val ONT_SEGMENT: String = "ont"

        /** Segment of the individuals and ontologies under the IKM root. */
        const val ID_SEGMENT: String = "id"

        /** Name of the openEHR catalogue ontology, and prefix of its classes and individuals. */
        const val CATALOGUE_NAME: String = "ikmopenehr"

        /** Version of the catalogue ontology imported by the ontologies made with it. */
        const val CATALOGUE_VERSION: String = "20261215-sandbox1"

        /** Version of the IKM and TIRS ontologies (imported by the catalogue ontology). */
        const val IKM_TIRS_VERSION: String = "20261110-openehr1"

        const val ONTOLOGY_SEGMENT: String = "ontology"
        const val HISTORY_SEGMENT: String = "_history"
        const val MODULE_SEGMENT: String = "kg__module"

        /** The scheme with the [DEFAULT_ORG_ROOT] and [DEFAULT_TIRS_IKM_ROOT]. */
        val default: IkmIriScheme = IkmIriScheme()

        /**
         * The scheme with the organisation root [orgRoot] and the TIRS/IKM root [tirsIkmRoot] (e.g.
         * from a config file or command line), each the default if none (null or blank).
         */
        fun forRoots(orgRoot: String?, tirsIkmRoot: String?): IkmIriScheme =
            when {
                orgRoot.isNullOrBlank() && tirsIkmRoot.isNullOrBlank() -> default
                else -> IkmIriScheme(orgRoot?.takeIf { it -> it.isNotBlank() } ?: DEFAULT_ORG_ROOT,
                    tirsIkmRoot?.takeIf { it -> it.isNotBlank() } ?: DEFAULT_TIRS_IKM_ROOT)
            }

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

    init {
        require(orgRoot.isNotBlank()) { "no organisation root URI" }
        require(tirsIkmRoot.isNotBlank()) { "no TIRS/IKM root IRI" }
    }

    /** Root URI of the organisation, e.g. `http://kg.uid.regionstockholm.se` (without a final `/`). */
    val orgRoot: String = orgRoot.trim().trimEnd('/')

    /** Root IRI of the tool and base ontologies, IKM and TIRS, e.g. `http://bki.skane.se` (without a final `/`). */
    val tirsIkmRoot: String = tirsIkmRoot.trim().trimEnd('/')

    /** Root of the IKM vocabulary, individuals and ontologies: `<tirs ikm root>/ikm`. */
    val ikmRoot: String = "${this.tirsIkmRoot}/$IKM_SEGMENT"

    /** Namespace of the IKM terms (prefix `ikm`), also the IRI of the IKM ontology. */
    val ikmNamespace: String = "$ikmRoot/$ONT_SEGMENT/"

    /** Namespace of the TIRS terms (prefix `tirs`), also the IRI of the TIRS ontology. */
    val tirsNamespace: String = "${this.tirsIkmRoot}/$TIRS_SEGMENT/$ONT_SEGMENT/"

    /** Base of the IRIs of individuals and of the ontologies made with the catalogue (the `xml:base` of the ontologies of the RMs). */
    val idBase: String = "$ikmRoot/$ID_SEGMENT/"

    /** Namespace of the individuals of the catalogue. */
    val catalogueIdNamespace: String = "${idBase}$CATALOGUE_NAME:"

    /** Root of the ontologies of the organisation: `<org root>/kg/ont/`. */
    val orgOntologyRoot: String = "${this.orgRoot}/$KG_SEGMENT/$ONT_SEGMENT/"

    /** Namespace of the classes and properties of the catalogue (prefix `ehr`). */
    val catalogueNamespace: String = "${orgOntologyRoot}$CATALOGUE_NAME#"

    /** IRI of the catalogue ontology: `<org root>/kg/ont/ontology/ikmopenehr`. */
    val catalogueOntology: String = "${orgOntologyRoot}$ONTOLOGY_SEGMENT/$CATALOGUE_NAME"

    /** IRI of the catalogue ontology version imported by the ontologies made with it ([CATALOGUE_VERSION]). */
    val catalogueOntologyVersion: String = "$catalogueOntology/$HISTORY_SEGMENT/${iriSegment(CATALOGUE_VERSION)}"

    /** IRI of the [version] of the IKM ontology. */
    fun ikmOntologyVersion(version: String): String = "$ikmRoot/$HISTORY_SEGMENT/${iriSegment(version)}"

    /** IRI of the [version] of the TIRS ontology. */
    fun tirsOntologyVersion(version: String): String = "$tirsNamespace$HISTORY_SEGMENT/${iriSegment(version)}"

    /** IRI of the IKM term [name], e.g. `resource`. */
    fun ikmTerm(name: String): String = "$ikmNamespace$name"

    /** IRI of the catalogue class or property [name], e.g. `rmtype` or `rmtype.op.inherits`. */
    fun catalogueTerm(name: String): String = "$catalogueNamespace$name"

    /** IRI of the individual of the catalogue class [concreteType] identified by [segments] (each encoded, see [iriSegment]). */
    fun individual(concreteType: String, vararg segments: String): String =
        "$catalogueIdNamespace$concreteType" + segments.joinToString("") { it -> "/" + iriSegment(it) }

    /** IRI of the ontology [name] made with the catalogue (e.g. of an RM). */
    fun ontology(name: String): String = "${idBase}$ONTOLOGY_SEGMENT/${iriSegment(name)}"

    /** IRI of the [version] of the ontology [name]. */
    fun ontologyVersion(name: String, version: String): String = "${ontology(name)}/$HISTORY_SEGMENT/${iriSegment(version)}"

    /** IRI of the module (`kg__module`) [id]. */
    fun module(id: String): String = "${idBase}$MODULE_SEGMENT/${iriSegment(id)}"
}
