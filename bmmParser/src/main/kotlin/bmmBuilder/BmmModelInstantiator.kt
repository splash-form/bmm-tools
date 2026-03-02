package org.splashform.bmmBuilder

import bmmModel.definitions.BmmDefinitions
import bmmModel.model.BmmModel
import bmmModel.model.BmmPackage
import org.antlr.v4.kotlinruntime.CharStreams
import org.splashform.bmmParser.BmmlReader
import org.splashform.bmmParser.generated.BmmlParser
import org.splashform.util.BmmBuilderException
import org.splashform.utils.Logger
import splash.SplashDefinitions
import java.io.File

class BmmModelInstantiator(bmmModel: BmmModel) {

    private val bmmModel: BmmModel = bmmModel;

    fun modelId(): String = bmmModel.name

    private var bmmModelBuildContext: BmmModelBuildContext = BmmModelBuildContext()

    fun bmmImports(): List<BmmlParser.BmmModuleImportIdContext> = bmmModelBuildContext.bmmImports.values.toList()

    // process the import statements to include lower level classes from 'foundation' and 'representation'
    fun mergeModels (rootDir: File, modelId: String) {
        Logger.trace {"============== Process Imports for $modelId ==============="}
        bmmImports().forEach { it ->
            Logger.trace {"    Importing ${it.text} --------------"}
            val modelComponent = it.bmmModelComponent().text
            if (!SplashDefinitions.modelComponents.contains(modelComponent))
                throw BmmBuilderException("ERROR: Imported component $modelComponent is not a valid model level")
            else {
                val importPath = "$rootDir/$modelComponent/${it.namespaceId().text}"
                val importDir = File (importPath)
                if(!importDir.exists())
                    throw BmmBuilderException("ERROR: Imported component $importPath does not exist")
                else {
                    // add the root package of the component: 'foundation', etc
                    val topPkg = BmmPackage(modelComponent, "$modelComponent package")
                    if (bmmModel.hasPackagePath(topPkg.name))
                        throw BmmBuilderException("ERROR: component-level package ${topPkg.name} already in model ${modelId}")

                    bmmModel.addPackage(topPkg)

                    // iterate on the contents of a path like 'foundation/org.splashform'
                    File(importPath).listFiles()!!
                        .filter { it.isFile && it.extension == BmmDefinitions.BMM3_MODEL_FILE_EXTENSION || it.isDirectory }
                        .forEach { file -> processBmmFile(topPkg,file) }
                }
            }
        }
    }

    private var debugDepth: Int = 0

    internal fun processBmmFile (parentPkg: BmmPackage, childFile: File) {
        debugDepth++
        val indent = " ".repeat(debugDepth * 4)

        if (childFile.isDirectory) {
            Logger.trace{"    ${indent}package ${childFile.name} --------------"}

            val newChildPackage = BmmPackage(childFile.name, childFile.name)
            parentPkg.addPackage(newChildPackage)
            childFile.listFiles()
                ?.filter { it.isFile && it.extension == BmmDefinitions.BMM3_MODEL_FILE_EXTENSION || it.isDirectory }
                ?.forEach { file ->
                    processBmmFile(newChildPackage,file)
                }
        } else {
            Logger.debug{"        ${indent}class ${childFile.name} --------------"}

            val reader = BmmlReader(true, true)
            val listener = BmmClassInstantiator(bmmModelBuildContext)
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
                bmmModel.addClassDefinition(bmmClass!!, parentPkg)
            }
        }
        debugDepth--
    }


    /**
     * Phase-1 BmmModel builder
     */
    private val phase1Builder: BmmModelBuilderPhase1 = BmmModelBuilderPhase1(bmmModelBuildContext)

    fun doPhase1() {
        phase1Builder.process()
        bmmModel.classDefinitions.forEach { (clName, cl) -> cl.markIsBuilt() }
    }
}