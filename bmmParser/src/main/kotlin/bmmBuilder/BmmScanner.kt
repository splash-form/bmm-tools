package org.splashform.bmmBuilder

import bmmModel.definitions.BmmDefinitions
import bmmModel.model.BmmModel
import bmmModel.model.BmmPackage
import org.antlr.v4.kotlinruntime.CharStreams
import org.splashform.bmmParser.BmmlReader
import org.splashform.util.BmmBuilderException
import org.splashform.utils.Logger
import java.io.File

/**
 * Instantiate BMM models from a directory structure of the following form:
 *
 * <root>
 *     +--- representation
 *     |     +--- <publisher>
 *     |     |     +--- <package>  // qual_pkg_id = <publisher>.representation.<package>
 *     |     |     |     +--- <class>.bmml
 *     |     |     |     +--- <class>.bmml
 *     |     |     +--- <package>
 *     |     +--- <publisher>
 *     |           +--- etc
 *     +--- foundation
 *     |     +--- <publisher>
 *     |           +--- <package> // qual_pkg_id = <publisher>.foundation.<package>
 *     |                 +--- <class>.bmml
 *     +--- domain
 *     |     +--- <publisher>
 *     |     |     +--- <package>  // model_id = <publisher>.domain.<package>
 *     |     |     |     +--- <class>.bmml
 *     |     |     |     +--- <class>.bmml
 *     |     |     +--- <package>
 *     |     +--- <publisher>
 *     |           +--- <package>  // model_id = <publisher>.domain.<package>
 *     |                 +--- <class>.bmml
 *     +--- enterprise
 *     +--- sector
 *
 *     When scanned, the packages under the 'domain' directory are treated as root entry points
 *     of 'models'. This will create a BmmModel package structure as follows:
 *
 * domain models
 *     +--- <publisher>:<package>   // from under domain/; e.g. org.splashform:ehr
 *     |     +--- domain
 *     |     |     +--- <package>   // there will only be one package here, e.g. ehr
 *     |     |           +--- <class>.bmml
 *     |     |           +--- <class>.bmml
 *     |     |           +--- <package>
 *     |     +--- foundation (<publisher, if different>)
 *     |     |     +--- <package>
 *     |     +--- representation
 *     |           +--- etc
 *
 * This scanner performs phase 1 of BMM model generation, because BMM generation requires a
 * multi-pass strategy. In the first phase, the initial form of BmmClass objects is created so
 * that later phases can create *_TYPE objects with something to point to.
 */
class BmmScanner(bmmBuilderManager: BmmBuilderManager) {

    val bmmBuilderManager: BmmBuilderManager = bmmBuilderManager

   // var bmmModelBuilderController = BmmModelBuilderController(BmmModel("test", "test"))

    fun dirExists (dir: String) = File(dir).exists()

    /**
     * Scan a root directory for immediate children domain', 'foundation' and 'representation'
     * directories.
     */
    fun validRepository(rootDir: File): Boolean {
        require(rootDir.isDirectory) {"Root directory must be a directory: $rootDir"}

        val dirList: List<String> = rootDir.listFiles()!!
            .filter { it.isDirectory }
            .map { it.name }
        return dirList.containsAll(modelComponents)
    }

    /**
     * Scan a directory structure for BMM files. It must find the immediate children
     * 'domain', 'foundation' and 'representation' directories.
     */
    fun scan(rootDir: File) {
        require(validRepository(rootDir)) {"Root directory must contain 'domain', 'foundation' and 'representation' directories: ${rootDir.path}"}

        // look in /directory, and for each package found there, create a separate model
        val domainDir: File = File("${rootDir.path}/$DOMAIN_COMPONENT_NAME")
        val publisherDir: File = domainDir.listFiles()
            ?.filter { it.isDirectory }!!.first()

        // Create a top-level BmmModel builder for each top-level model directory under
        // domain/<publisher>/
        publisherDir.listFiles()
            ?.filter { it.isDirectory }
            ?.forEach { createBmmModelBuilder ( publisherDir,it.name) }

        // now we process the import statements to include lower level classes from 'foundation' and 'representation'
        bmmBuilderManager.bmmModelBuilders.forEach { modelId, builder ->
            Logger.trace {"============== Process Imports for $modelId ==============="}
            builder.bmmImports().forEach { it ->
                Logger.trace {"    Importing ${it.text} --------------"}
                val modelComponent = it.bmmModelComponent().text
                if (!modelComponents.contains(modelComponent))
                    throw BmmBuilderException("ERROR: Imported component $modelComponent is not a valid model level")
                else {
                    val importPath = "$rootDir/$modelComponent/${it.namespaceId().text}"
                    val importDir = File (importPath)
                    if(!importDir.exists())
                        throw BmmBuilderException("ERROR: Imported component $importPath does not exist")
                    else {
                        // add the root package of the component: 'foundation', etc
                        val topPkg = BmmPackage(modelComponent, "$modelComponent package")
                        if (builder.bmmModel.hasPackagePath(topPkg.name))
                            throw BmmBuilderException("ERROR: component-level package ${topPkg.name} already in model ${modelId}")

                        builder.bmmModel.addPackage(topPkg)

                        // iterate on the contents of a path like 'foundation/org.splashform'
                        File(importPath).listFiles()!!
                            .filter { it.isFile && it.extension == BmmDefinitions.BMM3_MODEL_FILE_EXTENSION || it.isDirectory }
                            .forEach { file -> processBmmFile(builder,topPkg,file) }
                    }
                }
            }
        }
    }

    /**
     * Create a BmmModel builder object.
     */
    private fun createBmmModelBuilder (publisherDir: File, modelId: String) {
        // create a new BmmModel object
        Logger.trace {"============== MODEL ${modelId}=============="}

        val bmmModel = BmmModel(modelId, "${publisherDir.name}-$modelId model")
        bmmBuilderManager.bmmModelAccess.addModel(bmmModel)

        // create a BmmModelBuilderController for this model
        val builder = BmmModelBuilderController(bmmModel)
        bmmBuilderManager.addModelBuilder(builder)

        // add the root package of the model: 'domain'
        val topPkg = BmmPackage(DOMAIN_COMPONENT_NAME, "$DOMAIN_COMPONENT_NAME package")
        bmmModel.addPackage(topPkg)

        // add the root package of the model, which will be something like 'care_record'
//        val rootPackage = BmmPackage(modelId, "$modelId package")
//        topPkg.addPackage(rootPackage)

        // process the top package of the model (i.e. has same name as model)
        processBmmFile(builder,topPkg,File("$publisherDir/$modelId"))
    }

    private var debugDepth: Int = 0

    private fun processBmmFile (builder: BmmModelBuilderController, parentPkg: BmmPackage, childFile: File) {
        debugDepth++
        val indent = " ".repeat(debugDepth * 4)

        if (childFile.isDirectory) {
            Logger.trace{"    ${indent}package ${childFile.name} --------------"}

            val newChildPackage = BmmPackage(childFile.name, childFile.name)
            parentPkg.addPackage(newChildPackage)
            childFile.listFiles()
                ?.filter { it.isFile && it.extension == BmmDefinitions.BMM3_MODEL_FILE_EXTENSION || it.isDirectory }
                ?.forEach { file ->
                    processBmmFile(builder,newChildPackage,file)
                }
        }
        else {
            Logger.debug{"        ${indent}class ${childFile.name} --------------"}

            val reader = BmmlReader(true, true)
            val listener = BmmClassGenerator(builder.bmmModelBuildContext)
            reader.read(CharStreams.fromFileName(childFile.path, Charsets.UTF_8),
                "bmml", 0, listener)

            // report results
            if (reader.errors.hasErrors()) {
                Logger.trace{"ERRORS: ----------------- $childFile ----------------"}
                throw BmmBuilderException(childFile.path + ": " + reader.errors.errors()[0].qualifiedMessage()) // first error only
            } else {
                if (reader.errors.hasWarnings()) {
                    Logger.trace{"WARNINGS:  ----------------- $childFile ----------------"}
                    Logger.warn{childFile.path + ": " + reader.errors.warnings()[0].qualifiedMessage()} // first error only
                }
                val bmmClass = builder.bmmModelBuildContext.bmmClass(listener.classBaseName)
                builder.bmmModel.addClassDefinition(bmmClass!!, parentPkg)
            }
        }
        debugDepth--

    }

    companion object {
        const val DOMAIN_COMPONENT_NAME = "domain"
        const val REPRESENTATION_COMPONENT_NAME = "representation"
        const val FOUNDATION_COMPONENT_NAME = "foundation"
        const val INFOSTRUCTURE_COMPONENT_NAME = "infostructure"

        val modelComponents: List<String> = listOf(
            DOMAIN_COMPONENT_NAME,
            REPRESENTATION_COMPONENT_NAME,
            FOUNDATION_COMPONENT_NAME,
            INFOSTRUCTURE_COMPONENT_NAME
        )
    }
}