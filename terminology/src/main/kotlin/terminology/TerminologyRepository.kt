package org.splashform.terminology

import java.io.File
import java.io.IOException

/**
 * The SPLASH terminology repository at [rootDir]:
 *
 * ```
 * <root>
 *  +--- code_systems.csv           // the registry of the code systems (see CodeSystem)
 *  +--- code_system_aliases.csv    // other ids of the code systems and code sets (see CodeSystemAlias)
 *          +--- <issuer>/
 *                  +--- code_sets/<id>/codes.csv
 *                  +--- terminology/descriptions-<language>.csv
 *                  +--- value_sets/<id>/definition.csv
 * ```
 *
 * The registry and the aliases are read when created; the code sets and terminology of an issuer
 * on first use. Files that cannot be read are skipped, and why is in [problems].
 */
class TerminologyRepository(rootDir: File) {

    // ---- Access ----

    val rootDir: File = rootDir

    // before the members read when created, which report problems
    private val problemList: MutableList<String> = mutableListOf()

    private val contents: MutableMap<String, IssuerContent> = mutableMapOf()

    /** True if [rootDir] has a registry of code systems. */
    val isValid: Boolean
        get() = File(rootDir, CODE_SYSTEMS_FILE).isFile

    /** Why files of the repository could not be read, if any. */
    val problems: List<String>
        get() = problemList.toList()

    /** The code systems of the registry, in order. */
    val codeSystems: List<CodeSystem> = readCodeSystems()

    /** The aliases of the code systems and code sets, in order. */
    val aliases: List<CodeSystemAlias> = readAliases()

    /** The issuers with content in the repository (a directory), in order of name. */
    val issuers: List<String>
        get() = rootDir.listFiles { it -> it.isDirectory && !it.name.startsWith(".") }?.map { it -> it.name }?.sorted() ?: emptyList()

    /** True if [name] (matched ignoring case) is the issuer of a code system of the registry, or has content in the repository. */
    fun isIssuer(name: String): Boolean =
        name.isNotEmpty() && (codeSystems.any { it -> it.issuer.equals(name, ignoreCase = true) } || issuers.any { it -> it.equals(name, ignoreCase = true) })

    /** The code system [namespace] (matched ignoring case); null if none. */
    fun codeSystem(namespace: String): CodeSystem? = codeSystems.firstOrNull { it -> it.namespace.equals(namespace, ignoreCase = true) }

    /** The code sets of [issuer], by id, in order of id. */
    fun codeSets(issuer: String): Map<String, CodeSet> = issuerContent(issuer).codeSets

    /** The code set [id] of [issuer] (matched ignoring case); null if none. */
    fun codeSet(issuer: String, id: String): CodeSet? = codeSets(issuer).entries.firstOrNull { it -> it.key.equals(id, ignoreCase = true) }?.value

    /** The code sets of all the issuers. */
    val allCodeSets: List<CodeSet>
        get() = issuers.flatMap { it -> codeSets(it).values }

    /** The concept terminology of [issuer] (e.g. `openehr`); null if it has none. */
    fun terminology(issuer: String): Terminology? = issuerContent(issuer).terminology

    // ---- Implementation ----

    /** The code sets and terminology of an issuer. */
    private class IssuerContent(codeSets: Map<String, CodeSet>, terminology: Terminology?) {
        val codeSets: Map<String, CodeSet> = codeSets
        val terminology: Terminology? = terminology
    }

    private fun issuerContent(issuer: String): IssuerContent =
        synchronized(contents) {
            val key = issuer.lowercase()
            contents.getOrPut(key) {
                val dir = File(rootDir, key)
                IssuerContent(readCodeSets(key, dir), readTerminology(key, dir))
            }
        }

    private fun readCodeSystems(): List<CodeSystem> =
        readTable(File(rootDir, CODE_SYSTEMS_FILE))?.records?.mapNotNull { it ->
            val namespace = it[CodeSystem.CODE_NAMESPACE].orEmpty()
            when {
                namespace.isEmpty() -> null
                else -> CodeSystem(
                    it[CodeSystem.ISSUER].orEmpty(), namespace, it[CodeSystem.TERMINOLOGY_URI].orEmpty(),
                    it[CodeSystem.TERMINOLOGY_CODE_URI_ROOT].orEmpty(), it[CodeSystem.DESCRIPTION].orEmpty(), it[CodeSystem.MAP_FHIR].orEmpty()
                )
            }
        } ?: emptyList()

    private fun readAliases(): List<CodeSystemAlias> {
        val file = File(rootDir, ALIASES_FILE)
        if (!file.isFile)
            return emptyList()
        return readTable(file)?.records?.mapNotNull { it ->
            val alias = it[CodeSystemAlias.ALIAS].orEmpty()
            val namespace = it[CodeSystemAlias.CODE_NAMESPACE].orEmpty()
            when {
                alias.isEmpty() || namespace.isEmpty() -> null
                else -> CodeSystemAlias(alias, it[CodeSystemAlias.ISSUER].orEmpty(), namespace)
            }
        } ?: emptyList()
    }

    private fun readCodeSets(issuer: String, issuerDir: File): Map<String, CodeSet> =
        subDirs(File(issuerDir, CODE_SETS_DIR)).mapNotNull { dir ->
            readTable(File(dir, CodeSet.CODES_FILE))?.let { table ->
                val codes = table.records.mapNotNull { it ->
                    it[CodeSet.CODE]?.takeIf { code -> code.isNotEmpty() }?.let { code -> code to it[CodeSet.DESCRIPTION].orEmpty() }
                }.toMap()
                dir.name to CodeSet(issuer, dir.name, codes)
            }
        }.toMap()

    private fun readTerminology(issuer: String, issuerDir: File): Terminology? {
        val terminologyDir = File(issuerDir, Terminology.TERMINOLOGY_DIR)
        val descriptionFiles = terminologyDir.listFiles { it ->
            it.isFile && it.name.startsWith(Terminology.DESCRIPTIONS_FILE_PREFIX) && it.name.endsWith(CSV_EXTENSION)
        }?.sortedBy { it -> it.name } ?: emptyList()
        if (descriptionFiles.isEmpty())
            return null
        val rubrics = descriptionFiles.mapNotNull { file ->
            val language = file.name.removePrefix(Terminology.DESCRIPTIONS_FILE_PREFIX).removeSuffix(CSV_EXTENSION)
            readTable(file)?.let { table ->
                language to table.records.mapNotNull { it ->
                    it[Terminology.CONCEPT_ID]?.takeIf { id -> id.isNotEmpty() }?.let { id -> id to it[Terminology.RUBRIC].orEmpty() }
                }.toMap()
            }
        }.toMap()
        val valueSets = subDirs(File(issuerDir, Terminology.VALUE_SETS_DIR)).mapNotNull { dir ->
            readTable(File(dir, Terminology.DEFINITION_FILE))?.let { table ->
                dir.name to table.records.mapNotNull { it -> it[Terminology.CONCEPT]?.takeIf { id -> id.isNotEmpty() } }
            }
        }.toMap()
        return Terminology(issuer, rubrics, valueSets)
    }

    private fun subDirs(dir: File): List<File> = dir.listFiles { it -> it.isDirectory }?.sortedBy { it -> it.name } ?: emptyList()

    /** The table in [file]; null if it cannot be read, why being added to [problems]. */
    private fun readTable(file: File): CsvTable? =
        try {
            CsvTable.read(file)
        } catch (e: IOException) {
            synchronized(problemList) { problemList.add("cannot read ${file.path}: ${e.message}") }
            null
        }

    companion object {
        const val CODE_SYSTEMS_FILE: String = "code_systems.csv"
        const val ALIASES_FILE: String = "code_system_aliases.csv"
        const val CODE_SETS_DIR: String = "code_sets"
        private const val CSV_EXTENSION: String = ".csv"
    }
}

/**
 * Another id ([alias]) of the code system or code set [namespace] of [issuer] (a row of
 * `code_system_aliases.csv`), as used in artefacts: e.g. `SNOMED-CT` for `snomed`, or
 * `openehr_normal_statuses` for openEHR's code set `normal_statuses`.
 */
class CodeSystemAlias(alias: String, issuer: String, namespace: String) {

    val alias: String = alias

    val issuer: String = issuer

    /** A `code_namespace` of the registry, or the id of a code set of [issuer]. */
    val namespace: String = namespace

    override fun toString(): String = "$alias -> $issuer:$namespace"

    companion object {
        const val ALIAS: String = "alias"
        const val ISSUER: String = "issuer"
        const val CODE_NAMESPACE: String = "code_namespace"
    }
}
