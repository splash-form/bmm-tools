package org.splashform.bmmCompiler

import org.splashform.bmmCompiler.BmmModelBuilder.Companion.CS_BUILT
import org.splashform.bmmCompiler.BmmModelBuilder.Companion.CS_PARSED
import org.splashform.bmmModel.modelAccess.BmmModelAccess
import org.splashform.grammarUtils.Logger
import org.splashform.grammarUtils.toClickableReport
import org.splashform.splash.SplashComponentType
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
 * This builder performs phases 0, 1 and 2 of BMM model generation. BMM generation requires a
 * multi-pass strategy. In phase 0, the empty BmmClass objects are instantiated so
 * that later phases can create BmmType objects with something to point to.
 */
object BmmCompiler {

    /**
     * Flag to indicate state of compilation. A called should check after any call and only
     * proceed if the previous phase did not fail.
     */
    var phaseFailed: Boolean = false

    /**
     * Initial call to build the library; the result will be in BmmModelAccess.bmmModels.
     *
     * BmmCompiler and BmmModelAccess are process-wide singletons, not per-invocation
     * state, so a host that calls this more than once in the same process (e.g. an IDE
     * plugin, once per open project) must start from a clean slate each time - otherwise
     * builders and models from a previous, unrelated scan leak into this one's results.
     * Hence the reset of [bmmModelBuilders], [BmmModelAccess] and [phaseFailed] below.
     */
    fun loadRepository(absSrcPath: String) {
        absSrcDir = File(absSrcPath)
        bmmModelBuilders.clear()
        BmmModelAccess.reset()
        phaseFailed = false

        try {
            if (validRepository()) {
                // scan the class files in
                parseRepository()

                // build the models
                buildModels()
            } else
                throw IllegalArgumentException ("Invalid Bmm Library")

        } catch (e: Exception) {
            Logger.error { "Failed: ${e.toClickableReport()}" }
            phaseFailed = true
        }
    }

    /**
     * Check if source repository is valid.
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
     *
     * Minimally parse all the files. Then merge all imported packages upwards into
     * the models that import them.
     *
     * The result is minimally created BmmClass objects populating each BmmModel, where
     * a BmmModel corresponds to one top-level directory in 'domain-xxx', or another
     * top-level such as 'languages'.
     */
    private fun parseRepository() {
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
                        val builder = BmmModelBuilder(absSrcDir, publisher,tld.name)
                        Logger.trace {"============== Pass 0 - parse ${tld.name}:${tld.name} classes ==============="}
                        builder.loadModel()

                        bmmModelBuilders[builder.modelId()] = builder
                    }
            }
    }

    private fun buildModels() {
        bmmModelBuilders.forEach { modelId, builder ->
            if (builder.compileState == CS_PARSED) {
                Logger.trace { "============== Pass 1 - populate $modelId from ASTs ===============" }
                builder.populateModel()
            }
            else
                Logger.error {" Pass 0 (parse) failed for $modelId"}

            if (builder.compileState == CS_BUILT) {
                Logger.trace { "============== Pass 2 - validate classes for $modelId ===============" }
                builder.validateModel()
            }
            else
                Logger.error {" Pass 1 (populate) failed for $modelId"}
        }
    }

    // location of the library
    private var absSrcDir = File(System.getProperty("user.dir"))

    /**
     * BmmModel builders table
     */
    private val bmmModelBuilders: MutableMap<String, BmmModelBuilder> = mutableMapOf()

}