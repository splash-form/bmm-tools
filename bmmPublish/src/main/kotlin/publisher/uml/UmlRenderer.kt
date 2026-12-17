package org.splashform.publisher.uml

/** The result of the rendering of a PlantUML text: the image, or why there is none. */
sealed interface UmlRenderResult {
    /** The image, in [format]. */
    class Rendered(val image: ByteArray, val format: UmlImageFormat) : UmlRenderResult

    /** No image: the [message] says why (a syntax error of the text, a server unreachable, ...). */
    data class Failed(val message: String) : UmlRenderResult
}

/**
 * A renderer of PlantUML texts (documents, `@startuml` ... `@enduml`) to images. Failures are
 * results ([UmlRenderResult.Failed]), not exceptions.
 */
interface UmlRenderer {
    /** What the renderer is and where texts are sent, for the user, e.g. `Kroki (https://kroki.io)`. */
    val description: String

    fun render(text: String, format: UmlImageFormat = UmlImageFormat.SVG): UmlRenderResult

    companion object {
        /** The renderer of the [rendering] settings; null if none ([UmlRendererKind.NONE]). */
        fun of(rendering: UmlRendering): UmlRenderer? = when (rendering.renderer) {
            UmlRendererKind.LOCAL -> LocalUmlRenderer()
            UmlRendererKind.KROKI -> KrokiRenderer(rendering.effectiveServerUrl, rendering.timeoutSeconds)
            UmlRendererKind.PLANTUML_SERVER -> PlantUmlServerRenderer(rendering.effectiveServerUrl, rendering.timeoutSeconds)
            UmlRendererKind.NONE -> null
        }
    }
}
