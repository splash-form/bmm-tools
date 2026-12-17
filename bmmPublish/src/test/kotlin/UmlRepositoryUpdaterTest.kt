import java.io.File
import java.nio.file.Files
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.LoggerConfig
import org.splashform.publisher.uml.LocalUmlRenderer
import org.splashform.publisher.uml.UmlDiagram
import org.splashform.publisher.uml.UmlDiagramKind
import org.splashform.publisher.uml.UmlImageFormat
import org.splashform.publisher.uml.UmlRenderResult
import org.splashform.publisher.uml.UmlRenderer
import org.splashform.publisher.uml.UmlRepositoryUpdater
import org.splashform.publisher.uml.UmlRepositoryUpdater.Companion.MARKER
import org.splashform.publisher.uml.UmlRepositoryUpdater.Companion.imageOf
import org.splashform.publisher.uml.UmlRepositoryUpdater.Companion.recordedHash
import org.splashform.publisher.uml.UmlRepositoryUpdater.Companion.sha256

/**
 * The updater of the `uml/` directory of a repository ([UmlRepositoryUpdater]), on the openEHR
 * BMML test library (its sources read only, its diagrams written to a temporary directory): the
 * layout, writing and rendering only what changed, and owning only its own files.
 */
class UmlRepositoryUpdaterTest {

    companion object {
        private lateinit var bmmModels: Map<String, BmmModel>
        private lateinit var bmmSrcDir: File

        @BeforeAll
        @JvmStatic
        fun setup() {
            LoggerConfig.autoDetect(LogLevel.WARN)
            val root = File(checkNotNull(UmlRepositoryUpdaterTest::class.java.classLoader.getResource("openEHR")).toURI())
            val repository = BmmRepository(root.name, root.absolutePath)
            repository.bmmCompiler.loadRepository()
            bmmModels = repository.bmmModels
            bmmSrcDir = repository.absBmmSrcDir
        }
    }

    /** A renderer counting its renders, failing on texts containing `FAIL`. */
    private class FakeRenderer : UmlRenderer {
        val rendered = mutableListOf<String>()
        override val description: String = "fake"
        override fun render(text: String, format: UmlImageFormat): UmlRenderResult =
            if ("FAIL" in text) UmlRenderResult.Failed("line 2: fails")
            else UmlRenderResult.Rendered("<?xml version=\"1.0\"?><svg>${rendered.size}</svg>".toByteArray().also { rendered.add(text) }, format)
    }

    private val umlDir: File = Files.createTempDirectory("uml-updater").toFile()

    @AfterEach
    fun cleanUp() {
        umlDir.deleteRecursively()
    }

    private fun updater(renderer: UmlRenderer?) = UmlRepositoryUpdater(umlDir, bmmSrcDir, renderer)

    private fun rel(file: File): String = file.relativeTo(umlDir).path

    @Test
    fun theDiagramsMirrorThePackageDirectories() {
        val diagrams = updater(null).diagrams(bmmModels.values)
        val paths = diagrams.map { it -> rel(it.file) }
        assertEquals(paths.toSet().size, paths.size)
        // a package of an imported component, once though imported by several models
        assertTrue("infostructure/org.openehr/versioning/versioning.class.puml" in paths, paths.joinToString("\n"))
        // the dependency diagram of the top package of a model: the model's
        assertTrue("domain-healthcare/org.openehr/domain-healthcare.deps.puml" in paths, paths.joinToString("\n"))
        diagrams.forEach { it ->
            assertTrue(it.text.startsWith("$MARKER\n@startuml\n") && it.text.endsWith("@enduml\n"), it.text.take(200))
            assertEquals(it.kind, UmlDiagramKind.of(it.file))
            assertFalse("!pragma" in it.text)
        }
        // the classes link to neutral class links
        val versioning = diagrams.first { it -> rel(it.file).endsWith("versioning.class.puml") }
        assertTrue(Regex("""\[\[bmm:infostructure\.versioning/\w+]]""").containsMatchIn(versioning.text), versioning.text)
    }

    @Test
    fun onlyWhatChangedIsWrittenAndRendered() {
        val renderer = FakeRenderer()
        val diagrams = updater(renderer).diagrams(bmmModels.values)
        val first = updater(renderer).update(diagrams)
        assertEquals(diagrams.size, first.written.size)
        assertEquals(diagrams.size, first.rendered.size)
        diagrams.forEach { it -> assertEquals(sha256(it.text), recordedHash(imageOf(it.file))) }

        val again = updater(renderer).update(updater(renderer).diagrams(bmmModels.values))
        assertEquals(0, again.written.size + again.rendered.size + again.deleted.size, again.summary)

        // one diagram changed
        val changed = diagrams.mapIndexed { i, it -> if (i == 3) it.copy(text = it.text.replace("@enduml", "class NEW\n@enduml")) else it }
        val third = updater(renderer).update(changed)
        assertEquals(listOf(diagrams[3].file), third.written)
        assertEquals(listOf(diagrams[3].file), third.rendered)
    }

    @Test
    fun windowsLineEndsAreNoChange() {
        val renderer = FakeRenderer()
        val diagrams = updater(renderer).diagrams(bmmModels.values)
        updater(renderer).update(diagrams)
        val file = diagrams[0].file
        file.writeText(file.readText().replace("\n", "\r\n"))
        val report = updater(renderer).update(diagrams)
        assertEquals(0, report.written.size + report.rendered.size, report.summary)
    }

    @Test
    fun onlyTheUpdatersOwnFilesAreChangedOrDeleted() {
        val renderer = FakeRenderer()
        val diagrams = updater(renderer).diagrams(bmmModels.values)
        updater(renderer).update(diagrams)

        // a diagram of another kind, and a note, in a package directory
        val dir = diagrams[0].file.parentFile
        val objectDiagram = File(dir, "example.object.puml").apply { writeText("@startuml\nobject a\n@enduml\n") }
        val note = File(dir, "notes.txt").apply { writeText("notes") }
        // a generated diagram taken over by hand (marker removed)
        val takenOver = diagrams[1].file
        takenOver.writeText(takenOver.readText().removePrefix("$MARKER\n").replace("@enduml", "note \"mine\" as N\n@enduml"))
        // a generated diagram of a package gone
        val gone = File(umlDir, "foundation/org.openehr/gone/gone.class.puml").apply { parentFile.mkdirs(); writeText("$MARKER\n@startuml\nclass A\n@enduml\n") }
        imageOf(gone).writeText("<svg/>")

        val report = updater(renderer).update(diagrams)
        assertEquals(listOf(takenOver), report.notOwned)
        assertTrue("mine" in takenOver.readText())
        assertEquals(listOf(gone), report.deleted)
        assertFalse(gone.parentFile.exists(), "empty directory left")
        assertTrue(File(umlDir, "foundation/org.openehr").isDirectory)
        // the texts not the updater's are rendered, as any text changed
        assertEquals(setOf(objectDiagram, takenOver), report.rendered.toSet())
        assertTrue(objectDiagram.isFile && note.isFile && imageOf(objectDiagram).isFile)

        // an object diagram alone in a directory with no package keeps it
        val lone = File(umlDir, "other/x.object.puml").apply { parentFile.mkdirs(); writeText("@startuml\nobject b\n@enduml\n") }
        updater(renderer).update(diagrams)
        assertTrue(lone.isFile && imageOf(lone).isFile)
    }

    @Test
    fun failuresKeepTheOldImagesAndCancellingStops() {
        val renderer = FakeRenderer()
        val diagrams = updater(renderer).diagrams(bmmModels.values)
        updater(renderer).update(diagrams)
        val image = imageOf(diagrams[0].file)
        val old = image.readText()

        val failing = diagrams.mapIndexed { i, it -> if (i == 0) it.copy(text = it.text.replace("@enduml", "FAIL\n@enduml")) else it }
        val report = updater(renderer).update(failing)
        assertEquals(mapOf(diagrams[0].file to "line 2: fails"), report.failed)
        assertEquals(old, image.readText())
        // still out of date: tried again next time
        assertEquals(setOf(diagrams[0].file), updater(renderer).update(failing).failed.keys)

        // no renderer: the texts are written, the images out of date reported
        val changed = diagrams.map { it -> it.copy(text = it.text.replace("@enduml", "class X\n@enduml")) }
        val noRenderer = updater(null).update(changed)
        assertEquals(diagrams.size, noRenderer.written.size)
        assertEquals(diagrams.size, noRenderer.outOfDate.size)

        // cancelled after 2 renders
        var calls = 0
        val cancelled = updater(renderer).update(changed, isCancelled = { calls++ >= 2 })
        assertTrue(cancelled.cancelled)
        assertEquals(2, cancelled.rendered.size)
        assertEquals(diagrams.size - 2, cancelled.outOfDate.size)
    }

    @Test
    fun theLocalRendererMakesImagesWithTheHashAndTheLinks() {
        val diagrams = updater(null).diagrams(bmmModels.values)
        val versioning = diagrams.first { it -> rel(it.file).endsWith("versioning.class.puml") }
        val report = updater(LocalUmlRenderer()).update(listOf(versioning))
        assertEquals(listOf(versioning.file), report.rendered, report.failed.toString())
        val svg = imageOf(versioning.file).readText()
        assertEquals(sha256(versioning.text), recordedHash(imageOf(versioning.file)))
        assertTrue(svg.contains("<svg") && svg.contains("bmm:infostructure.versioning/"), svg.take(1000))
    }

}
