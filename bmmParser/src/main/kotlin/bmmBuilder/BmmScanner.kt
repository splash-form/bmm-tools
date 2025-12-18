package org.splashform.bmmBuilder

import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmClass
import bmmModel.metaClass.BmmSimpleClass
import bmmModel.model.BmmModel
import bmmModel.model.BmmModelAccess
import bmmModel.model.BmmPackage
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
 */
class BmmScanner {

    val bmmModelAccess: BmmModelAccess = BmmModelAccess()
    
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
        return dirList.containsAll(modelLevels)
    }

    /**
     * Scan a directory structure for BMM files. It must find the immediate children
     * 'domain', 'foundation' and 'representation' directories.
     */
    fun scan(rootDir: File) {
        require(validRepository(rootDir)) {"Root directory must contain 'domain', 'foundation' and 'representation' directories: ${rootDir.path}"}

        // look in /directory, and for each package found there, create a separate model
        val domainDir: File = File("${rootDir.path}/$DOMAIN_CATEGORY_NAME")
        val publisherDir: File = domainDir.listFiles()
            ?.filter { it.isDirectory }!!.first()

        // Create a BmmModel object
        publisherDir.listFiles()
            ?.filter { it.isDirectory }
            ?.forEach { createBmmModel ( publisherDir,it.name) }
    }


    fun createBmmModel (publisherDir: File, modelId: String) {
        val newModel: BmmModel = BmmModel(modelId, "${publisherDir.name}-$modelId model")
        bmmModelAccess.addModel(newModel)

        // add the root package of the model
        val rootPackage = BmmPackage(modelId, "$modelId package")
        newModel.addPackage(rootPackage)

        File("$publisherDir/$modelId").listFiles()!!
            .filter { it.isFile && it.extension == BmmDefinitions.BMM3_MODEL_FILE_EXTENSION || it.isDirectory }
            .forEach { file ->
                processBmmPackageNode(rootPackage,file)
            }
    }

    fun processBmmPackageNode (parentPkg: BmmPackage, childFile: File) {
        if (childFile.isDirectory) {
            val newChildPackage = BmmPackage(childFile.name, childFile.name)
            parentPkg.addPackage(newChildPackage)
            childFile.listFiles()
                ?.filter { it.isFile && it.extension == BmmDefinitions.BMM3_MODEL_FILE_EXTENSION || it.isDirectory }
                ?.forEach { file ->
                    processBmmPackageNode(newChildPackage,file)
                }
        }
        else
            parentPkg.addClass(createBmmClass(childFile))
    }

    fun createBmmClass(childFile: File): BmmClass {
        return BmmSimpleClass(childFile.nameWithoutExtension, childFile.nameWithoutExtension, false)
        TODO()
    }

    companion object {
        const val DOMAIN_CATEGORY_NAME = "domain"
        const val REPRESENTATION_CATEGORY_NAME = "representation"
        const val FOUNDATION_CATEGORY_NAME = "foundation"
        
        val modelLevels: List<String> = listOf(DOMAIN_CATEGORY_NAME, REPRESENTATION_CATEGORY_NAME, FOUNDATION_CATEGORY_NAME)
    }
}