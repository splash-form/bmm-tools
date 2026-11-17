package org.splashform.publisher.writer

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.publisher.writer.BmmPublisherSettings

object AntoraDefinitions {

    /**
     * convert a type to a link pointing to a relative HTML link for the documentation of
     * its class in the Antora site. The relDocRoot provides a relative path to the root of
     * the site, e.g. "/splashlang-doc".
     */
    fun htmlLinkForClass (bmmClass: BmmClass, relDocRoot: String): String {
        val pkgChain = bmmClass.packagePath.split(BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER)
        val xrefTail = ".html#_class_${bmmClass.name.lowercase()}"
        val xrefHead = "${pkgChain[0]}/${pkgChain[1]}${genMod()}"

        return "$relDocRoot$antoraLatest$xrefHead$xrefTail"
    }

    /**
     * convert a type to an Antora-form source link pointing to the documentation of its class
     */
    fun adocLinkForClass (bmmClass: BmmClass): String {
        val pkgChain = bmmClass.packagePath.split(BmmSyntaxDefinitions.PACKAGE_NAME_DELIMITER)
        val xrefTail = ".adoc#_class_${bmmClass.name.lowercase()}[${bmmClass.name}]"

        // The following generates a ref whose last part is the name of a 'specifications',
        // i.e. a standalone document in which the '#_class_xxx' will be found. For a machine
        // generated site, we have to used the 'xxx-gen' form of the name, based on the command line
        // config.
        val xrefHead = "xref:${pkgChain[0]}:${pkgChain[1]}${genMod()}"

        return "$xrefHead$xrefTail"
    }

    //
    // The location of generated BMM documentation files in an Antora site
    //
    val antoraRelativeGenDir = "/modules/ROOT/examples/bmm"
    val antoraRelativeSiteDir = "/modules"

    // Antora's relative directory for the latest version, which we need to form links,
    // is "/$relSiteRoot/latest/" e.g. "/splashlang-doc/latest/"
    val antoraLatest = "/latest/"

    // modify file names with this if the site specifications and navigation are generated
    val generatedFileModifier = "-gen"
    fun genMod(): String {
        return if (BmmPublisherSettings.navGen) generatedFileModifier else ""
    }

}