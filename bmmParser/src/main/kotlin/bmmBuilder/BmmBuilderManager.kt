package org.splashform.bmmBuilder

import bmmModel.model.BmmModel
import bmmModel.model.BmmModelAccess
import bmmModel.model.BmmPackage
import org.splashform.utils.Logger
import splash.SplashComponentType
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
 *     +--- domain-xxxx
 *     |     +--- <publisher> // model_id = domain-xxx.<publisher>
 *     |     |     +--- <package>
 *     |     |     |     +--- <class>.bmml
 *     |     |     |     +--- <class>.bmml
 *     |     |     +--- <package>
 *     |     +--- <publisher>  // model_id = domain-xxx.<publisher>
 *     |           +--- <package>
 *     |                 +--- <class>.bmml
 *     +--- infostructure
 *     +--- languages
 *
 *     When scanned, the packages under the 'domain-xxx' directory are treated as root entry points
 *     of 'models'. This will create a BmmModel package structure as follows:
 *
 * <domain-xxx>:<publisher>
 *     +--- <model-package>
 *     |     +--- <class>.bmml
 *     |     +--- <class>.bmml
 *     |     +--- <package>
 *     +--- foundation (<publisher, if different>)
 *     |     +--- <package>
 *     +--- representation
 *           +--- etc
 *
 * This builder performs phases 0 and 1 of BMM model generation, because BMM generation requires a
 * multi-pass strategy. In the phase 0, the empty BmmClass objects are instantiated so
 * that later phases can create *_TYPE objects with something to point to.
 */
object BmmBuilderManager {

    /**
     * BmmModel builders table
     */
    private val bmmModelBuilders: MutableMap<String, BmmModelInstantiator> = mutableMapOf()

    private var absSrcDir = File(System.getProperty("user.dir"))

    /**
     * Initial call to build the library; the result will be in BmmModelAccess.bmmModels
     */
    fun readBmmLibrary(absSrcPath: String) {
        absSrcDir = File(absSrcPath)
        if (BmmBuilderManager.validRepository()) {
            // ----------- phase 0: scan the class files in -------------
            scanAndMerge()

            // ----------- phase 1: build the classes -------------
            buildModels()
        } else
            throw IllegalArgumentException ("Invalid Bmm Library")
    }

    /**
     * Check if repository is valid.
     */
    fun validRepository(): Boolean {
        require(absSrcDir.isDirectory) {"Root directory must be a directory: $absSrcDir"}

        val dirList: List<String> = absSrcDir.listFiles()!!
            .filter { it.isDirectory }
            .map { it.name }

        // FIXME: this is pretty arbitrary; fix when we have a better model
        return dirList.any { dir ->
            dir.startsWith(SplashComponentType.DOMAIN_COMPONENT.componentName)
        }
    }

    /**
     * Scan a directory structure for BMM files. It must find the immediate children
     * 'domain-xxx', 'foundation' and 'representation' directories.
     * Then merge all imported packages upwards into the models that import them.
     *
     * The result is minimally created BmmClass objects populating each BmmModel, where
     * a BmmModel corresponds to one top-level directory in 'domain-xxx', or another
     * top-level such as 'languages'.
     */
    fun scanAndMerge() {
        require(validRepository()) { "Root directory must contain 'domain-xxx', 'foundation' and 'representation' directories: ${absSrcDir.path}" }

        // look in root area for directories like 'domain-xxx', as well as infrastructure directories,
        // 'tld' = top-level directory
        absSrcDir.listFiles()
            ?.filter { tld ->
                tld.isDirectory && SplashComponentType.topLevelDirsPatternRegex.matches(tld.name)
            }
            ?.forEach { tld ->
                // iterate across publishers
                tld.listFiles()
                    ?.filter { publisher -> publisher.isDirectory }
                    ?.forEach { publisher ->
                        // Create a BmmModel builder for each top-level domain directory formed by
                        //  domain-<domain>, <publisher>
                        //  languages, <publisher>
                        // and so on.
                        createModel ( publisher,tld.name)
                    }
            }
        // now we process the import statements to include lower level classes from 'foundation' and 'representation'
        mergeImports(absSrcDir)
    }

    /**
     * Create a BmmModel for the models found under publisherDir and perform
     * pass 0 - parsing classes.
     */
    fun createModel (publisherDir: File, domainId: String) {
        // create a new BmmModel object
        Logger.trace {"============== MODEL ${domainId}=============="}

        val modelId = "${publisherDir.name}:$domainId"
        val bmmModel = BmmModel(modelId, "$modelId model")
        BmmModelAccess.addModel(bmmModel)

        // create a BmmModelBuilderController for this model
        val builder = BmmModelInstantiator(bmmModel)
        bmmModelBuilders[builder.modelId()] = builder

        // add the root package of the model: 'domain-xxxx'
        val topPkg = BmmPackage(domainId, "$domainId package")
        bmmModel.addPackage(topPkg)

        // bypass the publisher directory (since we included it in the model name), and add
        // all packages found beneath the publisher directory.
        publisherDir.listFiles()
            ?.forEach {pkg ->
                builder.parseBmmFile(domainId, topPkg,pkg)
            }
    }

    /**
     * Now we process the import statements to include lower level classes from other locations
     * e.g. 'representation'
     */
    fun mergeImports (rootDir: File) {
        bmmModelBuilders.forEach { (modelId, builder) ->
            builder.mergeImports(rootDir)
        }
    }

    fun buildModels() {
        bmmModelBuilders.forEach { modelId, builder ->
            Logger.trace {"============== Phase 1 - build classes for ${modelId} ==============="}
            builder.doPhase1()
            builder.finalise()
        }
    }

}