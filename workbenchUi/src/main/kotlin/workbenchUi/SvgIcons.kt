package org.splashform.workbenchUi

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.loadSvgPainter
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.concurrent.ConcurrentHashMap

/**
 * A set of SVG icons, read from the class path resources `/<directory>/<name>.svg`. As in
 * IntelliJ, an icon may have a variant `<name>_dark.svg` for dark themes, used instead of it when
 * the theme is dark. The icons are read once, and kept.
 */
class SvgIcons(directory: String) {

    val directory: String = directory.trim('/')

    private val exists: MutableMap<String, Boolean> = ConcurrentHashMap()

    private val painters: MutableMap<Pair<String, Density>, Painter> = ConcurrentHashMap()

    /** True if there is an icon [name] (whatever the theme). */
    fun has(name: String): Boolean = resourceExists(resourcePath(name))

    /** The icon [name], in its variant for the current theme; null if there is no such icon. */
    @Composable
    fun painter(name: String): Painter? {
        val density = LocalDensity.current
        val darkPath = resourcePath("$name$DARK_SUFFIX")
        val path = when {
            isDarkTheme() && resourceExists(darkPath) -> darkPath
            resourceExists(resourcePath(name)) -> resourcePath(name)
            else -> return null
        }
        // loadSvgPainter is deprecated in favour of the Compose resources library, which would
        // turn the icon names into generated identifiers; it is kept for lookup by plain name
        @Suppress("DEPRECATION")
        return painters.getOrPut(path to density) {
            SvgIcons::class.java.getResourceAsStream(path)!!.use { it -> loadSvgPainter(it, density) }
        }
    }

    private fun resourcePath(name: String): String = "/$directory/$name.svg"

    private fun resourceExists(path: String): Boolean =
        exists.getOrPut(path) { SvgIcons::class.java.getResource(path) != null }

    companion object {
        const val DARK_SUFFIX: String = "_dark"
    }
}

/** True if the current Material theme is dark. */
@Composable
fun isDarkTheme(): Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f

/** [painter] drawn as an icon of [size] (decorative: the text next to it says what it is). */
@Composable
fun IconImage(painter: Painter, modifier: Modifier = Modifier, size: Dp = ICON_SIZE.dp) {
    Image(painter, contentDescription = null, modifier = modifier.size(size))
}

/** The generic icons of tools (from Material Symbols, Apache 2.0 licence). */
val toolIcons: SvgIcons = SvgIcons("icons/tools")

/** Size of icons in trees, tabs, tables and lists. */
const val ICON_SIZE: Int = 16

/** Size of icons of tool bar buttons. */
const val TOOL_ICON_SIZE: Int = 20
