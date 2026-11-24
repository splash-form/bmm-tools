package org.splashform.bmmModel.metaModel.metaClass

/**
 * Source artefact meta-data.
 */
open class BmmSourceArtifact(path: String) {

    /**
     * A source artifact path in a file system. May be relative or absolute, it just has to be
     * resolvable against a repository.
     */
    val filePath: String = path

    /**
     * List of import statements found in this source artifact.
     */
    val imports: MutableList<String> = mutableListOf()

    fun addImport(import: String) {
        imports.add(import)
    }

}
