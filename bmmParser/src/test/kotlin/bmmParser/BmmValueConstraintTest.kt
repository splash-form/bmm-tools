package bmmParser

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.splashform.bmmCompiler.BmmModelValidator
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.LoggerConfig
import org.splashform.grammarUtils.logger.CompileStatusReporter
import org.splashform.terminology.TerminologyAccess
import org.splashform.terminology.TerminologyEnv
import org.splashform.terminology.TerminologyRepository
import org.splashform.terminology.UnitsRepository
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The value-set constraints of types (`prop language : CODE_PHRASE «iso.iso_639-1»`), checked by
 * [BmmModelValidator.validateValueConstraints] against a terminology repository: the openEHR
 * models of the test resources, against a small repository written here; and the BMM models of
 * the sibling checkouts `~/openEHR/openehr-bmm` and `~/Splash/splashlang/splashlang-bmm`
 * (each skipped if absent) against the SPLASH repository, if there, printing the warnings.
 */
class BmmValueConstraintTest {

    // ---- Test resources ----

    @Test
    fun unknownNamespacesAreWarned(@TempDir dir: File) {
        LoggerConfig.autoDetect(LogLevel.ERROR)
        val model = modelWith(File(resource("bmml/pass/openEHR").toURI()).absolutePath, "DV_MULTIMEDIA")
        val warnings = valueSetWarnings(model, access(dir))
        // iso.iso_639-1 and iana.media-types are in the repository, the others not
        assertEquals(
            listOf("COMPOSITION" to "iso.iso_3166-1-alpha2", "DV_ENCAPSULATED" to "iana.character-sets",
                "DV_MULTIMEDIA" to "iana.compression-algorithms", "DV_MULTIMEDIA" to "iana.integrity-check-algorithms",
                "ENTRY" to "iana.character-sets", "PARTICIPATION" to "openehr.Participation_function",
                "PARTICIPATION" to "openehr.Participation_mode"),
            warnings.map { it -> it.first to it.second.substringAfter('«').substringBefore('»') }.distinct().sortedBy { it -> it.toString() }
        )
        assertTrue(warnings.all { it -> it.second.contains("is not a code system, code set or value set") })
    }

    // ---- The BMM repositories ----

    @Test
    fun sweepValueConstraints() {
        val terminology = TerminologyEnv.availableAccess ?: return
        val home = System.getProperty("user.home")
        listOf("$home/openEHR/openehr-bmm", "$home/Splash/splashlang/splashlang-bmm")
            .filter { it -> File(it).isDirectory }
            .forEach { path ->
                val repo = BmmRepository("value-sets-${File(path).name}", path)
                repo.bmmCompiler.loadRepository()
                val warnings = repo.bmmModels.values.flatMap { it -> valueSetWarnings(it, terminology) }.distinct()
                println("==== ${File(path).name}: ${warnings.size} value-set constraints not in ${terminology.terminologies.rootDir.path}")
                warnings.forEach { it -> println("  ${it.first}: ${it.second}") }
            }
    }

    // ---- Implementation ----

    private fun resource(path: String) = BmmValueConstraintTest::class.java.classLoader.getResource(path) ?: error("no resource $path")

    /** The model of the repository at [path] that has the class [className]. */
    private fun modelWith(path: String, className: String): BmmModel {
        val repository = BmmRepository("value-sets", path)
        repository.bmmCompiler.loadRepository()
        return repository.bmmModels.values.firstOrNull { it -> it.hasClassDefinition(className) } ?: error("no model with $className")
    }

    /** The warnings about value-set constraints of the classes of [model], as (class, message). */
    private fun valueSetWarnings(model: BmmModel, terminology: TerminologyAccess): List<Pair<String, String>> {
        val reporter = CompileStatusReporter(model.modelId)
        val validator = BmmModelValidator(model, reporter, terminology)
        model.classDefinitions.values.forEach { it -> validator.validateValueConstraints(it) }
        return reporter.statuses.flatMap { (_, statuses) -> statuses.filter { it -> it.level == LogLevel.WARN }.map { it -> it } }
            .map { it -> it.sourceArtefactPath.substringAfterLast(File.separator).substringBefore('.') to it.message }
    }

    /** A terminology repository with the code sets `iso.iso_639-1` and `iana.media-types` only. */
    private fun access(dir: File): TerminologyAccess {
        File(dir, "code_systems.csv").writeText(
            "issuer,code_namespace,terminology_uri,terminology_code_uri_root,description,map-fhir\n" +
                "iso,iso_639-1,http://iso.org/code_sets/iso_639-1,http://iso.org/code_sets/iso_639-1/,languages,\n"
        )
        File(dir, "iana/code_sets/media-types").mkdirs()
        File(dir, "iana/code_sets/media-types/codes.csv").writeText("code,description\ntext/plain,\n")
        return TerminologyAccess(TerminologyRepository(dir), UnitsRepository(File(dir, "units")))
    }
}
