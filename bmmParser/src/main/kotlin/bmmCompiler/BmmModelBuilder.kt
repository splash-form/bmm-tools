package org.splashform.bmmCompiler

import org.splashform.bmmParser.generated.BmmlParser
import org.splashform.bmmModel.definitions.BmmDefinitions
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.metaModel.model.BmmPackage
import org.splashform.bmmModel.metaModel.model.BmmPackageMetadata
import org.splashform.bmmModel.metaModel.model.readBmmPackageMetadata
import org.antlr.v4.kotlinruntime.CharStreams
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmSimpleClass
import org.splashform.bmmModel.metaModel.metaClass.BmmSourceArtifact
import org.splashform.bmmParser.BmmlReader
import org.splashform.grammarUtils.LogLevel
import org.splashform.util.BmmBuilderException
import org.splashform.grammarUtils.Logger
import org.splashform.grammarUtils.logger.CompileStatusReporter
import org.splashform.grammarUtils.logger.CompilerOptions
import org.splashform.grammarUtils.shortPath
import org.splashform.splash.SplashComponentType
import org.splashform.splash.SplashDefinitions
import java.io.File

/**
 * A model builder for one model. It performs phase 0 (instantiation of model entities) and then phase 1
 * (population of model entities).
 *
 * [srcRootDir] is the root of the BMML source file tree; needed to process import paths
 * [publisherModelDir] is a directory 2 levels down, such as domain-healthcare/org.splashform, languages/org.openehr,
 *      and is where we will look for BMML package structure and files
 * [topLevelModelDirName] is the domain-healthcare or languages part. If it follows the pattern domain-xxx,
 *      we strip off the "domain-" part here, which is only used to make the file system layout more comprehensible.
 * [logger] is where the errors and warnings of the model go, those of [reportingLevel].
 */
class BmmModelBuilder(
    srcRootDir: File,
    publisherModelDir: File,
    topLevelModelDirName: String,
    modelRelease: String,
    logger: Logger = Logger,
    reportingLevel: LogLevel = CompilerOptions.reportingLevel
) {

    val srcRootDir: File = srcRootDir
    val publisherModelDir: File = publisherModelDir

    // first version strips 'domain-' from the top-level model directory name, e.g. 'domain-healthcare' -> 'healthcare'
    // val modelName: String = SplashComponentType.logicalModelName(topLevelModelDirName)
    val modelName: String = topLevelModelDirName

    var bmmModel: BmmModel = BmmModel(publisherModelDir.name, modelName, modelRelease, "");
    val modelId: String = bmmModel.modelId

    val errorReporter: CompileStatusReporter = CompileStatusReporter(modelId)

    private val logger: Logger = logger

    private val reportingLevel: LogLevel = reportingLevel

    private var _compileState: Int = CS_INITIAL
    val compileState: Int
        get() = _compileState

    private var bmmModelBuildContext: BmmModelBuildContext = BmmModelBuildContext()

    private var debugDepth: Int = 0

    /**
     * Create a BmmModel for the models found under publisherDir and perform
     * pass 0 - parsing classes.
     */
    fun loadModel () {
        require(compileState == CS_INITIAL) {"loadModel() only callable in INITIAL state"}

        // add the root package of the model: 'domain-xxxx'
        val topPkg = BmmPackage(publisherModelDir.path, modelName, "$modelName package")
        bmmModel.addPackage(topPkg)

        // bypass the publisher directory (since we included it in the model name), and add
        // all packages found beneath the publisher directory.
        publisherModelDir.listFiles()
            ?.filter { it -> isBmmSource(it) }
            ?.forEach {pkg ->
                parseBmmFile(modelName, topPkg,pkg)
            }

        mergeImports()

        _compileState = CS_PARSED
    }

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
            Logger.trace{"    ${indent}package ${childFile.name} "}

            val newChildPackage = BmmPackage(childFile.path, childFile.name, childFile.name)

            packageMetadata(childFile)?.let { it -> newChildPackage.metadata = it }

            parentPkg.addPackage(newChildPackage)
            childFile.listFiles()
                ?.filter { it -> isBmmSource(it) }
                ?.forEach { file ->
                    parseBmmFile(component, newChildPackage,file)
                }
        } else try {
            val reader = BmmlReader(false, false)
            val listener = BmmClassInstantiator(childFile, bmmModelBuildContext)

            // The main parse operation; the listener pass instantiates the class from
            // the source, but doesn't populate it.
            Logger.debug {"    Phase 0 PARSE file -> ${childFile.shortPath(4)}"}
            reader.read(CharStreams.fromFileName(childFile.path, Charsets.UTF_8),
                BmmDefinitions.BMM4_MODEL_FILE_EXTENSION, 0, listener)

            // report results - these are Parser level results, against the class, or the file if
            // the class was not found (e.g. a syntax error before its declaration was complete)
            val artefactName = listener.classBaseName.ifEmpty { childFile.nameWithoutExtension }
            if (reader.errors.hasErrors()) {
                // Logger.error{"ERRORS:  ------------- ${childFile.shortPath(4)} ------------"}
                reader.errors.errors().forEach { it ->
                    // use the following line for direct logging
                    // Logger.error{"  *** ${listener.classBaseName}.${BmmDefinitions.BMM4_MODEL_FILE_EXTENSION}:${it.lineNumber}: ${it.qualifiedMessage()}"}
                    errorReporter.reportError(
                        listener.artifactMetatype,
                        artefactName,
                        it.lineNumber,
                        it.qualifiedMessage()
                    )
                }
                addStubClass(artefactName, childFile, component, parentPkg)
            } else {
                if (reader.errors.hasWarnings()) {
                    // Logger.warn{"WARNINGS:  ------------- ${childFile.shortPath(4)} ------------"}
                    reader.errors.warnings().forEach { it ->
                        // use the following line for direct logging
                        // Logger.warn{"  *** ${listener.classBaseName}.${BmmDefinitions.BMM4_MODEL_FILE_EXTENSION}:${it.lineNumber}: ${it.qualifiedMessage()}"}
                        errorReporter.reportWarning(
                            listener.artifactMetatype,
                            artefactName,
                            it.lineNumber,
                            it.qualifiedMessage()
                        )
                    }
                }
                val bmmClass = bmmModelBuildContext.bmmClass(listener.classBaseName)
                bmmClass!!.component = component
                bmmModel.addClassDefinition(bmmClass, parentPkg)
            }
        } catch (e: BmmBuilderException) {
            throw e
        } catch (e: Exception) {
            // a software error: with the file that caused it
            throw BmmBuilderException("cannot read ${childFile.path}: ${e::class.simpleName}: ${e.message.orEmpty()}", e)
        }
        debugDepth--
    }

    /**
     * The metadata of the package of the directory [packageDir], from its `package.json`, if it
     * has one: the order of its sub-packages (in the publications, see [BmmPackage.finalise]). It
     * is only an aid, never a reason not to load the model: if it cannot be read, a warning, and
     * none (null); the packages it lists that are not sub-packages of [packageDir] (directories of
     * the BMML sources, see [isBmmSource]), a warning, and they are ignored. It need not list all
     * of them: those not listed come after those listed.
     */
    private fun packageMetadata(packageDir: File): BmmPackageMetadata? {
        val file = File(packageDir, SplashDefinitions.PACKAGE_META_FILE_NAME)
        if (!file.isFile)
            return null
        val metadata = try {
            readBmmPackageMetadata(file)
        } catch (e: Exception) {
            errorReporter.reportWarning(PACKAGE_META_TYPE, packageDir.name, 0,
                "cannot read ${file.path} (${e::class.simpleName}: ${e.message.orEmpty().lineSequence().first()}): the order of its packages is ignored")
            return null
        }
        val subPackages = packageDir.listFiles()?.filter { it -> it.isDirectory && isBmmSource(it) }?.map { it -> it.name.lowercase() }?.toSet() ?: emptySet()
        val missing = metadata.packages.filter { it -> it.lowercase() !in subPackages }
        if (missing.isNotEmpty())
            errorReporter.reportWarning(PACKAGE_META_TYPE, packageDir.name, 0,
                "${file.path} lists packages that are not in ${packageDir.path}, ignored: ${missing.joinToString()}")
        return metadata
    }

    /**
     * True if [file] is part of the BMML sources: a package directory or a BMML file, not hidden
     * (e.g. `.git`, which a git submodule has); other files (e.g. `README.md`, `LICENSE`) are
     * ignored.
     */
    private fun isBmmSource(file: File): Boolean =
        !file.name.startsWith(".") &&
            (file.isDirectory || file.isFile && file.extension == BmmDefinitions.BMM4_MODEL_FILE_EXTENSION)

    /**
     * Add to [parentPkg] an empty class named [className] for [file], which has syntax errors: the
     * parse tree of its class (if the parser got as far as its declaration) is dropped, as it may
     * be incomplete, so the class is not built; but the file is still in the model, with its
     * errors, and references to the class resolve (see [BmmModelBuildContext.stubClasses]).
     */
    private fun addStubClass(className: String, file: File, component: String, parentPkg: BmmPackage) {
        bmmModelBuildContext.bmmClassAsts.remove(className)
        bmmModelBuildContext.bmmEnumAsts.remove(className)
        val stub = BmmSimpleClass(BmmSourceArtifact(file.canonicalPath), className, "", false)
        stub.component = component
        bmmModelBuildContext.stubClasses[className] = stub
        bmmModel.addClassDefinition(stub, parentPkg)
    }

    /**
     * Process the import statements for this model to include lower level classes from 'foundation'
     * and 'representation'. Imports are followed transitively: those of the files of the components
     * imported are processed too, until none is new, so that a file's imports are those of the
     * components it needs wherever it is included; an import of the model's own component (its
     * [publisherModelDir]), already included, is skipped.
     */
    internal fun mergeImports () {
        Logger.trace {"-------- Process Imports for ${bmmModel.name} --------"}
        val merged = mutableSetOf<String>()
        while (true) {
            val (importPath, it) = bmmModelBuildContext.bmmImports.entries.firstOrNull { it -> it.key !in merged }?.toPair() ?: break
            merged.add(importPath)
            Logger.trace {"    ---- Importing ${it.second.text} ----"}
            mergeImport(it)
        }
    }

    /** Include in this model the component imported by the import statement [it] (its file, and its parse tree). */
    private fun mergeImport(it: Pair<String, BmmlParser.BmmModuleImportIdContext>) {
        //
        // The modelComponent() is the 'representation' part from the following statement.
        //      import org.openehr:representation ;
        //
        val modelComponent = it.second.bmmModelComponent().text
        if (!SplashComponentType.isModelComponent (modelComponent))
            throw BmmBuilderException("ERROR: In file:///${it.first}: imported component $modelComponent is not a valid model component")
        else {
            val importPath = "$srcRootDir/$modelComponent/${it.second.namespaceId().text}"
            val importDir = File (importPath)
            if (importDir.exists() && importDir.canonicalFile == publisherModelDir.canonicalFile)
                return
            if(!importDir.exists())
                throw BmmBuilderException("ERROR: In file:///${it.first}: imported component $importPath does not exist")
            else {
                var topPkg = BmmPackage(importDir.path, "unknown", "")

                // there may already be a same-named component from a different namespace; we assume
                // the intent is to merge the contents of all needed.
                if (bmmModel.hasPackagePath(modelComponent)) {
                    errorReporter.reportWarning("package", modelComponent, 0, "component-level package $modelComponent already in model ${bmmModel.name} (imported in file:///${it.first})")
                    topPkg = bmmModel.packageAtPath(modelComponent)!!
                } else {
                    // add the root package of the component: 'representation', etc
                    topPkg = BmmPackage(importDir.path, modelComponent, "$modelComponent package")
                    bmmModel.addPackage(topPkg)
                }

                // iterate on the contents of a path like 'representation/org.splashform'
                importDir.listFiles()!!
                    .filter { it.isFile && it.extension == BmmDefinitions.BMM4_MODEL_FILE_EXTENSION || it.isDirectory }
                    .forEach { file -> parseBmmFile(modelComponent, topPkg,file) }
            }
        }
    }

    /**
     * Populate instantiated (but empty) classes from Antlr parse trees.
     */
    fun populateModel () {
        require(compileState == CS_PARSED) {"buildModel() only callable in PARSED state"}

        // build all the class definitions
        bmmModelBuildContext.bmmEnumAsts.values.forEach { ctx ->
            val visitor = BmmClassBuilderVisitor(bmmModelBuildContext, errorReporter)
            Logger.debug { "     Pass 1: BUILD enumeration for ${ctx.bmmEnumeration.name}" }
            visitor.visitBmmEnumDecl(ctx.ctx)
        }

        bmmModelBuildContext.bmmClassAsts.values.forEach { ctx ->
            val visitor = BmmClassBuilderVisitor(bmmModelBuildContext, errorReporter)
            Logger.debug { "     Pass 1: BUILD class for ${ctx.bmmClass.name}" }
            visitor.visit(ctx.ctx)
        }

        //
        // Perform build steps that can only be done when all classes are fully built, e.g.
        // adjust Any inheritance; re-order packages according to meta-data and so on.
        //
        bmmModel.finalise()

        // build the expressions and statements of the classes and enumerations, now that all
        // their classes, features and types are built
        bmmModelBuildContext.bmmEnumAsts.values.forEach { ctx ->
            val visitor = BmmExpressionBuilderVisitor(bmmModelBuildContext, errorReporter)
            Logger.debug { "     Pass 2: BUILD expressions for ${ctx.bmmEnumeration.name}" }
            visitor.visitBmmEnumDecl(ctx.ctx)
        }
        bmmModelBuildContext.bmmClassAsts.values.forEach { ctx ->
            val visitor = BmmExpressionBuilderVisitor(bmmModelBuildContext, errorReporter)
            Logger.debug { "     Pass 2: BUILD expressions for ${ctx.bmmClass.name}" }
            visitor.visit(ctx.ctx)
        }

        _compileState = CS_BUILT

        errorReporter.logAll(reportingLevel, logger = logger)
    }

    /**
     * Perform post-parse whole-of-model validation.
     */
    fun validateModel () {
        require(compileState == CS_BUILT) {"validateModel() only callable in BUILT state"}

        val validator = BmmModelValidator(bmmModel, errorReporter)

        validator.validate()

        if (!errorReporter.hasStatuses(LogLevel.ERROR)) {
            errorReporter.logAll(reportingLevel, logger = logger)
            _compileState = CS_VALIDATED
        }

        errorReporter.logAll(reportingLevel, logger = logger)
    }

    fun reportError (bmmClass: BmmClass, msg: String) {
        errorReporter.reportError(bmmClass.metaTypeName, bmmClass.name, 1, msg)
    }

    companion object {
        val CS_INITIAL = 0
        val CS_PARSED = 1
        val CS_BUILT = 5
        val CS_VALIDATED = 10

        /** The kind of artefact of the messages on the `package.json` files (see [packageMetadata]). */
        private const val PACKAGE_META_TYPE: String = "package"
    }
}