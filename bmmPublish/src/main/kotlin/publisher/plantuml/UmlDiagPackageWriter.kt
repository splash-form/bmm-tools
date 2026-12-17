package org.splashform.publisher.plantuml

import java.io.File
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.metaModel.model.BmmPackage
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.Logger
import org.splashform.publisher.uml.UmlDiagram
import org.splashform.publisher.uml.UmlDiagramKind
import org.splashform.publisher.uml.UmlRenderResult
import org.splashform.publisher.uml.UmlRenderer
import org.splashform.publisher.uml.UmlRepositoryUpdater
import org.splashform.publisher.writer.AntoraDefinitions
import org.splashform.publisher.writer.BmmPublisherSettings

/**
 * Writer of the UML diagrams of the packages of BMM models for an Antora site: for each package
 * with classes, `<package path>/<name>-package-uml.adoc` (its class diagram), and for each package
 * with packages below, `<name>-package-deps-uml.adoc` (its package dependency diagram), under the
 * directory of the generated files (`ROOT/examples/bmm`), to be included in the pages.
 *
 * Each holds the image of its diagram (`image::`, interactive, so that its classes link to their
 * pages), copied into the images of the site (`ROOT/images/bmm/<package path>/`, with its text,
 * `.puml`, beside it), the neutral links of its classes (`bmm:<package path>/<class>`) rewritten
 * to the site's ([siteLinks]). The image is that of the repository ([repository]'s `uml`
 * directory, see [UmlRepositoryUpdater]) if it is up to date (rendered from the text of the
 * diagram as generated now, or from its `.puml` if the user's, edited by hand), else rendered by
 * [renderer] (the repository left as it is); with neither, the text of the diagram is written in
 * a `[plantuml]` block instead, rendered when the site is built (with a warning).
 */
class UmlDiagPackageWriter(private val repository: BmmRepository?, private val renderer: UmlRenderer?) {

    /** What was written: diagrams as images, of which rendered here; and as `[plantuml]` blocks. */
    var images: Int = 0
        private set
    var rendered: Int = 0
        private set
    var blocks: Int = 0
        private set

    /**
     * Write the diagrams of the packages of [models] (each package once) to [absGenDir] (the
     * AsciiDoc files) and [absImagesDir] (the images and texts).
     */
    fun publishDiagrams(models: Collection<BmmModel>, absGenDir: String, absImagesDir: String, fileExt: String) {
        val diagrams: Map<Pair<String, UmlDiagramKind>, UmlDiagram> = repository?.let { it ->
            UmlRepositoryUpdater(File(it.absSrcRepoDir, UmlRepositoryUpdater.UML_DIR_NAME), it.absBmmSrcDir, null)
                .diagrams(models).associateBy { diagram -> diagram.packagePath to diagram.kind }
        } ?: emptyMap()
        val done = mutableSetOf<String>()
        models.sortedBy { it -> it.modelId }.forEach { model ->
            model.doRecursivePackages { pkg ->
                if (done.add(pkg.path)) {
                    if (!pkg.isEmpty)
                        publish(pkg, UmlDiagramKind.CLASS, diagrams[pkg.path to UmlDiagramKind.CLASS], absGenDir, absImagesDir, fileExt) {
                            UmlRepositoryUpdater.MARKER + "\n" + PlantUmlPackageDiagram { it -> UmlRepositoryUpdater.classLink(it) }.document(pkg)
                        }
                    if (PlantUmlDependencyDiagram.hasDiagram(pkg))
                        publish(pkg, UmlDiagramKind.DEPS, diagrams[pkg.path to UmlDiagramKind.DEPS], absGenDir, absImagesDir, fileExt) {
                            UmlRepositoryUpdater.MARKER + "\n" + PlantUmlDependencyDiagram().document(model, pkg)
                        }
                }
            }
        }
    }

    private fun publish(pkg: BmmPackage, kind: UmlDiagramKind, diagram: UmlDiagram?, absGenDir: String, absImagesDir: String, fileExt: String, document: () -> String) {
        // the text: the user's, if they have taken the file over; else as generated now
        val puml = diagram?.file
        val text = when {
            puml != null && puml.isFile && !UmlRepositoryUpdater.isOwned(puml) -> UmlRepositoryUpdater.normalised(puml.readText())
            diagram != null -> diagram.text
            else -> document()
        }
        val title = "${pkg.name} ${if (kind == UmlDiagramKind.CLASS) "Package" else "Package Dependencies"}"
        val variant = if (kind == UmlDiagramKind.CLASS) "uml" else "deps-uml"
        val adocFile = File(absGenDir, pkg.relFilePath(variant, fileExt))
        adocFile.parentFile.mkdirs()

        val svg = svgOf(puml, text, pkg, kind)
        if (svg != null) {
            val imagePath = pkg.relFilePath(variant, "svg")
            File(absImagesDir, imagePath).apply { parentFile.mkdirs() }.writeText(siteLinks(svg))
            File(absImagesDir, pkg.relFilePath(variant, UmlRepositoryUpdater.PUML_EXTENSION)).writeText(text)
            adocFile.writeText(UmlDiagTemplate().makeImage(title, AntoraDefinitions.bmmImageId(imagePath.replace(File.separatorChar, '/'))))
            images++
        } else {
            adocFile.writeText(UmlDiagTemplate().makeClassDiag(title, siteLinks(blockText(text))))
            blocks++
        }
    }

    /** The SVG of the diagram of [pkg] whose text is [text]: the repository's, if up to date, else rendered by the [renderer]; null if none. */
    private fun svgOf(puml: File?, text: String, pkg: BmmPackage, kind: UmlDiagramKind): String? {
        val repoSvg = puml?.let { it -> UmlRepositoryUpdater.imageOf(it) }
        if (repoSvg != null && UmlRepositoryUpdater.recordedHash(repoSvg) == UmlRepositoryUpdater.sha256(text))
            return repoSvg.readText()
        val what = "the ${kind.infix} diagram of ${pkg.path}"
        val renderer = renderer ?: run {
            Logger.warn { "UML: $what has no image up to date in the repository, and there is no renderer: published as a [plantuml] block" }
            return null
        }
        return when (val result = renderer.render(text)) {
            is UmlRenderResult.Rendered -> {
                rendered++
                Logger.trace { "UML: $what rendered for the site (not up to date in the repository: see --uml-update)" }
                result.image.decodeToString()
            }
            is UmlRenderResult.Failed -> {
                Logger.warn { "UML: $what not rendered (${result.message}): published as a [plantuml] block" }
                null
            }
        }
    }

    companion object {
        private val NEUTRAL_TITLE = Regex("""((?:xlink:)?title=")bmm:[^"/]+/([^"]+)(")""")
        private val NEUTRAL_LINK = Regex("""bmm:([\w.\-]+)/(\w+)""")

        /**
         * [text] (an SVG, or a PlantUML text) with the neutral links of classes (`bmm:<package
         * path>/<class>`) as those of the site, and their titles (in an SVG) as the class names.
         */
        fun siteLinks(text: String): String =
            NEUTRAL_LINK.replace(NEUTRAL_TITLE.replace(text) { it -> it.groupValues[1] + it.groupValues[2] + it.groupValues[3] }) { it ->
                AntoraDefinitions.htmlLinkForClass(it.groupValues[1], it.groupValues[2], BmmPublisherSettings.relDocRoot)
            }

        /** The lines of the PlantUML document [text] between `@startuml` and `@enduml`, without the updater's marker. */
        fun blockText(text: String): String =
            text.lines().filter { it -> it != UmlRepositoryUpdater.MARKER && !it.startsWith("@startuml") && !it.startsWith("@enduml") }
                .joinToString("\n").trimEnd() + "\n"
    }
}
