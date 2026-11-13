import org.splashform.bmmCompiler.BmmCompiler
import org.splashform.bmmModel.modelAccess.BmmModelAccess
import org.splashform.bmmWorkbench.classStatuses
import org.splashform.grammarUtils.LogLevel
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The statuses of the compiler for a class ([classStatuses]), in a copy of the `openehr-bmm`
 * repository (a sibling checkout under `~/openEHR`) in which COMPOSITION has an error.
 */
class ClassStatusesTest {

    @Test
    fun statusesOfClassInError() {
        val copy = Files.createTempDirectory("bmm-validity").toFile()
        try {
            File(System.getProperty("user.home"), "openEHR/openehr-bmm/bmm").copyRecursively(File(copy, "bmm"))
            val file = File(copy, "bmm/foundation/org.openehr/subject_record/composition/COMPOSITION.bmml")
            // LOCATABLE.name is a DV_TEXT: an Integer does not conform to it
            file.writeText(file.readText().replace("feature_group (\"access\")\n", "feature_group (\"access\")\n\n    prop name : Integer ;\n"))
            BmmCompiler.loadRepository(copy.absolutePath)

            val composition = BmmModelAccess.bmmModels.values.mapNotNull { it -> it.classDefinitions["COMPOSITION"] }.first()
            val statuses = classStatuses(composition)
            println(statuses.joinToString("\n"))
            assertEquals(1, statuses.size)
            assertEquals(LogLevel.ERROR, statuses.single().level)
            assertTrue(statuses.single().message.contains("name"))

            val section = BmmModelAccess.bmmModels.values.mapNotNull { it -> it.classDefinitions["SECTION"] }.first()
            assertEquals(emptyList(), classStatuses(section))
        } finally {
            copy.deleteRecursively()
        }
    }
}
