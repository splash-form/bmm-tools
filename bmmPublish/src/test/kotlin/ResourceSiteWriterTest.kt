import java.io.File
import java.nio.file.Files
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.splashform.publisher.adoc.AdocLinks
import org.splashform.publisher.adoc.AdocSite
import org.splashform.publisher.adoc.KnowledgeSiteWriter
import org.splashform.publisher.adoc.TerminologySiteWriter
import org.splashform.publisher.writer.AntoraPublisher
import org.splashform.terminology.TerminologyRepository
import org.splashform.terminology.UnitsRepository

/**
 * The terminology and knowledge pages of an Antora site, from a small terminology repository
 * (iana and iso code sets, the openehr terminology in two languages, with value sets, and an
 * empty issuer) and a units repository.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ResourceSiteWriterTest {

    private val root: File = Files.createTempDirectory("resource-site").toFile()

    private lateinit var terminology: TerminologySiteWriter

    private lateinit var terminologyFiles: Map<String, String>

    private lateinit var knowledgeFiles: Map<String, String>

    @BeforeAll
    fun setUp() {
        val terminologyDir = File(root, "terminology")
        write(terminologyDir, "code_systems.csv", "issuer,code_namespace,terminology_uri,terminology_code_uri_root,description,map-fhir\n" +
            "iana,media_types,http://www.iana.org/assignments/media-types,,IANA media types,\n" +
            "iso,iso_639-1,http://iso.org/iso_639-1,,ISO languages,\n")
        write(terminologyDir, "code_system_aliases.csv", "alias,issuer,code_namespace\nIANA_media-types,iana,media_types\n")
        write(terminologyDir, "iana/code_sets/media_types/codes.csv", "code,description\ntext/plain,Plain text\napplication/*,Any application\n")
        write(terminologyDir, "iso/code_sets/iso_639-1/codes.csv", "code,description\nen,English\nsv,Swedish\n")
        write(terminologyDir, "openehr/terminology/descriptions-en.csv", "concept_id,rubric\n10,ten\n9,nine | IX\n")
        write(terminologyDir, "openehr/terminology/descriptions-es.csv", "concept_id,rubric\n9,nueve\n")
        write(terminologyDir, "openehr/value_sets/setting/definition.csv", "concept\n10\n")
        File(terminologyDir, "hl7").mkdirs()
        terminology = TerminologySiteWriter(TerminologyRepository(terminologyDir))
        terminologyFiles = terminology.files(withNav = true)

        val unitsDir = File(root, "knowledge/units")
        write(unitsDir, "properties.csv", "id,property,openehr_code\n0,Length,122\n")
        write(unitsDir, "units.csv", "property_id,unit,name,conversion,coefficient,primary,ucum\n0,m,meter,1.0,0,true,m\n0,[in_i],inch,2.54,-2,false,[in_i]\n")
        knowledgeFiles = KnowledgeSiteWriter(UnitsRepository(unitsDir)).files(withNav = true)
    }

    @AfterAll
    fun tearDown() {
        root.deleteRecursively()
        AdocLinks.configure(emptyList(), null)
    }

    @Test
    fun onlyTheIssuersWithContentArePublished() {
        assertEquals(listOf("iana", "iso", "openehr"), terminology.issuers)
        assertFalse(terminologyFiles.keys.any { it -> it.contains("hl7") })
    }

    @Test
    fun theNavigationHasTheIssuersAndTheirResources() {
        val nav = terminologyFiles.getValue(TerminologySiteWriter.NAV_PATH)
        assertEquals(
            listOf(
                ".Terminology",
                "* xref:terminology:code_systems-gen.adoc[]",
                "* xref:terminology:iana-gen.adoc[]",
                "** xref:terminology:iana-code_sets-gen.adoc[]",
                "*** xref:terminology:iana-code_sets-media_types-gen.adoc[]",
                "* xref:terminology:iso-gen.adoc[]",
                "** xref:terminology:iso-code_sets-gen.adoc[]",
                "*** xref:terminology:iso-code_sets-iso_639-1-gen.adoc[]",
                "* xref:terminology:openehr-gen.adoc[]",
                "** xref:terminology:openehr-terminology-gen.adoc[]",
                "*** xref:terminology:openehr-value_sets-setting-gen.adoc[]"
            ),
            nav.lines().filter { it -> it.isNotBlank() }
        )
        assertTrue(terminologyFiles.keys.filter { it -> it.startsWith(TerminologySiteWriter.PAGES_PATH) }.all { it -> it.endsWith("${AdocSite.GEN}.adoc") })
    }

    @Test
    fun theTerminologyHasATabPerLanguageTheDefaultFirst() {
        val page = terminologyFiles.getValue("${TerminologySiteWriter.PAGES_PATH}openehr-terminology-gen.adoc")
        assertContains(page, "[tabs%sync,sync-group-id=language]")
        assertTrue(page.indexOf("en::") in 0 until page.indexOf("es::"))
        assertContains(page, "include::ROOT:example\$terminology/openehr/terminology/concepts-es.adoc[]")

        // in numeric order; markup passed through; missing rubrics in the default language; the value sets linked
        val english = terminologyFiles.getValue("${TerminologySiteWriter.EXAMPLES_PATH}openehr/terminology/concepts-en.adoc")
        assertTrue(english.indexOf("|9\n") < english.indexOf("|10\n"))
        assertContains(english, "|nine \\| IX\n")
        assertContains(english, "xref:terminology:openehr-value_sets-setting-gen.adoc[setting]")
        val spanish = terminologyFiles.getValue("${TerminologySiteWriter.EXAMPLES_PATH}openehr/terminology/concepts-es.adoc")
        assertContains(spanish, "|_ten_ (en)\n")

        val valueSet = terminologyFiles.getValue("${TerminologySiteWriter.EXAMPLES_PATH}openehr/value_sets/setting-en.adoc")
        assertContains(valueSet, "|10\n|ten\n")
        assertFalse(valueSet.contains("|9\n"))
    }

    @Test
    fun codeSetsHaveTheirRegistryEntryAndCodes() {
        val page = terminologyFiles.getValue("${TerminologySiteWriter.PAGES_PATH}iana-code_sets-media_types-gen.adoc")
        assertContains(page, "|*Description*\n|IANA media types\n")
        assertContains(page, "Also named `IANA_media-types`.")
        val codes = terminologyFiles.getValue("${TerminologySiteWriter.EXAMPLES_PATH}iana/code_sets/media_types.adoc")
        assertContains(codes, "|pass:c[application/*]\n")
        val codeSystems = terminologyFiles.getValue("${TerminologySiteWriter.PAGES_PATH}code_systems-gen.adoc")
        assertContains(codeSystems, "xref:terminology:iso-code_sets-iso_639-1-gen.adoc[iso_639-1]")
    }

    @Test
    fun resourcesNamedInModelsHaveTheirPages() {
        assertEquals("iso-code_sets-iso_639-1", terminology.pageOf("iso.iso_639-1"))
        assertEquals("iana-code_sets-media_types", terminology.pageOf("media_types"))
        assertEquals("iana-code_sets-media_types", terminology.pageOf("IANA_media-types"))
        assertEquals("openehr-value_sets-setting", terminology.pageOf("openehr.Setting"))
        assertEquals("openehr", terminology.pageOf("openehr"))
        assertNull(terminology.pageOf("iso.iso_3166-2"))
        assertNull(terminology.pageOf("unknown"))
    }

    @Test
    fun valueConstraintsAndStringsAreLinked() {
        AdocLinks.configure(emptyList(), terminology)
        assertEquals("String «xref:terminology:iso-code_sets-iso_639-1-gen.adoc[iso.iso_639-1]»", AdocLinks.withValueSetLinks("String «iso.iso_639-1»"))
        assertEquals("String «iso.iso_3166-2»", AdocLinks.withValueSetLinks("String «iso.iso_3166-2»"))
        assertEquals("x = \"xref:terminology:openehr-value_sets-setting-gen.adoc[setting]\" and y", AdocLinks.withLinks("x = \"setting\" and y"))
    }

    @Test
    fun valueConstraintsNotLinkedForWantOfTerminologyAreKept() {
        AdocLinks.configure(emptyList(), null)
        assertEquals("String «iso.iso_639-1»", AdocLinks.withValueSetLinks("String «iso.iso_639-1»"))
        AdocLinks.withValueSetLinks("List<String> «iana.media_types»")
        AdocLinks.withValueSetLinks("String «iso.iso_639-1»")
        assertEquals(setOf("iana.media_types", "iso.iso_639-1"), AdocLinks.valueSetsNotLinked)
        val message = AntoraPublisher.valueSetsNotLinkedMessage(AdocLinks.valueSetsNotLinked)
        assertContains(message, "2 value sets or code sets («iana.media_types», «iso.iso_639-1»)")
        assertContains(message, "no terminology repository is set")
        assertTrue(AntoraPublisher.valueSetsNotLinkedMessage((1..7).map { it -> "x.v$it" }.toSortedSet()).contains("«x.v5», ..."))

        // with the terminology pages, those not found are not kept: they are not for want of a repository
        AdocLinks.configure(emptyList(), terminology)
        AdocLinks.withValueSetLinks("String «iso.iso_3166-2»")
        assertTrue(AdocLinks.valueSetsNotLinked.isEmpty())
    }

    @Test
    fun theUnitsHaveAPageWithASectionPerProperty() {
        val page = knowledgeFiles.getValue("${KnowledgeSiteWriter.PAGES_PATH}units-gen.adoc")
        assertContains(page, "1 property, 2 units")
        assertContains(page, "[#units_0]\n=== Length\n")
        val properties = knowledgeFiles.getValue("${KnowledgeSiteWriter.EXAMPLES_PATH}units/properties.adoc")
        assertContains(properties, "|<<units_0,Length>>\n|122\n|2\n|m\n")
        val units = knowledgeFiles.getValue("${KnowledgeSiteWriter.EXAMPLES_PATH}units/0.adoc")
        assertContains(units, "|m\n|meter\n|1\n|0\n|yes\n|m\n")
        assertContains(units, "|pass:c[[in_i\\]]\n|inch\n|2.54\n|-2\n|\n")
        assertEquals(".Knowledge\n* xref:knowledge:units-gen.adoc[]\n", knowledgeFiles.getValue(KnowledgeSiteWriter.NAV_PATH))
    }

    // ---- Implementation ----

    private fun write(dir: File, path: String, text: String) {
        val file = File(dir, path)
        file.parentFile.mkdirs()
        file.writeText(text)
    }
}
