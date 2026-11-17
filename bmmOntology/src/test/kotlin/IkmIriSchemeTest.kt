import org.splashform.bmmOntology.IkmIriScheme
import org.splashform.bmmOntology.RmOntologyIris
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** The IRIs of the IKM ontologies of BMM models, as published (see the IKM publisher of bmmPublish). */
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
        assertEquals("http://bki.skane.se/ikm/ont/ikmopenehr:rmtype", scheme.catalogueTerm("rmtype"))
        assertEquals("http://bki.skane.se/ikm/ont/thing.dp.kguri", scheme.ikmTerm("thing.dp.kguri"))
        assertEquals("http://bki.skane.se/ikm/id/ontology/ikmopenehr/_history/20261110-openehr1", scheme.catalogueOntologyVersion)
        assertEquals("http://bki.skane.se/ikm/id/kg__module/openehr-draft-example", scheme.module("openehr-draft-example"))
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
    fun anotherRootGivesAllTheIrisUnderIt() {
        val other = RmOntologyIris("org.x_y", "2.0", IkmIriScheme("http://example.org/ikm/"))
        assertEquals("http://example.org/ikm/id/ikmopenehr:rmtype/org.x_y/2.0/C", other.rmTypeIri("C"))
        assertEquals("http://example.org/ikm/id/ontology/ikm-org.x_y", other.ontologyIri)
    }
}
