package splash

import definitions.BmmDefinitions
import bmmModel.metaClass.BmmClass

object SplashPublishDefinitions {

    /**
     * convert a type to a link pointing to a relative HTML link for the documentation of
     * its class in the Antora site
     */
    fun htmlLinkForClass (bmmClass: BmmClass): String {
        val pkgChain = bmmClass.packagePath.split(BmmDefinitions.PACKAGE_NAME_DELIMITER)
        val xrefTail = ".html#_class_${bmmClass.name.lowercase()}"

        //
        // In the SPLASH system, the 'domain' level has top-level packages that are the names of
        // domains, e.g. 'healthcare'; the names of pages for this level follow the structure
        //   domain:domain-healthcare-care_record.adoc, where the first 'domain' is an Antora
        // component name.
        //
        // For other levels, the pattern is:
        //   foundation:foundation-social_entity.adoc
        //
        val xrefHead =
            if (pkgChain[0] == SplashDefinitions.DOMAIN_COMPONENT_NAME)
                "${pkgChain[0]}/${pkgChain[0]}-${pkgChain[1]}-${pkgChain[2]}"
            else
                "${pkgChain[0]}/${pkgChain[0]}-${pkgChain[1]}"

        return "/splashlang-doc/latest/$xrefHead$xrefTail"
    }


    /**
     * convert a type to an Antora-form source link pointing to the documentation of its class
     */
    fun adocLinkForClass (bmmClass: BmmClass): String {
        val pkgChain = bmmClass.packagePath.split(BmmDefinitions.PACKAGE_NAME_DELIMITER)
        val xrefTail = ".adoc#_class_${bmmClass.name.lowercase()}[${bmmClass.name}]"

        //
        // In the SPLASH system, the 'domain' level has top-level packages that are the names of
        // domains, e.g. 'healthcare'; the names of pages for this level follow the structure
        //   domain:domain-healthcare-care_record.adoc, where the first 'domain' is an Antora
        // component name.
        //
        // For other levels, the pattern is:
        //   foundation:foundation-social_entity.adoc
        //
        val xrefHead =
            if (pkgChain[0] == SplashDefinitions.DOMAIN_COMPONENT_NAME)
                "xref:${pkgChain[0]}:${pkgChain[0]}-${pkgChain[1]}-${pkgChain[2]}"
            else
                "xref:${pkgChain[0]}:${pkgChain[0]}-${pkgChain[1]}"

        return "$xrefHead$xrefTail"
    }

    //
    // The location of generated BMM documentation files in an Antora site
    //
    val antoraRelativeGenDir = "/modules/ROOT/examples/bmm"
    val antoraRelativeSiteDir = "/modules"

}