package org.splashform.publisher.uml

import java.io.ByteArrayOutputStream
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.net.http.HttpTimeoutException
import java.time.Duration
import java.util.zip.Deflater

/**
 * The base of the renderers sending the texts to a server at [serverUrl] (no final `/`), over
 * HTTP, waiting at most [timeoutSeconds] for its answer.
 */
abstract class HttpUmlRenderer(val serverUrl: String, val timeoutSeconds: Int) : UmlRenderer {
    private val client: HttpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(timeoutSeconds.toLong()))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build()

    /** The request rendering [text] in [format], without its timeout. */
    protected abstract fun request(text: String, format: UmlImageFormat): HttpRequest.Builder

    /** Why the server did not render the text, from its [response] (not 200). */
    protected open fun failure(response: HttpResponse<ByteArray>): String =
        "${response.statusCode()}: ${response.body().decodeToString().lineSequence().firstOrNull { it -> it.isNotBlank() }.orEmpty()}"

    override fun render(text: String, format: UmlImageFormat): UmlRenderResult = try {
        val request = request(text, format).timeout(Duration.ofSeconds(timeoutSeconds.toLong())).build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofByteArray())
        if (response.statusCode() == 200)
            UmlRenderResult.Rendered(response.body(), format)
        else
            UmlRenderResult.Failed("$description: ${failure(response)}")
    } catch (e: HttpTimeoutException) {
        UmlRenderResult.Failed("$description: no answer within $timeoutSeconds s")
    } catch (e: Exception) {
        UmlRenderResult.Failed("$description: ${e.message ?: e.javaClass.simpleName}")
    }
}

/**
 * The renderer of a Kroki server (`https://kroki.io`, or self-hosted, e.g. Docker
 * `yuzutech/kroki`): the text is posted to `<server>/plantuml/<format>`. Kroki answers a text in
 * error with 400 and the message.
 */
class KrokiRenderer(serverUrl: String = UmlRendering.DEFAULT_KROKI_URL, timeoutSeconds: Int = UmlRendering.DEFAULT_TIMEOUT_SECONDS) :
    HttpUmlRenderer(serverUrl, timeoutSeconds) {

    override val description: String = "Kroki ($serverUrl)"

    override fun request(text: String, format: UmlImageFormat): HttpRequest.Builder =
        HttpRequest.newBuilder(URI.create("$serverUrl/plantuml/${format.extension}"))
            .header("Content-Type", "text/plain; charset=utf-8")
            .header("Accept", if (format == UmlImageFormat.SVG) "image/svg+xml" else "image/png")
            .POST(HttpRequest.BodyPublishers.ofString(text, Charsets.UTF_8))
}

/**
 * The renderer of a PlantUML server (`https://www.plantuml.com/plantuml`, or self-hosted, e.g.
 * Docker `plantuml/plantuml-server`): the text, encoded ([PlantUmlTextEncoder]), in the URL
 * `<server>/<format>/<encoded text>`. The server answers a text in error with 400, and the
 * message in the header `X-PlantUML-Diagram-Error` (and the image of the error).
 */
class PlantUmlServerRenderer(serverUrl: String = UmlRendering.DEFAULT_PLANTUML_SERVER_URL, timeoutSeconds: Int = UmlRendering.DEFAULT_TIMEOUT_SECONDS) :
    HttpUmlRenderer(serverUrl, timeoutSeconds) {

    override val description: String = "PlantUML server ($serverUrl)"

    override fun request(text: String, format: UmlImageFormat): HttpRequest.Builder =
        HttpRequest.newBuilder(URI.create("$serverUrl/${format.extension}/${PlantUmlTextEncoder.encode(text)}")).GET()

    override fun failure(response: HttpResponse<ByteArray>): String {
        val error = response.headers().firstValue("X-PlantUML-Diagram-Error").orElse(null) ?: return "${response.statusCode()}"
        val line = response.headers().firstValue("X-PlantUML-Diagram-Error-Line").orElse(null)
        return listOfNotNull(line?.let { it -> "line $it" }, error).joinToString(": ")
    }
}

/**
 * The encoding of PlantUML texts in URLs (of PlantUML servers): the UTF-8 text deflated (raw
 * deflate, no zlib header), in PlantUML's own base 64 alphabet (`0-9A-Za-z-_`, 3 bytes to 4
 * characters, the last group padded with zero bytes).
 */
object PlantUmlTextEncoder {
    private const val ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz-_"

    fun encode(text: String): String = encodeBytes(deflate(text.toByteArray(Charsets.UTF_8)))

    private fun deflate(bytes: ByteArray): ByteArray {
        val deflater = Deflater(Deflater.BEST_COMPRESSION, true)
        try {
            deflater.setInput(bytes)
            deflater.finish()
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (!deflater.finished())
                out.write(buffer, 0, deflater.deflate(buffer))
            return out.toByteArray()
        } finally {
            deflater.end()
        }
    }

    private fun encodeBytes(bytes: ByteArray): String = buildString {
        for (i in bytes.indices step 3) {
            val b1 = bytes[i].toInt() and 0xFF
            val b2 = if (i + 1 < bytes.size) bytes[i + 1].toInt() and 0xFF else 0
            val b3 = if (i + 2 < bytes.size) bytes[i + 2].toInt() and 0xFF else 0
            append(ALPHABET[b1 shr 2])
            append(ALPHABET[((b1 and 0x3) shl 4) or (b2 shr 4)])
            append(ALPHABET[((b2 and 0xF) shl 2) or (b3 shr 6)])
            append(ALPHABET[b3 and 0x3F])
        }
    }
}
