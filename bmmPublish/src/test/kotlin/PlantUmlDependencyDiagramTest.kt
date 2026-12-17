import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.metaModel.model.BmmPackage
import org.splashform.bmmModel.metaModel.model.BmmPackageContainer
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.LoggerConfig
import org.splashform.publisher.plantuml.PlantUmlDependencyDiagram
import org.splashform.publisher.plantuml.PlantUmlDependencyDiagram.Companion.alias
import java.io.File

/**
 * The package dependency diagrams ([PlantUmlDependencyDiagram]) of the models of the openEHR BMML
 * test library, and of a package with packages below it: packages declared once, arrows between
 * them only, with the dependencies counted.
 */
class PlantUmlDependencyDiagramTest {

    companion object {
        private lateinit var bmmModels: Map<String, BmmModel>

        @BeforeAll
        @JvmStatic
        fun setup() {
            LoggerConfig.autoDetect(LogLevel.WARN)
            val root = File(checkNotNull(PlantUmlDependencyDiagramTest::class.java.classLoader.getResource("openEHR")).toURI())
            val repository = BmmRepository(root.name, root.absolutePath)
            repository.bmmCompiler.loadRepository()
            bmmModels = repository.bmmModels
        }

        private val DECLARATION = Regex("""^\s*package "[^"]*" as (\w+)(?: #\w+)? \{$""")

        private val ARROW = Regex("""^(\w+) \.\.> (\w+) : (\d+ is_a|\d+ use|\d+ is_a, \d+ use)$""")

        private const val EXTRACT_PATH = "domain-healthcare.ehr_extract"
    }

    private val healthcare: BmmModel
        get() = bmmModels.values.first { it -> it.modelId.endsWith(":domain-healthcare") }

    /** The package [EXTRACT_PATH] of [healthcare]: found by its path, below the top level, its case as written. */
    private fun extractPackage(): BmmPackage {
        assertTrue(healthcare.hasPackagePath(EXTRACT_PATH))
        assertFalse(healthcare.hasPackagePath(EXTRACT_PATH.uppercase()))
        return checkNotNull(healthcare.packageAtPath(EXTRACT_PATH)).also { it -> assertEquals(EXTRACT_PATH, it.path) }
    }

    /** The packages declared and the arrows of [text], checked: each package declared once, each arrow between packages declared, not to itself. */
    private fun parse(text: String): Pair<List<String>, Map<Pair<String, String>, String>> {
        val lines = text.lines()
        val declared = lines.mapNotNull { it -> DECLARATION.find(it)?.groupValues?.get(1) }
        assertEquals(declared.toSet().size, declared.size, "declared twice: ${declared.groupBy { it }.filter { it.value.size > 1 }.keys}")
        val arrows = lines.filter { it -> " ..> " in it }.associate { line ->
            val match = checkNotNull(ARROW.find(line)) { "not an arrow: $line" }
            val (from, to, label) = match.destructured
            assertTrue(from in declared && to in declared && from != to, line)
            Pair(from, to) to label
        }
        return Pair(declared, arrows)
    }

    @Test
    fun theDiagramsOfTheModelsAreWellFormed() {
        bmmModels.values.forEach { model ->
            val document = PlantUmlDependencyDiagram(null).document(model)
            assertTrue(document.startsWith("@startuml\n") && document.endsWith("@enduml\n"))
            val (declared, _) = parse(document)
            model.doRecursivePackages { it -> assertTrue(alias(it.path) in declared, "${model.modelId}: ${it.path} not shown") }
        }
        val (_, arrows) = parse(PlantUmlDependencyDiagram(null).text(healthcare))
        assertTrue(arrows.size > 30, "only ${arrows.size} arrows")
        // e.g. classes of ehr inherit from classes of versioning, and have features typed by them
        val label = arrows[Pair(alias("domain-healthcare.ehr"), alias("infostructure.versioning"))]
        assertTrue(label != null && "is_a" in label && "use" in label, label)
    }

    @Test
    fun aPackageHasTheDependenciesOfItsPackagesAndThoseOutsideCited() {
        val extract = extractPackage()
        val text = PlantUmlDependencyDiagram(null).text(healthcare, extract)
        val (declared, arrows) = parse(text)
        // the packages below, nested, and those of other packages depended on, by path, pale
        assertTrue(alias("$EXTRACT_PATH.sync_extract") in declared)
        assertTrue("package \"infostructure.versioning\" as ${alias("infostructure.versioning")} ${PlantUmlDependencyDiagram.CITED_COLOUR} {" in text, text)
        assertTrue(arrows[Pair(alias("$EXTRACT_PATH.sync_extract"), alias("$EXTRACT_PATH.message"))]?.contains("is_a") == true, arrows.toString())
        // representation packages outside the scope are left out
        assertTrue(declared.none { it -> it.startsWith(alias("representation")) }, declared.toString())
        // the packages of the scope only depend: none of those cited
        val cited = declared.filter { it -> !it.startsWith(alias(EXTRACT_PATH)) }
        assertTrue(cited.isNotEmpty() && arrows.keys.none { it -> it.first in cited }, arrows.toString())
    }

    @Test
    fun deeperPackagesAreFoldedIntoTheirAncestors() {
        val (declared, arrows) = parse(PlantUmlDependencyDiagram(1).text(healthcare))
        assertEquals(healthcare.packages.values.map { it -> alias(it.path) }.toSet(), declared.toSet())
        assertTrue(arrows.isNotEmpty())
        val full = parse(PlantUmlDependencyDiagram(null).text(healthcare)).second
        // the uses of domain-healthcare's packages on foundation's, summed
        val folded = full.filterKeys { it -> it.first.startsWith(alias("domain-healthcare")) && it.second.startsWith(alias("foundation")) }
            .values.sumOf { it -> Regex("""(\d+) use""").find(it)?.groupValues?.get(1)?.toInt() ?: 0 }
        assertEquals("$folded use", arrows[Pair(alias("domain-healthcare"), alias("foundation"))])
    }

    @Test
    fun byDefaultTwoLevelsOfPackagesAreShown() {
        val (declared, _) = parse(PlantUmlDependencyDiagram().text(healthcare))
        val expected = healthcare.packages.values.flatMap { top -> listOf(alias(top.path)) + top.packages.values.map { it -> alias(it.path) } }
        assertEquals(expected.toSet(), declared.toSet())
    }

    @Test
    fun onlyModelsAndPackagesWithPackagesHaveDiagrams() {
        val extract = extractPackage()
        assertTrue(PlantUmlDependencyDiagram.hasDiagram(healthcare as BmmPackageContainer))
        assertTrue(PlantUmlDependencyDiagram.hasDiagram(extract))
        assertFalse(PlantUmlDependencyDiagram.hasDiagram(extract.packages.values.first { it -> it.packages.isEmpty() }))
    }
}
