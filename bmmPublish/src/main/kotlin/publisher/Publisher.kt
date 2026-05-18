package publisher

import AppConfig
import adoc.AdocPackageNavWriter
import adoc.AdocTabbedClassTemplate
import adoc.BmmClassWriterAdoc
import definitions.BmmDefinitions
import bmmModel.metaClass.BmmClass
import bmmModel.model.BmmModelAccess
import bmmModel.visitor.BmmClassIterator
import bmml.BmmClassWriterBmml
import org.splashform.bmmBuilder.BmmBuilderManager
import org.splashform.utils.Logger
import plantuml.UmlDiagClassWriterPlantuml
import plantuml.UmlDiagPackageWriter
import splash.SplashPublishDefinitions
import java.io.File
import java.nio.file.Files
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.io.path.deleteIfExists
import kotlin.io.path.isRegularFile
import kotlin.text.replaceFirstChar

class Publisher (absSrcDir:String, absTargGenDir: String, absTargSiteDir: String) {

    val absSrcDir: String = absSrcDir
    val absTargGenDir: String = absTargGenDir
    val absTargSiteDir: String = absTargSiteDir

    val umlPackageWriter: UmlDiagPackageWriter = UmlDiagPackageWriter()

    val navPackageWriter: AdocPackageNavWriter = AdocPackageNavWriter()

    var bmmModelAccess = BmmModelAccess()

    fun readBmmLibrary() {
        val bmmBuilderManager = BmmBuilderManager()
        val rootDir = File(absSrcDir)

        if (bmmBuilderManager.scanner.validRepository(rootDir)) {
            // ----------- scan the class files in -------------
            bmmBuilderManager.scanner.scanAndMerge(rootDir)

            // ----------- build the classes -------------
            bmmBuilderManager.buildModels()
            bmmModelAccess = bmmBuilderManager.bmmModelAccess
        } else
            throw IllegalArgumentException ("Invalid Bmm Library")
    }

    fun publishBmmModels() {
        // Wipe out current contents of publishing area under ROOT/examples
        File(absTargGenDir).listFiles()?.forEach { child ->
            child.deleteRecursively()
        }

        // Wipe out previously generated navigation files (xxx-gen.adoc) under modules/xxx
        bmmModelAccess.bmmModels.forEach { (name, model) ->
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

        // publish bmml native format
        if (AppConfig.bmmlGen)
            publishClasses(BmmClassWriterBmml(), absTargGenDir, BmmDefinitions.BMM3_MODEL_FILE_EXTENSION, false)

        // publish adoc format
        publishClasses(BmmClassWriterAdoc(), absTargGenDir, BmmDefinitions.ADOC_MODEL_FILE_EXTENSION, true)

        // publish adoc format diagrams
        publishDiagrams(UmlDiagClassWriterPlantuml(), absTargGenDir, BmmDefinitions.ADOC_MODEL_FILE_EXTENSION)

        // publish navigation files
        if (AppConfig.navGen)
            publishNavigation()
    }

    fun publishClasses(bmmVisitor: BmmClassWriter, absTargDir: String, fileExt: String, includeViews: Boolean) {
        bmmModelAccess.bmmModels.forEach { (name, model) ->
            Logger.trace {"============== Generating BmmModel $name classes ==============="}
            model.classDefinitions.forEach { (name, cl) ->
                // Write source class (differential) to Class.adoc
                bmmVisitor.terseView = false
                publishView(bmmVisitor, cl, "$absTargDir${File.separator}${cl.classRelFilePath(fileExt)}")

                if (includeViews) {
                    // Write flat class to Class-flat.adoc
                    bmmVisitor.terseView = false
                    publishView(
                        bmmVisitor,
                        cl.asFlat(),
                        "$absTargDir${File.separator}${cl.classRelFilePathFlat(fileExt)}"
                    )

                    // Write properties-only projection to Class-properties.adoc
                    bmmVisitor.terseView = true
                    publishView(
                        bmmVisitor,
                        cl.asProperties(),
                        "$absTargDir${File.separator}${cl.classRelFilePathCustom("properties", fileExt)}"
                    )

                    // Write properties-only flat projection to Class-properties-flat.adoc
                    bmmVisitor.terseView = true
                    publishView(
                        bmmVisitor,
                        cl.asFlatProperties(),
                        "$absTargDir${File.separator}${cl.classRelFilePathCustom("properties-flat", fileExt)}"
                    )

                    // ---- tabbed block containing both FIXME: Adoc specific for now ----
                    val sectionClassTargFile =
                        File("$absTargDir${File.separator}${cl.classRelFilePathCustom("section", fileExt)}")
                    sectionClassTargFile.parentFile.mkdirs()
                    val tabTpl = AdocTabbedClassTemplate()
                    sectionClassTargFile.writeText(
                        tabTpl.makeClassSectionTabbed(
                            cl.metaTypeName,
                            name,
                            AppConfig.bmmlGen
                        )
                    )
                }
            }
        }
    }

    fun publishDiagrams (bmmVisitor: BmmClassWriter, absTargDir: String, fileExt: String) {
        bmmModelAccess.bmmModels.forEach { (name, model) ->
            Logger.trace { "============== Generating BmmModel ${name} diagrams ===============" }
            model.doRecursivePackages { pkg ->
                if (!pkg.isEmpty)
                    umlPackageWriter.publishPackageDiagram(pkg, bmmVisitor, absTargDir, fileExt)
            }
        }
    }

    private fun publishView(bmmlVisitor: BmmClassWriter, cl: BmmClass, filePath: String) {
        val classIt = BmmClassIterator(bmmlVisitor)
        classIt.iterate(cl)

        val classTargFile = File (filePath)
        classTargFile.parentFile.mkdirs()
        classTargFile.writeText(bmmlVisitor.textDoc)
    }

    private fun publishNavigation() {
        bmmModelAccess.bmmModels.forEach { (name, model) ->
            Logger.trace { "============== Generating BmmModel ${name} navigation files ===============" }
            model.packages.forEach { (pkgName, componentPkg) ->

                val componentPkgName = pkgName.lowercase()
                val displayComponentName = componentPkgName.replaceFirstChar { it.uppercase() }

                //
                // Publish a component level part of the RM, e.g. 'domain', 'foundation', 'representation' etc.
                //
                Logger.trace { "   ---- Generating Nav pages for component $displayComponentName ----" }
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
                val componentNavFile = File("$absTargSiteDir${File.separator}${componentPkgName}${File.separator}nav${SplashPublishDefinitions.generatedFileModifier}.adoc")
                componentNavFile.parentFile.mkdirs()
                componentNavFile.writeText(componentNavFileSb.toString())
            }
        }

    }

    //
    // location will be something like '/modules/<component>/pages/index-<components>.adoc'
    //
    private fun writeSpecFile(specDocSb: String, component: String, specPkg: String) {
        val path = "$absTargSiteDir${File.separator}${component}${File.separator}pages${File.separator}${specPkg}${SplashPublishDefinitions.generatedFileModifier}.adoc"
        Logger.trace { "   -- Writing $path --" }

        val specTargFile = File (path)
        specTargFile.parentFile.mkdirs()
        specTargFile.writeText(specDocSb)
    }

    companion object {
        val genFilePattern = Regex(""".+${SplashPublishDefinitions.generatedFileModifier}\.adoc""")
    }
}