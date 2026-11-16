package org.splashform.bmmCompiler

import bmmCompiler.BmmRepository
import org.splashform.bmmCompiler.BmmModelBuilder.Companion.CS_BUILT
import org.splashform.bmmCompiler.BmmModelBuilder.Companion.CS_PARSED
import org.splashform.bmmModel.definitions.BmmDefinitions
import org.splashform.bmmModel.modelAccess.AmmProfile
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
class BmmCompiler(repo: BmmRepository) {

    private val bmmRepo: BmmRepository = repo

    /**
     * Flag to indicate state of compilation. A called should check after any call and only
     * proceed if the previous phase did not fail.
     */
    var phaseFailed: Boolean = false

    /**
     * Compile the repository; the result will be in its [BmmRepository.bmmModels]. To compile it
     * again, [BmmRepository.clear] it first.
     */
    fun loadRepository() {
        phaseFailed = false

        try {
            when {
                validRepository() -> {
                    parseRepository()
                    buildModels()
                    loadAmmProfile()
                }
                else -> {
                    bmmRepo.logger.error { "Invalid BMM Library at ${bmmRepo.absSrcRepoDir}" }
                    phaseFailed = true
                }
            }
        } catch (e: Exception) {
            // a software error, so to the process-wide logger; and to that of the repository,
            // that the compilation failed
            Logger.error { "Failed: ${e.toClickableReport()}" }
            bmmRepo.logger.error { "Failed to compile ${bmmRepo.absSrcRepoDir}: ${e.message ?: e.toString()}" }
            phaseFailed = true
        }
    }

    /**
     * Check if source repository is valid.
     */
    fun validRepository(): Boolean {
        val dirList: List<String> = bmmRepo.absBmmSrcDir.listFiles()!!
            .filter { it.isDirectory }
            .map { it.name }

        // FIXME: this is pretty arbitrary; fix when we have a better model
        return dirList.any { dir ->
            dir.startsWith(SplashComponentType.DOMAIN_COMPONENT.componentName)
        }
    }

    /**
     * Scan a directory structure for BMM files. It must find the immediate children 'domain-xxx', 'foundation' and
     * 'representation' directories.
     *
     * Minimally parse all the files. Then merge all imported packages upwards into the models that import them.
     *
     * The result is minimally created BmmClass objects populating each BmmModel, where
     * a BmmModel corresponds to one top-level directory in 'domain-xxx', or another
     * top-level such as 'languages'.
     */
    private fun parseRepository() {
        require(validRepository()) { "Root directory must contain 'domain-xxx', 'foundation' and 'representation' directories: ${bmmRepo.absBmmSrcDir.path}" }

        // look in root area for directories like 'domain-xxx', as well as infrastructure directories,
        // 'tld' = top-level directory
        bmmRepo.absBmmSrcDir.listFiles()
            ?.filter { tld ->
                tld.isDirectory && SplashComponentType.topLevelDirsPatternRegex.matches(tld.name)
            }
            ?.forEach { tld ->
                // iterate across publishers
                tld.listFiles()
                    ?.filter { publisher -> publisher.isDirectory }
                    ?.forEach { publisherDir ->
                        // Create a BmmModel builder for each top-level domain directory formed by
                        //  domain-<domain>, <publisher>
                        //  languages, <publisher>
                        // and so on.
                        Logger.trace {"============== Pass 0 - parse ${publisherDir}:${tld.name} classes ==============="}
                        bmmRepo.addModel(publisherDir,tld.name)
                    }
            }
    }

    private fun buildModels() {
        bmmRepo.items.forEach { (modelId, repoItem) ->
            if (repoItem.builder.compileState == CS_PARSED) {
                Logger.trace { "============== Pass 1 - populate $modelId from ASTs ===============" }
                repoItem.builder.populateModel()
            }
            else
                bmmRepo.logger.error {"Pass 0 (parse) failed for $modelId"}

            if (repoItem.builder.compileState == CS_BUILT) {
                Logger.trace { "============== Pass 2 - validate classes for $modelId ===============" }
                repoItem.builder.validateModel()
            }
            else
                bmmRepo.logger.error {"Pass 1 (populate) failed for $modelId"}
        }
    }

    private fun loadAmmProfile() {
        if (AmmProfile.hasProfileFile(bmmRepo.absSrcRepoDir)) {
            val profile = AmmProfile.readFromRepository(bmmRepo.absSrcRepoDir)

            // TODO: validate types mentioned in profile against the BMM

            bmmRepo.items.values.forEach { repoItem ->
                repoItem.model.ammProfile = profile
            }
        }
    }

}