import com.sun.net.httpserver.HttpServer
import java.io.File
import java.net.InetSocketAddress
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import net.sourceforge.plantuml.code.TranscoderUtil
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.model.BmmPackage
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.LoggerConfig
import org.splashform.publisher.plantuml.PlantUmlDependencyDiagram
import org.splashform.publisher.plantuml.PlantUmlPackageDiagram
import org.splashform.publisher.uml.KrokiRenderer
import org.splashform.publisher.uml.LocalUmlRenderer
import org.splashform.publisher.uml.PlantUmlServerRenderer
import org.splashform.publisher.uml.PlantUmlTextEncoder
import org.splashform.publisher.uml.UmlImageFormat
import org.splashform.publisher.uml.UmlRenderResult
import org.splashform.publisher.uml.UmlRenderer
import org.splashform.publisher.uml.UmlRendererKind
import org.splashform.publisher.uml.UmlRendering

/**
 * The renderers of the UML diagrams: their settings from the config file, the local renderer
 * (PlantUML with Smetana) on the diagrams of the openEHR BMML test library, and the server
 * renderers against a stand-in server on this machine (nothing is sent elsewhere).
 */
class UmlRendererTest {

    companion object {
        private const val CLASS_DIAGRAM = "@startuml\nclass A\nclass B\nA <|-- B\nA --> \"0..*\" B : items\n@enduml\n"
    }

    private var server: HttpServer? = null

    @AfterEach
    fun stopServer() {
        server?.stop(0)
    }

    /** A server on this machine answering each request with [handler]'s status, headers and body (given the path and the body of the request); its URL. */
    private fun startServer(handler: (path: String, body: String) -> Triple<Int, Map<String, String>, ByteArray>): String {
        val httpServer = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        httpServer.createContext("/") { exchange ->
            val (status, headers, body) = handler(exchange.requestURI.rawPath, exchange.requestBody.readBytes().decodeToString())
            headers.forEach { (name, value) -> exchange.responseHeaders.add(name, value) }
            exchange.sendResponseHeaders(status, if (body.isEmpty()) -1 else body.size.toLong())
            if (body.isNotEmpty()) exchange.responseBody.use { it -> it.write(body) }
            exchange.close()
        }
        httpServer.start()
        server = httpServer
        return "http://127.0.0.1:${httpServer.address.port}"
    }

    private fun svgOf(result: UmlRenderResult): String {
        assertTrue(result is UmlRenderResult.Rendered, "not rendered: $result")
        return (result as UmlRenderResult.Rendered).image.decodeToString()
    }

    private fun config(text: String): JsonObject = Json.parseToJsonElement(text) as JsonObject

    @Test
    fun settingsAreReadFromTheConfigFile() {
        assertEquals(UmlRendering(), UmlRendering.fromConfig(config("{}")))
        assertEquals(UmlRendererKind.LOCAL, UmlRendering().renderer)
        assertEquals(
            UmlRendering(UmlRendererKind.KROKI, "http://localhost:8000/", UmlImageFormat.PNG, 5),
            UmlRendering.fromConfig(config("""{"uml_rendering": {"renderer": "kroki", "server_url": "http://localhost:8000/", "format": "png", "timeout_seconds": 5}}"""))
        )
        // not valid: the defaults
        assertEquals(UmlRendering(), UmlRendering.fromConfig(config("""{"uml_rendering": {"renderer": "graphviz", "format": "pdf", "timeout_seconds": -1}}""")))
        // the server URLs, without a final /
        assertEquals("http://localhost:8000", UmlRendering(UmlRendererKind.KROKI, "http://localhost:8000/").effectiveServerUrl)
        assertEquals(UmlRendering.DEFAULT_KROKI_URL, UmlRendering(UmlRendererKind.KROKI).effectiveServerUrl)
        assertEquals(UmlRendering.DEFAULT_PLANTUML_SERVER_URL, UmlRendering(UmlRendererKind.PLANTUML_SERVER).effectiveServerUrl)
        // the renderers
        assertTrue(UmlRenderer.of(UmlRendering()) is LocalUmlRenderer)
        assertTrue(UmlRenderer.of(UmlRendering(UmlRendererKind.KROKI)) is KrokiRenderer)
        assertTrue(UmlRenderer.of(UmlRendering(UmlRendererKind.PLANTUML_SERVER)) is PlantUmlServerRenderer)
        assertNull(UmlRenderer.of(UmlRendering(UmlRendererKind.NONE)))
    }

    @Test
    fun theLocalRendererRendersWithoutGraphviz() {
        val svg = svgOf(LocalUmlRenderer().render(CLASS_DIAGRAM))
        assertTrue(svg.contains("<svg"), svg.take(200))
        // Graphviz not found would be an image of the error, not the classes
        assertTrue(!svg.contains("Dot executable") && !svg.contains("Cannot find Graphviz"), svg.take(2000))
        val png = LocalUmlRenderer().render(CLASS_DIAGRAM, UmlImageFormat.PNG) as UmlRenderResult.Rendered
        assertEquals(listOf(0x89, 'P'.code, 'N'.code, 'G'.code), png.image.take(4).map { it -> it.toInt() and 0xFF })
    }

    @Test
    fun theLocalRendererInDarkModeMakesItsColoursAndTheCitedClassesDark() {
        val text = "@startuml\nclass A\nclass \"p.\\nB\" as B ${LocalUmlRenderer.CITED_COLOUR} {\n}\nA --> B\n@enduml\n"
        val light = String((LocalUmlRenderer().render(text) as UmlRenderResult.Rendered).image)
        val dark = String((LocalUmlRenderer(dark = true).render(text) as UmlRenderResult.Rendered).image)
        assertTrue(LocalUmlRenderer.CITED_COLOUR in light, light)
        assertTrue(LocalUmlRenderer.CITED_COLOUR !in dark, dark)
        assertTrue(LocalUmlRenderer.DARK_CITED_COLOUR in dark, dark)
        // the texts light
        assertTrue(Regex("""<text[^>]*fill="#FFF""").containsMatchIn(dark), dark)
    }

    @Test
    fun theLocalRendererReportsErrorsByLineOfTheTextGiven() {
        val result = LocalUmlRenderer().render("@startuml\nclass A\nA -->> B ((\n@enduml\n")
        assertTrue(result is UmlRenderResult.Failed, "$result")
        assertTrue((result as UmlRenderResult.Failed).message.startsWith("line 3"), result.message)
    }

    @Test
    fun theDiagramsOfTheTestLibraryRenderLocally() {
        LoggerConfig.autoDetect(LogLevel.WARN)
        val root = File(checkNotNull(UmlRendererTest::class.java.classLoader.getResource("openEHR")).toURI())
        val repository = BmmRepository(root.name, root.absolutePath)
        repository.bmmCompiler.loadRepository()
        val renderer = LocalUmlRenderer()
        val failures = mutableListOf<String>()
        var count = 0
        fun check(name: String, document: String) {
            count++
            when (val result = renderer.render(document)) {
                is UmlRenderResult.Failed -> failures.add("$name: ${result.message}")
                is UmlRenderResult.Rendered -> if (!result.image.decodeToString().contains("<svg")) failures.add("$name: not SVG")
            }
        }
        repository.bmmModels.values.forEach { model ->
            if (PlantUmlDependencyDiagram.hasDiagram(model))
                check("${model.modelId} deps", PlantUmlDependencyDiagram().document(model))
            model.doRecursivePackages { pkg: BmmPackage ->
                if (!pkg.isEmpty) check("${pkg.path} class", PlantUmlPackageDiagram().document(pkg))
                if (PlantUmlDependencyDiagram.hasDiagram(pkg)) check("${pkg.path} deps", PlantUmlDependencyDiagram().document(model, pkg))
            }
        }
        assertTrue(count > 10, "$count diagrams")
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    @Test
    fun theTextEncoderIsPlantUmls() {
        listOf(CLASS_DIAGRAM, "@startuml\nBob -> Alice : hello é ✓\n@enduml").forEach { text ->
            val encoded = PlantUmlTextEncoder.encode(text)
            assertTrue(encoded.all { it -> it.isLetterOrDigit() || it == '-' || it == '_' }, encoded)
            // PlantUML's decoder drops the final newline
            assertEquals(text.trimEnd('\n'), TranscoderUtil.getDefaultTranscoder().decode(encoded))
        }
    }

    @Test
    fun krokiIsSentTheTextAndItsErrorsAreReported() {
        var received: Pair<String, String>? = null
        val url = startServer { path, body ->
            received = path to body
            if ("((" in body) Triple(400, emptyMap(), "Syntax Error? (line: 2)\nmore".toByteArray())
            else Triple(200, mapOf("Content-Type" to "image/svg+xml"), "<svg/>".toByteArray())
        }
        val kroki = KrokiRenderer("$url", 5)
        assertEquals("<svg/>", svgOf(kroki.render(CLASS_DIAGRAM)))
        assertEquals("/plantuml/svg" to CLASS_DIAGRAM, received)
        kroki.render(CLASS_DIAGRAM, UmlImageFormat.PNG)
        assertEquals("/plantuml/png", received?.first)
        val failed = kroki.render("@startuml\n((\n@enduml") as UmlRenderResult.Failed
        assertEquals("Kroki ($url): 400: Syntax Error? (line: 2)", failed.message)
    }

    @Test
    fun aPlantUmlServerIsSentTheEncodedTextAndItsErrorsAreReported() {
        var path = ""
        val url = startServer { requestPath, _ ->
            path = requestPath
            val text = TranscoderUtil.getDefaultTranscoder().decode(requestPath.substringAfterLast('/'))
            if ("((" in text) Triple(400, mapOf("X-PlantUML-Diagram-Error" to "Syntax Error?", "X-PlantUML-Diagram-Error-Line" to "2"), "<svg/>".toByteArray())
            else Triple(200, emptyMap(), "<svg>$text</svg>".toByteArray())
        }
        val renderer = PlantUmlServerRenderer(url, 5)
        assertEquals("<svg>${CLASS_DIAGRAM.trimEnd('\n')}</svg>", svgOf(renderer.render(CLASS_DIAGRAM)))
        assertEquals("/svg/${PlantUmlTextEncoder.encode(CLASS_DIAGRAM)}", path)
        val failed = renderer.render("@startuml\n((\n@enduml") as UmlRenderResult.Failed
        assertEquals("PlantUML server ($url): line 2: Syntax Error?", failed.message)
    }

    @Test
    fun serversNotAnsweringAreReportedNotThrown() {
        val url = startServer { _, _ -> Thread.sleep(3000); Triple(200, emptyMap(), "<svg/>".toByteArray()) }
        val slow = KrokiRenderer(url, 1).render(CLASS_DIAGRAM)
        assertEquals(UmlRenderResult.Failed("Kroki ($url): no answer within 1 s"), slow)
        server?.stop(0)
        server = null
        val down = PlantUmlServerRenderer(url, 1).render(CLASS_DIAGRAM)
        assertTrue(down is UmlRenderResult.Failed && down.message.startsWith("PlantUML server ($url): "), "$down")
    }
}
