import org.splashform.bmmModel.metaModel.model.BmmPackage
import org.splashform.bmmModel.metaModel.model.BmmPackageContainer
import org.splashform.bmmWorkbench.classBadges
import org.splashform.bmmWorkbench.classStatuses
import org.splashform.bmmWorkbench.containerBadges
import org.splashform.grammarUtils.LogLevel
import org.splashform.workbenchUi.IconBadge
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
            File(System.getProperty("user.home"), "openEHR/openehr-bmm/_repo.json").copyTo(File(copy, "_repo.json"))
            // the features of PATHABLE are abstract, an error in every concrete class inheriting them, as
            // long as the model does not define them there: made concrete here, for the error below to be the only one
            val pathable = File(copy, "bmm/representation/org.openehr/data_marking/PATHABLE.bmml")
            pathable.writeText(pathable.readText().replace("abstract parent :", "func parent :").replace("abstract func ", "func "))
            val file = File(copy, "bmm/foundation/org.openehr/subject_record/composition/COMPOSITION.bmml")
            // LOCATABLE.name is a DV_TEXT: an Integer does not conform to it
            file.writeText(file.readText().replace("feature_group (\"access\")\n", "feature_group (\"access\")\n\n    prop name : Integer ;\n"))
            val bmmModels = compileRepository(copy.absolutePath)

            val composition = bmmModels.values.mapNotNull { it -> it.classDefinitions["COMPOSITION"] }.first()
            val statuses = classStatuses(composition)
            println(statuses.joinToString("\n"))
            // its one error; its warnings are of names not resolved in its invariants
            val errors = statuses.filter { it -> it.level == LogLevel.ERROR }
            assertEquals(1, errors.size)
            assertTrue(errors.single().message.contains("name"))
            assertTrue(statuses.all { it -> it.level == LogLevel.ERROR || it.level == LogLevel.WARN })

            val section = bmmModels.values.mapNotNull { it -> it.classDefinitions["SECTION"] }.first()
            assertEquals(emptyList(), classStatuses(section))

            val badges = classBadges(listOf(composition, section))
            assertEquals(mapOf(composition.classPath to IconBadge.ERROR), badges)

            // every model and package on the way down to COMPOSITION carries its error, and
            // nothing else carries a badge
            val models = bmmModels.values.toList()
            val containers = containerBadges(models, badges)
            fun pathTo(container: BmmPackageContainer): List<BmmPackageContainer>? =
                when {
                    container is BmmPackage && container.classes.any { it -> it.classPath == composition.classPath } -> listOf(container)
                    else -> container.packages.values.firstNotNullOfOrNull { it -> pathTo(it) }?.let { it -> listOf(container) + it }
                }
            val paths = models.mapNotNull { it -> pathTo(it) }
            assertTrue(paths.isNotEmpty())
            assertEquals(paths.flatten().toSet(), containers.keys)
            assertTrue(containers.values.all { it -> it == IconBadge.ERROR })
        } finally {
            copy.deleteRecursively()
        }
    }
}
