package modelAccess

import org.splashform.bmmModel.modelAccess.AmmProfile
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AmmProfileTest {

    @Test
    fun roundTripsThroughJson() {
        val profile = AmmProfile(
            profileName = "openEHR",
            locatableClass = "LOCATABLE",
            rmPrimitiveTypeEquivalences = mapOf("Octet" to "Integer"),
            aomRmTypeSubstitutions = mapOf("INTEGER" to "Real", "Real" to "Double"),
            aomLifecycleMappings = mapOf("Draft" to "in_development")
        )

        val file = File.createTempFile("amm_profile", ".json")
        try {
            AmmProfile.writeTo(profile, file)
            val reloaded = AmmProfile.readFrom(file)

            assertEquals(profile, reloaded)
            assertTrue(reloaded.hasTypeSubstitution("INTEGER", "Double"))
            assertEquals("in_development", reloaded.aomLifecycleMapping("Draft"))
        } finally {
            file.delete()
        }
    }

    @Test
    fun readsRealOpenEhrProfile() {
        val repoDir = File(System.getProperty("user.home"), "openEHR/openehr-bmm")
        require(repoDir.isDirectory) { "openehr-bmm sibling checkout not found at $repoDir" }

        val profile = AmmProfile.readFromRepository(repoDir)
        assertNotNull(profile)

        assertEquals("openEHR", profile.profileName)
        assertEquals("LOCATABLE", profile.locatableClass)
        assertEquals("DATA_VALUE", profile.dataValueClass)
        assertEquals("ELEMENT", profile.infoItemClass)

        val terminologyCodeMapping = profile.aomRmTypeMappings.getValue("Terminology_code")
        assertEquals("CODE_PHRASE", terminologyCodeMapping.targetClassName)
        assertEquals(
            "terminology_id",
            terminologyCodeMapping.propertyMappings.getValue("terminology_id").targetPropertyName
        )

        assertTrue(profile.hasTypeSubstitution("INTEGER", "Double"))
        assertEquals("in_development", profile.aomLifecycleMapping("Draft"))
        assertEquals("OBS", profile.rmShortName("OBSERVATION"))
    }

    @Test
    fun shortNamesOfRmClassesAreFromTheProfileElseTheStartOfTheirNames() {
        val profile = AmmProfile(rmShortNames = mapOf("OBSERVATION" to "OBS"))
        assertEquals("OBS", profile.rmShortName("OBSERVATION"))
        assertEquals("OBS", profile.rmShortName("Observation"))
        assertEquals("CLUS", profile.rmShortName("CLUSTER"))
        assertEquals("ITEM", profile.rmShortName("ITEM"))
        assertEquals("EHR", profile.rmShortName("EHR"))
    }
}