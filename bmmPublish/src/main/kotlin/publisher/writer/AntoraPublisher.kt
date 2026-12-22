package org.splashform.publisher.writer

import org.splashform.bmmModel.definitions.BmmDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.visitor.BmmClassIterator
import org.splashform.grammarUtils.Logger
import org.splashform.publisher.adoc.AdocLinks
import org.splashform.publisher.adoc.AdocPackageNavWriter
import org.splashform.publisher.adoc.KnowledgeSiteWriter
import org.splashform.publisher.adoc.TerminologySiteWriter
import org.splashform.publisher.adoc.AdocTabbedClassTemplate
import org.splashform.publisher.adoc.BmmClassWriterAdoc
import org.splashform.publisher.bmml.BmmClassWriterBmml
import org.splashform.publisher.plantuml.UmlDiagPackageWriter
import org.splashform.publisher.uml.UmlRenderer
import org.splashform.bmmRepository.BmmRepository
import org.splashform.terminology.TerminologyRepository
import org.splashform.terminology.UnitsRepository
import org.splashform.terminology.TerminologyEnv
import java.io.File
import java.nio.file.Files
import kotlin.io.path.Path
import kotlin.io.path.deleteIfExists
import kotlin.io.path.isRegularFile
import kotlin.io.path.name

object AntoraPublisher {

    var absTargGenDir: String = ""
    var absTargSiteDir: String = ""

    val navPackageWriter: AdocPackageNavWriter = AdocPackageNavWriter()

    /**
     * Publish [bmmModels] (keyed by model id) as an Antora site, per the [BmmPublisherSettings]:
     * the models of [repository], whose UML diagrams (its directory `uml`) are those of the site,
     * if up to date (else rendered as in [UmlDiagPackageWriter]).
     */
    fun publishBmmModels(bmmModels: Map<String, BmmModel>, repository: BmmRepository? = null) {

        // this is the location for generated class and UML files, which for an Antora
        // site, go under /modules/ROOT/examples; in our case, we add /bmm to the end,
        // since /ROOT/examples can contain anything
        absTargGenDir = "${BmmPublisherSettings.output}${AntoraDefinitions.antoraRelativeGenDir}"
        val absTargetGenDirFile = File(absTargGenDir)
        if (!absTargetGenDirFile.exists() || !absTargetGenDirFile.isDirectory) {
            absTargetGenDirFile.mkdirs()
        }

        // this is the location for the Antora site itself, which is under /modules
        // This publisher generates default site files.
        absTargSiteDir = "${BmmPublisherSettings.output}${AntoraDefinitions.antoraRelativeSiteDir}"
        val targetSiteRootPath = Path(BmmPublisherSettings.output)

        // create a site relative doc root path like /splash-doc/latest
        BmmPublisherSettings.relDocRoot = "${File.separator}${targetSiteRootPath.name}"


        // Wipe out current contents of publishing area under ROOT/examples, and of the images
        // generated, under ROOT/images/bmm
        File(absTargGenDir).listFiles()?.forEach { child ->
            child.deleteRecursively()
        }
        File("${BmmPublisherSettings.output}${AntoraDefinitions.antoraRelativeImagesDir}").deleteRecursively()

        // Wipe out previously generated navigation files (xxx-gen.adoc) under modules/xxx
        bmmModels.forEach { (name, model) ->
            model.packages.forEach { (pkgName, componentPkg) ->
                val componentPkgName = pkgName.lowercase()
                val targComponentDir = File("$absTargSiteDir${File.separator}${componentPkgName}")
                if (targComponentDir.exists())
                    Files.walk(targComponentDir.toPath()).use { paths ->
                        paths
                            .filter { it.isRegularFile() && genFilePattern.matches(it.toString()) }
                            .forEach { it.deleteIfExists() }
                    }
            }
        }

        // the terminology and knowledge resources (if any), to which the class pages link
        val terminologySite = resourceDir(BmmPublisherSettings.terminology, "terminology")?.let { it -> TerminologySiteWriter(TerminologyRepository(it)) }
        val knowledgeSite = resourceDir(BmmPublisherSettings.knowledge, "knowledge")?.let { it -> KnowledgeSiteWriter(UnitsRepository(File(it, TerminologyEnv.UNITS_DIR))) }
        AdocLinks.configure(bmmModels.values, terminologySite)

        // publish bmml native format
        if (BmmPublisherSettings.bmmlGen)
            publishClasses(bmmModels,
                BmmClassWriterBmml(), absTargGenDir, BmmDefinitions.BMM4_MODEL_FILE_EXTENSION, false)

        // publish adoc format
        publishClasses(bmmModels, BmmClassWriterAdoc(), absTargGenDir, BmmDefinitions.ADOC_MODEL_FILE_EXTENSION, true)
        warnOfValueSetsNotLinked()

        // publish adoc format diagrams
        publishDiagrams(bmmModels, repository, absTargGenDir, BmmDefinitions.ADOC_MODEL_FILE_EXTENSION)

        // publish navigation files
        if (BmmPublisherSettings.navGen)
            publishNavigation(bmmModels)

        // publish the terminology and knowledge resources
        terminologySite?.let { it -> publishResourceSite(TerminologySiteWriter.MODULE, it.files(BmmPublisherSettings.navGen)) }
        knowledgeSite?.let { it -> publishResourceSite(KnowledgeSiteWriter.MODULE, it.files(BmmPublisherSettings.navGen)) }
    }

    /**
     * Warn if the class pages have value-set constraints (`«iana.media_types»`) not linked to
     * their terminology pages because no terminology repository is set for the site.
     */
    private fun warnOfValueSetsNotLinked() {
        val notLinked = AdocLinks.valueSetsNotLinked
        if (notLinked.isNotEmpty())
            Logger.warn { valueSetsNotLinkedMessage(notLinked) }
    }

    /** The number of value sets named in [valueSetsNotLinkedMessage]. */
    private const val VALUE_SETS_NAMED: Int = 5

    /** The warning that the value-set constraints [notLinked] are not linked to their pages, no terminology repository being set. */
    fun valueSetsNotLinkedMessage(notLinked: Set<String>): String {
        val named = notLinked.take(VALUE_SETS_NAMED).joinToString { it -> "«$it»" } + if (notLinked.size > VALUE_SETS_NAMED) ", ..." else ""
        return "The class pages name ${notLinked.size} value sets or code sets ($named), not linked to their pages: " +
            "no terminology repository is set (the terminology directory of the publishing profile, or --terminology)"
    }

    /** The directory [path] of the [kind] resources to publish; null if none ([path] empty), or not a directory (an error). */
    private fun resourceDir(path: String, kind: String): File? {
        val dir = File(path.trim())
        return when {
            path.isBlank() -> null
            !dir.isDirectory -> {
                Logger.error { "The $kind repository $path is not a directory: not published" }
                null
            }
            else -> dir
        }
    }

    /**
     * Write the pages of the module [module] of resources ([files], by path from the root of the
     * site), replacing those generated before: its `-gen` pages and navigation file, and its
     * directory of `ROOT/examples`.
     */
    private fun publishResourceSite(module: String, files: Map<String, String>) {
        val root = File(BmmPublisherSettings.output)
        File(root, "modules/ROOT/examples/$module").deleteRecursively()
        File(root, "modules/$module").walkTopDown()
            .filter { it -> it.isFile && genFilePattern.matches(it.name) }
            .forEach { it -> it.delete() }
        files.forEach { (path, text) ->
            val file = File(root, path)
            file.parentFile.mkdirs()
            file.writeText(text)
        }
        Logger.trace { "Published the $module module: ${files.size} files" }
    }

    fun publishClasses(bmmModels: Map<String, BmmModel>, bmmVisitor: BmmClassWriter, absTargDir: String, fileExt: String, includeViews: Boolean) {
        bmmModels.forEach { (name, model) ->
            Logger.Companion.trace {"============== Generating BmmModel $name ${fileExt} classes ==============="}
            model.classDefinitions.forEach { (name, cl) ->
                // Write source class (differential) to Class.adoc
                bmmVisitor.propertiesView = false
                bmmVisitor.flatView = false
                publishView(bmmVisitor, cl, "$absTargDir${File.separator}${cl.classRelFilePath(fileExt)}")

                if (includeViews) {
                    // Write flat class to Class-flat.adoc
                    bmmVisitor.propertiesView = false
                    bmmVisitor.flatView = true
                    publishView(
                        bmmVisitor,
                        cl.asFlat(false),
                        "$absTargDir${File.separator}${cl.classRelFilePathFlat(fileExt)}"
                    )

                    // Write properties-only projection to Class-properties.adoc
                    bmmVisitor.propertiesView = true
                    bmmVisitor.flatView = false
                    publishView(
                        bmmVisitor,
                        cl.asProperties(),
                        "$absTargDir${File.separator}${cl.classRelFilePathCustom("properties", fileExt)}"
                    )

                    // Write properties-only flat projection to Class-properties-flat.adoc
                    bmmVisitor.propertiesView = true
                    bmmVisitor.flatView = true
                    publishView(
                        bmmVisitor,
                        cl.asFlatProperties(),
                        "$absTargDir${File.separator}${cl.classRelFilePathCustom("properties-flat", fileExt)}"
                    )

                    // ---- tabbed block containing both FIXME: Adoc specific for now ----
                    val sectionClassTargFile =
                        File("$absTargDir${File.separator}${cl.classRelFilePathCustom("section", fileExt)}")
                    sectionClassTargFile.parentFile.mkdirs()
                    sectionClassTargFile.writeText(
                        AdocTabbedClassTemplate.makeClassSectionTabbed(
                            cl.metaTypeName,
                            name,
                            BmmPublisherSettings.bmmlGen
                        )
                    )
                }
            }
        }
    }

    /**
     * Publish the UML diagrams of the packages of [bmmModels] (see [UmlDiagPackageWriter]): the
     * AsciiDoc files to include in [absTargDir], their images in the images of the site.
     */
    fun publishDiagrams (bmmModels: Map<String, BmmModel>, repository: BmmRepository?, absTargDir: String, fileExt: String) {
        val writer = UmlDiagPackageWriter(repository, UmlRenderer.of(BmmPublisherSettings.umlRendering))
        writer.publishDiagrams(bmmModels.values, absTargDir, "${BmmPublisherSettings.output}${AntoraDefinitions.antoraRelativeImagesDir}", fileExt)
        Logger.trace { "UML diagrams published: ${writer.images} images (${writer.rendered} rendered for the site), ${writer.blocks} [plantuml] blocks" }
        if (writer.blocks > 0)
            Logger.warn { "UML diagrams: ${writer.blocks} published as [plantuml] blocks, which need a diagram extension to build the site" }
    }

    private fun publishView(bmmlVisitor: BmmClassWriter, cl: BmmClass, filePath: String) {
        val classIt = BmmClassIterator(bmmlVisitor)
        classIt.iterate(cl)

        val classTargFile = File(filePath)
        classTargFile.parentFile.mkdirs()
        classTargFile.writeText(bmmlVisitor.textDoc)
    }

    private fun publishNavigation(bmmModels: Map<String, BmmModel>) {
        bmmModels.forEach { (name, model) ->
            Logger.Companion.trace { "============== Generating BmmModel ${name} navigation files ===============" }
            model.packages.forEach { (pkgName, componentPkg) ->

                val componentPkgName = pkgName.lowercase()
                val displayComponentName = componentPkgName.replaceFirstChar { it.uppercase() }

                // Publish a component level part of the RM, e.g. 'domain', 'foundation', 'representation' etc.
                Logger.Companion.trace { "   ---- Generating Nav pages for component $displayComponentName ----" }
                componentPkg.packages.forEach { (specPkgName, specPkg) ->
                    navPackageWriter.buildSpecification(componentPkgName, specPkg)
                    writeSpecFile(navPackageWriter.specDoc, componentPkgName, specPkgName)
                }

                // now create nav.adoc file in the component directory
                val componentNavFileSb = StringBuilder()
                componentNavFileSb.append(".$displayComponentName\n")
                File("$absTargSiteDir${File.separator}$componentPkgName${File.separator}pages").listFiles()
                    ?.filter { it.isFile && genFilePattern.matches(it.name) }
                    ?.forEach { file ->
                        componentNavFileSb.append("* xref:${componentPkgName}:${file.name}[]")
                        componentNavFileSb.append("\n")
                    }
                val componentNavFile =
                    File("$absTargSiteDir${File.separator}${componentPkgName}${File.separator}nav${AntoraDefinitions.generatedFileModifier}.adoc")
                componentNavFile.parentFile.mkdirs()
                componentNavFile.writeText(componentNavFileSb.toString())
            }
        }

    }

    //
    // location will be something like '/modules/<component>/pages/index-<components>.adoc'
    //
    private fun writeSpecFile(specDocSb: String, component: String, specPkg: String) {
        val path = "$absTargSiteDir${File.separator}${component}${File.separator}pages${File.separator}${specPkg}${AntoraDefinitions.generatedFileModifier}.adoc"
        Logger.Companion.trace { "   -- Writing $path --" }

        val specTargFile = File(path)
        specTargFile.parentFile.mkdirs()
        specTargFile.writeText(specDocSb)
    }

    // filename pattern that will match all xxx-gen.adoc files
    val genFilePattern = Regex(""".+${AntoraDefinitions.generatedFileModifier}\.adoc""")

}