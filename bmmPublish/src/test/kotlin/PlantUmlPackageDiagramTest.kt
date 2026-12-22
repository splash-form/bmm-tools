import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumeration
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.metaModel.model.BmmPackage
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.LoggerConfig
import org.splashform.publisher.plantuml.PlantUmlPackageDiagram
import java.io.File

/**
 * The UML class diagrams of the packages of the openEHR BMML test library ([PlantUmlPackageDiagram]):
 * PlantUML documents, whose relations only refer to classes declared in them, once; the inheritance
 * first, parents before children, then the classes, then the associations.
 */
class PlantUmlPackageDiagramTest {

    companion object {
        private lateinit var bmmModels: Map<String, BmmModel>

        @BeforeAll
        @JvmStatic
        fun setup() {
            LoggerConfig.autoDetect(LogLevel.WARN)
            val root = File(checkNotNull(PlantUmlPackageDiagramTest::class.java.classLoader.getResource("openEHR")).toURI())
            val repository = BmmRepository(root.name, root.absolutePath)
            repository.bmmCompiler.loadRepository()
            bmmModels = repository.bmmModels
        }

        /** A class declared: in full (`class NAME<T> [[...]] {`) or cited (`class "pkg.\nNAME<T>" as NAME ...`). */
        private val DECLARATION = Regex("""^(?:abstract )?(?:class|enum) (?:"[^"]*" as )?([A-Za-z0-9_]+)""")

        /** An association or inheritance, and the two classes it relates. */
        private val INHERITANCE = Regex("""^([A-Za-z0-9_]+) -\[#gray]up-\|> ([A-Za-z0-9_]+)$""")

        private val RELATION = Regex("""^([A-Za-z0-9_]+) (?:\*--> "[^"]*"|-\[#gray]up-\|>) ([A-Za-z0-9_]+)$""")
    }

    private val diagram = PlantUmlPackageDiagram()

    /** All the non-empty packages of the models, at any depth. */
    private fun packages(): List<BmmPackage> {
        val result = mutableListOf<BmmPackage>()
        bmmModels.values.forEach { model -> model.doRecursivePackages { pkg -> if (!pkg.isEmpty) result.add(pkg) } }
        return result
    }

    @Test
    fun aDiagramIsAPlantUmlDocument() {
        val pkg = packages().first()
        val document = diagram.document(pkg)
        assertTrue(document.startsWith("@startuml\n") && document.endsWith("@enduml\n"), document)
        assertEquals(PlantUmlPackageDiagram.START + diagram.text(pkg) + PlantUmlPackageDiagram.END, document)
        // no links unless asked for
        assertFalse("[[" in document)
    }

    @Test
    fun classesLinkToWhatIsGiven() {
        val pkg = packages().first { it -> it.classes.isNotEmpty() }
        val text = PlantUmlPackageDiagram { it -> "bmm:${it.name}" }.text(pkg)
        pkg.classes.forEach { it -> assertTrue("[[bmm:${it.name}]]" in text, "${it.name} not linked in\n$text") }
    }

    @Test
    fun relationsReferToClassesDeclaredOnce() {
        val packages = packages()
        assertTrue(packages.size > 20, "only ${packages.size} packages")
        var relations = 0
        packages.forEach { pkg ->
            val lines = diagram.text(pkg).lines()
            val declared = lines.mapNotNull { it -> DECLARATION.find(it)?.groupValues?.get(1) }
            assertEquals(declared.toSet().size, declared.size, "${pkg.name}: declared twice: ${declared.groupBy { it }.filter { it.value.size > 1 }.keys}")
            lines.mapNotNull { it -> RELATION.find(it) }.forEach { relation ->
                relations++
                relation.groupValues.drop(1).forEach { it -> assertTrue(it in declared, "${pkg.name}: $it not declared, in '${relation.value}'") }
            }
        }
        assertTrue(relations > 50, "only $relations relations")
    }

    @Test
    fun citedClassesAreAliasedByTheirNames() {
        // VERSION<T:LOCATABLE>, of the package versioning, is cited by the diagrams of packages using it
        val citing = packages().map { it -> diagram.text(it) }.filter { it -> "\\nVERSION<" in it }
        assertTrue(citing.isNotEmpty())
        citing.forEach { it -> assertTrue(Regex("""\\nVERSION<[^"]*>" as VERSION """).containsMatchIn(it), it) }
    }

    @Test
    fun enumerationsInheritFromTheGenericEnumerationOnly() {
        val withEnumerations = packages().filter { pkg -> pkg.classes.any { it -> it is BmmEnumeration } }
        assertTrue(withEnumerations.isNotEmpty())
        withEnumerations.forEach { pkg ->
            val text = diagram.text(pkg)
            pkg.classes.filterIsInstance<BmmEnumeration>().forEach { it ->
                assertTrue(Regex("""(?m)^${it.name} -\[#gray]up-\|> Enumeration_(String|Integer)$""").containsMatchIn(text), "${pkg.name}: ${it.name}\n$text")
            }
            assertTrue(Regex("""\\nEnumeration<(String|Integer)>" as Enumeration_(String|Integer) """).containsMatchIn(text), text)
            // not the base types, nor Enumeration<T>, left unconnected
            assertFalse(Regex("""" as (String|Integer|Enumeration) """).containsMatchIn(text), text)
        }
    }

    @Test
    fun inheritanceComesFirstParentsBeforeChildren() {
        var checked = 0
        packages().forEach { pkg ->
            val lines = diagram.text(pkg).lines()
            val inheritance = lines.withIndex().filter { it -> INHERITANCE.matches(it.value) }
            if (inheritance.isEmpty()) return@forEach
            val lastInheritance = inheritance.last().index
            val firstOther = lines.indexOfFirst { it -> DECLARATION.containsMatchIn(it) || "*-->" in it }
            assertTrue(firstOther < 0 || lastInheritance < firstOther, "${pkg.name}: inheritance after classes or associations")
            val links = inheritance.map { it -> INHERITANCE.find(it.value)!!.groupValues.let { g -> g[1] to g[2] } }
            assertEquals(links.toSet().size, links.size, "${pkg.name}: inheritance written twice")
            // a class's links come after those of its parents in the diagram
            links.forEachIndexed { i, (_, parent) ->
                val parentLinks = links.withIndex().filter { it -> it.value.first == parent }
                parentLinks.forEach { it -> assertTrue(it.index < i, "${pkg.name}: ${links[i]} before ${it.value}") }
                checked++
            }
        }
        assertTrue(checked > 50, "only $checked links")
    }
}
