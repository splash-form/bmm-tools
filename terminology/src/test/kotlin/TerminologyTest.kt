import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.splashform.terminology.CsvTable
import org.splashform.terminology.TerminologyAccess
import org.splashform.terminology.TerminologyEnv
import org.splashform.terminology.TerminologyNamespaceKind
import org.splashform.terminology.TerminologyRepository
import org.splashform.terminology.UnitsRepository
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The terminologies and units of SPLASH: CSV reading, and the access to a small repository written
 * here; and the real repositories (`~/Splash/splashlang/terminology` and `units`), if there.
 */
class TerminologyTest {

    // ---- CSV ----

    @Test
    fun csvQuotesAndLineEnds() {
        val table = CsvTable.parse("﻿id,name,note\r\n1,\"Flow rate, volume\",\r\n2,\"say \"\"hi\"\"\",x\n\n3\n")
        assertEquals(listOf("id", "name", "note"), table.header)
        assertEquals(listOf(listOf("1", "Flow rate, volume", ""), listOf("2", "say \"hi\"", "x"), listOf("3")), table.rows)
        assertEquals(mapOf("id" to "3", "name" to "", "note" to ""), table.records[2])
    }

    // ---- Terminology repository ----

    @Test
    fun codeSystemsCodeSetsAndTerminology(@TempDir dir: File) {
        val access = access(dir)
        assertTrue(access.terminologies.isValid)
        assertEquals(listOf("iso_639-1", "openehr", "snomed"), access.terminologies.codeSystems.map { it -> it.namespace })

        // a code set
        assertEquals(mapOf("en" to "English", "fr" to ""), access.codeSet("ISO_639-1")?.codes)
        assertEquals("English", access.rubric("ISO_639-1", "en", "de"))
        assertNull(access.rubric("ISO_639-1", "fr", "en"))

        // the openEHR terminology and a value set
        assertEquals("unknown", access.rubric("openEHR", "253", "en"))
        assertEquals("desconocido", access.rubric("openehr", "253", "es"))
        assertNull(access.rubric("openehr", "253", "de"))
        assertEquals(setOf("en", "es"), access.terminology("openehr")?.languages)
        assertEquals(listOf("225", "227"), access.valueSet("setting")?.members)
        assertEquals(mapOf("225" to "home", "227" to "emergency care"), access.valueSet("setting")?.rubrics("en"))
        assertTrue(access.hasCode("openehr", "227"))
        assertFalse(access.hasCode("openehr", "999"))
    }

    @Test
    fun terminologyIds(@TempDir dir: File) {
        val access = access(dir)
        // a namespace, ignoring case; with a version; an alias; a code set by its id; unknown
        assertEquals("iso.iso_639-1", access.resolve("ISO_639-1").toString())
        assertEquals("snomed.snomed(2003)", access.resolve("SNOMED-CT(2003)").toString())
        assertEquals("2003", access.resolve("SNOMED-CT(2003)")?.version)
        assertEquals("openehr.normal_statuses", access.resolve("openehr_normal_statuses").toString())
        assertEquals(TerminologyNamespaceKind.CODE_SET, access.resolve("openehr_normal_statuses")?.kind)
        assertEquals("openehr.normal_statuses", access.resolve("normal_statuses").toString())
        assertNull(access.resolve("ICD10"))
        // a qualified id is a namespace
        assertEquals("openehr.setting", access.resolve("openehr.setting")?.qualifiedId)
        assertNull(access.resolve("iso.setting"))

        // URIs of codes, of code systems in the registry only
        assertEquals("http://snomed.info/id/22298006", access.codeUri("SNOMED-CT", "22298006"))
        assertEquals("http://openehr.org/id/253", access.codeUri("openEHR", "253"))
        assertNull(access.codeUri("openehr_normal_statuses", "H"))
        assertTrue(access.hasCode("openehr_normal_statuses", "H"))
        // no content for SNOMED
        assertNull(access.rubric("SNOMED-CT", "22298006", "en"))
        assertFalse(access.hasCode("SNOMED-CT", "22298006"))
    }

    @Test
    fun qualifiedNamespaces(@TempDir dir: File) {
        val access = access(dir)
        // a code system of the registry, a code set, a value set of the issuer's terminology; ignoring case
        assertEquals(TerminologyNamespaceKind.CODE_SYSTEM, access.namespace("iso.iso_639-1")?.kind)
        assertEquals(TerminologyNamespaceKind.CODE_SYSTEM, access.namespace("openehr.openehr")?.kind)
        assertEquals(TerminologyNamespaceKind.CODE_SET, access.namespace("openehr.normal_statuses")?.kind)
        assertEquals(TerminologyNamespaceKind.VALUE_SET, access.namespace("openehr.Setting")?.kind)
        assertEquals("openehr.setting", access.namespace("openehr.Setting")?.qualifiedId)
        assertEquals("1.2", access.namespace("snomed.snomed(1.2)")?.version)
        // the wrong issuer, unknown, not qualified, not ids of artefacts
        assertNull(access.namespace("snomed.iso_639-1"))
        assertNull(access.namespace("iana.compression_algorithms"))
        assertNull(access.namespace("openehr"))
        assertNull(access.namespace("SNOMED-CT"))
        assertFalse(access.isKnownNamespace(".setting"))

        // the URI of a code system of the registry only
        assertEquals("http://iso.org/code_sets/iso_639-1", access.namespaceUri("iso.iso_639-1"))
        assertEquals("http://snomed.info/sct", access.namespaceUri("SNOMED-CT"))
        assertNull(access.namespaceUri("openehr.setting"))

        // codes of a value set, by its namespace
        assertTrue(access.hasCode("openehr.setting", "227"))
        assertFalse(access.hasCode("openehr.setting", "253"))
        assertEquals("emergency care", access.rubric("openehr.setting", "227", "en"))
        assertNull(access.rubric("openehr.setting", "253", "en"))
        assertTrue(access.hasCode("iso.iso_639-1", "en"))
        assertTrue(access.hasCode("openehr.normal_statuses", "H"))
    }

    // ---- Units ----

    @Test
    fun propertiesAndUnits(@TempDir dir: File) {
        val units = access(dir).units
        assertTrue(units.isValid)
        val length = assertNotNull(units.propertyOfOpenehrCode("122"))
        assertEquals("Length", length.name)
        assertEquals(listOf("cm", "m"), units.unitsOf(length).map { it -> it.symbol })
        val cm = assertNotNull(units.unit(length, "cm"))
        assertEquals(1.0, cm.conversion)
        assertEquals(-2, cm.coefficient)
        assertFalse(cm.isPrimary)
        assertEquals("m", units.primaryUnit(length)?.symbol)
        assertEquals("Charrière, french", units.unitsOf(assertNotNull(units.property("diameter"))).single().name)
        assertTrue(access(dir).isUnitOf("cm", "122"))
        assertFalse(access(dir).isUnitOf("kg", "122"))
        assertEquals(listOf("units.csv: unit 'x' of unknown property 9"), units.problems)
    }

    // ---- Config ----

    @Test
    fun configMembersAndDefaults(@TempDir dir: File) {
        val config = File(dir, "splash-wb.cfg.json")
        // the terminology repository only: the default knowledge repository
        config.writeText("""{"reference_models": {}, "terminology": {"repository": "/x/terminology"}}""")
        assertNull(TerminologyEnv.readConfig(config))
        assertEquals(File("/x/terminology"), TerminologyEnv.terminologyDir)
        assertEquals(TerminologyEnv.DEFAULT_KNOWLEDGE_DIR, TerminologyEnv.knowledgeDir)

        // both; the units in the directory units of the knowledge repository
        config.writeText("""{"terminology": {"repository": "/y/terminology"}, "knowledge": {"repository": "/y/knowledge", "windows": []}}""")
        assertNull(TerminologyEnv.readConfig(config))
        assertEquals(File("/y/terminology"), TerminologyEnv.terminologyDir)
        assertEquals(File("/y/knowledge"), TerminologyEnv.knowledgeDir)
        assertEquals(File("/y/knowledge/units"), TerminologyEnv.unitsDir)

        config.writeText("[]")
        assertTrue(TerminologyEnv.readConfig(config)!!.endsWith("the root is not a JSON object"))
        assertEquals(TerminologyEnv.DEFAULT_TERMINOLOGY_DIR, TerminologyEnv.terminologyDir)
    }

    // ---- The SPLASH repositories ----

    @Test
    fun theSplashRepositories() {
        assumeTrue(File(TerminologyEnv.DEFAULT_TERMINOLOGY_DIR, TerminologyRepository.CODE_SYSTEMS_FILE).isFile)
        val unitsDir = File(TerminologyEnv.DEFAULT_KNOWLEDGE_DIR, TerminologyEnv.UNITS_DIR)
        assumeTrue(File(unitsDir, UnitsRepository.PROPERTIES_FILE).isFile)
        val access = TerminologyAccess(TerminologyRepository(TerminologyEnv.DEFAULT_TERMINOLOGY_DIR), UnitsRepository(unitsDir))
        assertEquals(emptyList(), access.problems)

        val openehr = assertNotNull(access.terminology("openEHR"))
        assertEquals(setOf("en", "es", "ja", "pt", "zh"), openehr.languages)
        assertEquals(250, openehr.conceptIds.size)
        assertEquals("unknown", access.rubric("openehr", "253", "en"))
        assertEquals("Longitud", access.rubric("openehr", "122", "es"))
        assertEquals(17, openehr.valueSets.size)
        assertEquals(14, access.valueSet("setting")?.members?.size)
        // every member of a value set is a concept
        openehr.valueSets.values.forEach { it -> assertEquals(emptyList(), it.members.filter { member -> !openehr.has(member) }, it.id) }

        assertEquals(255, access.codeSet("ISO_639-1")?.codes?.size)
        assertTrue(access.hasCode("IANA_media-types", "audio/DVI4"))

        // the terminology ids of the Karolinska ADL 1.4 archetypes
        listOf("ISO_639-1", "openehr", "openEHR", "SNOMED-CT", "Snomed", "SNOMED-CT(2003)", "SNOMED-CT(2025-07-01)",
            "LOINC", "LOINC(2.65)", "LOINC(2_30)", "LNC205").forEach { it -> assertNotNull(access.resolve(it), it) }
        assertEquals("http://loinc.org/8302-2", access.codeUri("LOINC(2.65)", "8302-2"))

        // the namespaces of the value-set constraints of the openEHR BMM
        listOf("iso.iso_639-1", "iso.iso_3166-1-alpha2", "iana.media_types", "iana.character_sets",
            "openehr.Participation_mode", "openehr.participation_function").forEach { it -> assertNotNull(access.namespace(it), it) }

        assertEquals(91, access.units.properties.size)
        assertEquals(599, access.units.units.values.sumOf { it -> it.size })
        assertEquals("Length", access.property("122")?.name)
        assertEquals("m", access.units.primaryUnit(access.property("122")!!)?.symbol)
        // the openEHR concept of every property with one is a concept of the openEHR value set of properties
        val propertyConcepts = assertNotNull(access.valueSet("property")).members.toSet()
        assertEquals(emptyList(), access.units.properties.mapNotNull { it -> it.openehrCode }.filter { it -> it !in propertyConcepts })
    }

    // ---- Implementation ----

    /** Access to a small terminology repository and units repository written in [dir]. */
    private fun access(dir: File): TerminologyAccess {
        val terminology = File(dir, "terminology")
        write(terminology, "code_systems.csv", """
            issuer,code_namespace,terminology_uri,terminology_code_uri_root,description,map-fhir
            iso,iso_639-1,http://iso.org/code_sets/iso_639-1,http://iso.org/code_sets/iso_639-1/,"2-character codes, of languages",
            openehr,openehr,http://openehr.org,http://openehr.org/id/,openEHR terminology,
            snomed,snomed,http://snomed.info/sct,http://snomed.info/id/,SNOMED,
            """)
        write(terminology, "code_system_aliases.csv", """
            alias,issuer,code_namespace
            SNOMED-CT,snomed,snomed
            openehr_normal_statuses,openehr,normal_statuses
            """)
        write(terminology, "iso/code_sets/iso_639-1/codes.csv", "code,description\nen,English\nfr,\n")
        write(terminology, "openehr/code_sets/normal_statuses/codes.csv", "code,description\nH,\nL,\n")
        write(terminology, "openehr/terminology/descriptions-en.csv", "concept_id,rubric\n225,home\n227,emergency care\n253,unknown\n")
        write(terminology, "openehr/terminology/descriptions-es.csv", "concept_id,rubric\n225,domicilio\n227,atención de urgencias\n253,desconocido\n")
        write(terminology, "openehr/value_sets/setting/definition.csv", "concept\n225\n227\n")
        val units = File(dir, "units")
        write(units, "properties.csv", "id,property,openehr_code\n0,Length,122\n1,Diameter,\n")
        write(units, "units.csv", """
            property_id,unit,name,conversion,coefficient,primary,ucum
            0,cm,centimeter,1,-2,false,cm
            0,m,meter,1,,true,m
            1,Fr,"Charrière, french",0.33333333,-3,false,[Ch]
            9,x,unknown,1,,false,x
            """)
        return TerminologyAccess(TerminologyRepository(terminology), UnitsRepository(units))
    }

    private fun write(root: File, path: String, text: String) {
        File(root, path).also { it -> it.parentFile.mkdirs() }.writeText(text.trimIndent() + "\n")
    }
}
