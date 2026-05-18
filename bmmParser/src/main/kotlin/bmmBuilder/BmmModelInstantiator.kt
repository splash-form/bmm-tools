package org.splashform.bmmBuilder

import definitions.BmmDefinitions
import bmmModel.model.BmmModel
import bmmModel.model.BmmPackage
import bmmModel.model.BmmPackageMetadata
import bmmModel.model.readBmmPackageMetadata
import org.antlr.v4.kotlinruntime.CharStreams
import org.splashform.bmmParser.BmmlReader
import org.splashform.bmmParser.generated.BmmlParser
import org.splashform.util.BmmBuilderException
import org.splashform.utils.Logger
import org.splashform.utils.packagesMatchDirectories
import splash.SplashComponentType
import splash.SplashDefinitions
import java.io.File
import java.nio.file.Paths

/**
 * A model instantiator for one model. Here, 'instantiate' means to just create the
 * class objects, but not to build them. Essentially this is the first pass, needed
 * so that we have class objects so that targets of references (inheritance, typing)
 * functions.
 */
class BmmModelInstantiator(bmmModel: BmmModel) {

    private val bmmModel: BmmModel = bmmModel;

    fun modelId(): String = bmmModel.name

    private var bmmModelBuildContext: BmmModelBuildContext = BmmModelBuildContext()

    fun bmmImports(): List<BmmlParser.BmmModuleImportIdContext> = bmmModelBuildContext.bmmImports.values.toList()

    /**
     * Pprocess the import statements for this model to include lower level classes from 'foundation'
     * and 'representation'.
     */
    fun mergeImports (rootDir: File) {
        Logger.trace {"-------- Process Imports for ${bmmModel.name} --------"}
        bmmImports().forEach { it ->
            Logger.trace {"    Importing ${it.text} --------------"}

            //
            // The modelComponent() is the 'representation' part from the following statement.
            //      import org.openehr:representation ;
            //
            val modelComponent = it.bmmModelComponent().text
            if (!SplashComponentType.isModelComponent (modelComponent))
                throw BmmBuilderException("ERROR: Imported component $modelComponent is not a valid model component")
            else {
                val importPath = "$rootDir/$modelComponent/${it.namespaceId().text}"
                val importDir = File (importPath)
                if(!importDir.exists())
                    throw BmmBuilderException("ERROR: Imported component $importPath does not exist")
                else {
                    // add the root package of the component: 'representation', etc
                    val topPkg = BmmPackage(modelComponent, "$modelComponent package")
                    if (bmmModel.hasPackagePath(topPkg.name))
                        throw BmmBuilderException("ERROR: component-level package ${topPkg.name} already in model ${bmmModel.name}")

                    bmmModel.addPackage(topPkg)

                    // iterate on the contents of a path like 'representation/org.splashform'
                    File(importPath).listFiles()!!
                        .filter { it.isFile && it.extension == BmmDefinitions.BMM3_MODEL_FILE_EXTENSION || it.isDirectory }
                        .forEach { file -> parseBmmFile(modelComponent, topPkg,file) }
                }
            }
        }
    }

    fun finalise() {
        bmmModel.finalise()
    }

    private var debugDepth: Int = 0

    /**
     * We do first pass parsing here. Syntax errors will be reported, and cause the process to stop.
     * For classes that have no errors (might have warnings), a BmmClass instance will be instantiated
     * and saved. This ensures that there is a BmmClass for every class in the model, so that processing
     * of mentions of types in inheritance and feature declarations can occur.
     */
    internal fun parseBmmFile (component: String, parentPkg: BmmPackage, childFile: File) {
        debugDepth++
        val indent = " ".repeat(debugDepth * 4)

        if (childFile.isDirectory) {
            Logger.trace{"    ${indent}package ${childFile.name} --------------"}

            val newChildPackage = BmmPackage(childFile.name, childFile.name)

            // look for a file named 'package.json' in the directory, and if found, parse it and
            // create a BmmPackageMetadata object for it. We check the contents to make sure
            // all the packages are valid.
            val pkgMetadataFile = File ("${childFile.path}${File.separator}${SplashDefinitions.PACKAGE_META_FILE_NAME}")
            var pkgMetadata = BmmPackageMetadata()
            if (pkgMetadataFile.exists() && pkgMetadataFile.isFile && pkgMetadataFile.canRead()) {
                pkgMetadata = readBmmPackageMetadata(pkgMetadataFile)

                if (packagesMatchDirectories(pkgMetadata.packages, childFile))
                    newChildPackage.metadata = pkgMetadata
                else
                    throw BmmBuilderException("ERROR: package metadata file ${pkgMetadataFile.path} packages list does not match directory structure")
            }

            parentPkg.addPackage(newChildPackage)
            childFile.listFiles()
                ?.filter { it.isFile && it.extension == BmmDefinitions.BMM3_MODEL_FILE_EXTENSION || it.isDirectory }
                ?.forEach { file ->
                    parseBmmFile(component, newChildPackage,file)
                }
        } else {
            val reader = BmmlReader(true, true)
            val listener = BmmClassInstantiator(bmmModelBuildContext)

            Logger.debug {"    Phase 0 PARSE file -> ${childFile.path}"}
            reader.read(CharStreams.fromFileName(childFile.path, Charsets.UTF_8),
                "bmml", 0, listener)

            // report results
            if (reader.errors.hasErrors()) {
                Logger.error{"ERRORS: ----------------- $childFile ----------------"}
                throw BmmBuilderException(childFile.path + ": " + reader.errors.errors()[0].qualifiedMessage()) // first error only
            } else {
                if (reader.errors.hasWarnings()) {
                    Logger.warn{"WARNINGS:  ----------------- $childFile ----------------"}
                    Logger.warn{childFile.path + ": " + reader.errors.warnings()[0].qualifiedMessage()} // first error only
                }
                val bmmClass = bmmModelBuildContext.bmmClass(listener.classBaseName)
                bmmClass!!.component = component
                bmmModel.addClassDefinition(bmmClass, parentPkg)
            }
        }
        debugDepth--
    }

    /**
     * Phase-1 BmmModel builder.
     */
    private val phase1Builder: BmmModelBuilderPhase1 = BmmModelBuilderPhase1(bmmModelBuildContext)

    /**
     * Populate instantiated (but empty) classes.
     */
    fun doPhase1() {
        phase1Builder.process()
    }

}