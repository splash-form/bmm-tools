import org.splashform.bmmOntology.IkmIriScheme
import org.splashform.bmmOntology.RmOntologyIris
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * The IRIs of the IKM ontologies of BMM models, as published (see the IKM publisher of bmmPublish),
 * and as in the IKM openEHR package (its `catalog-v001.xml` and the header of its RM ontologies).
 */
class IkmIriSchemeTest {

    private val iris: RmOntologyIris = RmOntologyIris("org.openehr_healthcare", "1.1.0")

    @Test
    fun rmIrisAreThoseOfThePublishedOntology() {
        assertEquals("ikm-org.openehr_healthcare", iris.ontologyName)
        assertEquals("http://bki.skane.se/ikm/id/ontology/ikm-org.openehr_healthcare", iris.ontologyIri)
        assertEquals("http://bki.skane.se/ikm/id/ontology/ikm-org.openehr_healthcare/_history/1.1.0", iris.ontologyVersionIri)
        assertEquals("http://bki.skane.se/ikm/id/ikmopenehr:referencemodel/org.openehr_healthcare/1.1.0", iris.referenceModelIri)
        assertEquals("http://bki.skane.se/ikm/id/ikmopenehr:rmtype/org.openehr_healthcare/1.1.0/COMPOSITION", iris.rmTypeIri("COMPOSITION"))
        assertEquals(
            "http://bki.skane.se/ikm/id/ikmopenehr:rmattribute/org.openehr_healthcare/1.1.0/AUTHORED_RESOURCE/translations",
            iris.rmAttributeIri("AUTHORED_RESOURCE", "translations")
        )
    }

    @Test
    fun vocabularyIrisAreThoseOfTheCatalogue() {
        val scheme = IkmIriScheme.default
        // the namespaces: ehr under the organisation root, ikm and tirs under the TIRS/IKM root
        assertEquals("http://kg.uid.regionstockholm.se/kg/ont/ikmopenehr#", scheme.catalogueNamespace)
        assertEquals("http://bki.skane.se/ikm/ont/", scheme.ikmNamespace)
        assertEquals("http://bki.skane.se/tirs/ont/", scheme.tirsNamespace)
        assertEquals("http://bki.skane.se/ikm/id/", scheme.idBase)

        assertEquals("http://kg.uid.regionstockholm.se/kg/ont/ikmopenehr#rmtype", scheme.catalogueTerm("rmtype"))
        assertEquals("http://bki.skane.se/ikm/ont/thing.dp.kguri", scheme.ikmTerm("thing.dp.kguri"))
        assertEquals("http://bki.skane.se/ikm/id/kg__module/openehr-draft-example", scheme.module("openehr-draft-example"))

        // the ontologies imported, as in the catalogue of the IKM openEHR package
        assertEquals("http://kg.uid.regionstockholm.se/kg/ont/ontology/ikmopenehr", scheme.catalogueOntology)
        assertEquals("http://kg.uid.regionstockholm.se/kg/ont/ontology/ikmopenehr/_history/20261215-sandbox1", scheme.catalogueOntologyVersion)
        assertEquals("http://bki.skane.se/ikm/_history/20261110-openehr1", scheme.ikmOntologyVersion(IkmIriScheme.IKM_TIRS_VERSION))
        assertEquals("http://bki.skane.se/tirs/ont/_history/20261110-openehr1", scheme.tirsOntologyVersion(IkmIriScheme.IKM_TIRS_VERSION))
    }

    @Test
    fun segmentsAreEncoded() {
        // as in the IKM example: archetype paths are one segment each
        assertEquals("%2F", IkmIriScheme.iriSegment("/"))
        assertEquals("%2Fcontent%5Bid2.1%5D", IkmIriScheme.iriSegment("/content[id2.1]"))
        assertEquals("EVENT%3CT%3E", IkmIriScheme.iriSegment("EVENT<T>"))
        assertEquals("a%20b%26c", IkmIriScheme.iriSegment("a b&c"))
        assertEquals("org.example::x-y_z~1@2", IkmIriScheme.iriSegment("org.example::x-y_z~1@2"))
        assertEquals("%C3%A5", IkmIriScheme.iriSegment("å"))
    }

    @Test
    fun aModelWithoutReleaseHasNoIris() {
        assertFailsWith<IllegalArgumentException> { RmOntologyIris("org.openehr_healthcare", "") }
        assertFailsWith<IllegalArgumentException> { RmOntologyIris("", "1.1.0") }
    }

    @Test
    fun theOrganisationRootIsThatOfTheCatalogueOnly() {
        val scheme = IkmIriScheme.forRoots(" http://example.org/ ", null)
        assertEquals("http://example.org", scheme.orgRoot)
        assertEquals("http://example.org/kg/ont/ikmopenehr#archetype", scheme.catalogueTerm("archetype"))
        assertEquals("http://example.org/kg/ont/ontology/ikmopenehr/_history/20261215-sandbox1", scheme.catalogueOntologyVersion)
        // the rest stays under the TIRS/IKM root
        val other = RmOntologyIris("org.x_y", "2.0", scheme)
        assertEquals("http://bki.skane.se/ikm/id/ikmopenehr:rmtype/org.x_y/2.0/C", other.rmTypeIri("C"))
        assertEquals("http://bki.skane.se/ikm/id/ontology/ikm-org.x_y", other.ontologyIri)
        assertEquals("http://bki.skane.se/ikm/ont/", scheme.ikmNamespace)
    }

    @Test
    fun theTirsIkmRootIsThatOfAllButTheCatalogue() {
        val scheme = IkmIriScheme.forRoots(null, "http://tools.example.org/")
        val other = RmOntologyIris("org.x_y", "2.0", scheme)
        assertEquals("http://tools.example.org/ikm/ont/resource", scheme.ikmTerm("resource"))
        assertEquals("http://tools.example.org/tirs/ont/", scheme.tirsNamespace)
        assertEquals("http://tools.example.org/ikm/_history/1", scheme.ikmOntologyVersion("1"))
        assertEquals("http://tools.example.org/ikm/id/", scheme.idBase)
        assertEquals("http://tools.example.org/ikm/id/ikmopenehr:rmtype/org.x_y/2.0/C", other.rmTypeIri("C"))
        assertEquals("http://tools.example.org/ikm/id/ontology/ikm-org.x_y", other.ontologyIri)
        assertEquals("http://tools.example.org/ikm/id/kg__module/m", scheme.module("m"))
        // the catalogue stays under the organisation root
        assertEquals("http://kg.uid.regionstockholm.se/kg/ont/ikmopenehr#rmtype", scheme.catalogueTerm("rmtype"))
        assertEquals("http://kg.uid.regionstockholm.se/kg/ont/ontology/ikmopenehr", scheme.catalogueOntology)
    }

    @Test
    fun noRootGivesTheDefault() {
        assertEquals(IkmIriScheme.default, IkmIriScheme.forRoots(null, null))
        assertEquals(IkmIriScheme.default, IkmIriScheme.forRoots("  ", ""))
        assertFailsWith<IllegalArgumentException> { IkmIriScheme("") }
        assertFailsWith<IllegalArgumentException> { IkmIriScheme(tirsIkmRoot = " ") }
    }
}
