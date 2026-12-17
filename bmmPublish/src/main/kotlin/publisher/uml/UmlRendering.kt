package org.splashform.publisher.uml

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import org.splashform.grammarUtils.Logger
import org.splashform.grammarUtils.config.SplashConfig

/** The kinds of renderers of PlantUML texts, by their names in the config file ([configName]). */
enum class UmlRendererKind(val configName: String) {
    /** PlantUML in the tools, with its built-in layout (Smetana): no Graphviz, no server, no data sent. */
    LOCAL("local"),
    /** A Kroki server (`https://kroki.io`, or self-hosted). */
    KROKI("kroki"),
    /** A PlantUML server (`https://www.plantuml.com/plantuml`, or self-hosted). */
    PLANTUML_SERVER("plantuml_server"),
    /** No rendering: the texts only. */
    NONE("none");

    companion object {
        /** The kind named [name] in the config file (case ignored); null if none. */
        fun named(name: String): UmlRendererKind? = entries.firstOrNull { it.configName.equals(name.trim(), ignoreCase = true) }
    }
}

/** The formats of the images rendered, by their names in the config file, also their file extensions ([extension]). */
enum class UmlImageFormat(val extension: String) {
    SVG("svg"),
    PNG("png");

    companion object {
        fun named(name: String): UmlImageFormat? = entries.firstOrNull { it.extension.equals(name.trim(), ignoreCase = true) }
    }
}

/**
 * The settings of the rendering of the UML diagrams: the member [SplashConfig.UML_RENDERING] of the
 * config file. [serverUrl] empty is the default URL of the [renderer]'s kind ([effectiveServerUrl]).
 */
data class UmlRendering(
    val renderer: UmlRendererKind = UmlRendererKind.LOCAL,
    val serverUrl: String = "",
    val format: UmlImageFormat = UmlImageFormat.SVG,
    val timeoutSeconds: Int = DEFAULT_TIMEOUT_SECONDS,
) {
    /** The base URL of the server, without a final `/`: [serverUrl], else the default of the [renderer]'s kind; empty for a local renderer or none. */
    val effectiveServerUrl: String
        get() = serverUrl.trim().trimEnd('/').ifEmpty {
            when (renderer) {
                UmlRendererKind.KROKI -> DEFAULT_KROKI_URL
                UmlRendererKind.PLANTUML_SERVER -> DEFAULT_PLANTUML_SERVER_URL
                else -> ""
            }
        }

    companion object {
        const val DEFAULT_KROKI_URL: String = "https://kroki.io"
        const val DEFAULT_PLANTUML_SERVER_URL: String = "https://www.plantuml.com/plantuml"
        const val DEFAULT_TIMEOUT_SECONDS: Int = 20

        /**
         * The settings of the config file whose root is [root] (its member [SplashConfig.UML_RENDERING]);
         * the defaults for those not set, or not valid (with a warning).
         */
        fun fromConfig(root: JsonObject): UmlRendering {
            val member = root[SplashConfig.UML_RENDERING] as? JsonObject ?: return UmlRendering()
            fun string(key: String): String? = (member[key] as? JsonPrimitive)?.contentOrNull
            fun invalid(key: String, value: String) =
                Logger.warn { "Config file: ${SplashConfig.UML_RENDERING}.$key: '$value' is not valid; the default is used" }

            val renderer = string(SplashConfig.UmlRendering.RENDERER)?.let { it -> UmlRendererKind.named(it) ?: null.also { _ -> invalid(SplashConfig.UmlRendering.RENDERER, it) } }
            val format = string(SplashConfig.UmlRendering.FORMAT)?.let { it -> UmlImageFormat.named(it) ?: null.also { _ -> invalid(SplashConfig.UmlRendering.FORMAT, it) } }
            val timeout = (member[SplashConfig.UmlRendering.TIMEOUT_SECONDS] as? JsonPrimitive)?.let { it ->
                it.intOrNull?.takeIf { it -> it > 0 } ?: null.also { _ -> invalid(SplashConfig.UmlRendering.TIMEOUT_SECONDS, it.content) }
            }
            return UmlRendering(
                renderer = renderer ?: UmlRendererKind.LOCAL,
                serverUrl = string(SplashConfig.UmlRendering.SERVER_URL).orEmpty(),
                format = format ?: UmlImageFormat.SVG,
                timeoutSeconds = timeout ?: DEFAULT_TIMEOUT_SECONDS,
            )
        }
    }
}
