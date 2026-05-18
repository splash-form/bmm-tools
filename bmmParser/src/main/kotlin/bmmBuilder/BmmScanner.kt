package org.splashform.bmmBuilder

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
 *     +--- enterprise
 *     +--- sector
 *
 *     When scanned, the packages under the 'domain' directory are treated as root entry points
 *     of 'models'. This will create a BmmModel package structure as follows:
 *
 * domain models
 *     +--- <publisher>:<package>   // from under domain/; e.g. org.splashform:ehr
 *     |     +--- domain-xxx
 *     |     |     +--- <package>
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
    fun scanAndMerge(rootDir: File) {
        require(validRepository(rootDir)) { "Root directory must contain 'domain-xxx', 'foundation' and 'representation' directories: ${rootDir.path}" }

        // look in root area for directories like 'domain-xxx', as well as infrastructure directories,
        // 'tld' = top-level directory
        rootDir.listFiles()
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
                        bmmBuilderManager.createModel ( publisher,tld.name)
                    }
            }
        // now we process the import statements to include lower level classes from 'foundation' and 'representation'
        bmmBuilderManager.mergeImports(rootDir)
    }
}