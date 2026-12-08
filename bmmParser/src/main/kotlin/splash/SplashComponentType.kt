package org.splashform.splash

import org.splashform.bmmModel.definitions.BmmSyntaxDefinitions

/**
 * Enumeration defining SPLASH component names, where component name is 'representation', etc.
 * There is an 'ontology' component name as well, that would allow for an ontology (say in RDF)
 * to be converted into a top-level component, represented in BMML form. This may or may not
 * ever be used. If not, it is never matched and the definitions for the ontology component
 * here have no effect.
 */
enum class SplashComponentType(val componentName: String) {
    DOMAIN_COMPONENT("domain"),
    REPRESENTATION_COMPONENT("representation"),
    FOUNDATION_COMPONENT("foundation"),
    INFOSTRUCTURE_COMPONENT("infostructure"),
    LANGUAGES_COMPONENT("languages"),
    TEST_COMPONENT("test");

    override fun toString(): String {
        return componentName
    }

    companion object {
        fun isModelComponent(str: String): Boolean {
            return modelComponents.any { it -> it.componentName == str}
        }

        fun isRepresentationComponent(str: String): Boolean {
            return str == REPRESENTATION_COMPONENT.componentName
        }

        val modelComponents by lazy { listOf(
            DOMAIN_COMPONENT,
            REPRESENTATION_COMPONENT,
            FOUNDATION_COMPONENT,
            INFOSTRUCTURE_COMPONENT,
            LANGUAGES_COMPONENT,
            TEST_COMPONENT
        )}

        val minimalModelComponents by lazy { listOf(
            DOMAIN_COMPONENT,
            REPRESENTATION_COMPONENT,
            FOUNDATION_COMPONENT
        )}

        // patterns for domain directories, of the form "domain-healthcare", "domain-finance" etc"
        val domainPrefix = "${DOMAIN_COMPONENT.componentName}${BmmSyntaxDefinitions.MODEL_DOMAIN_DELIMITER}"
        val prefixedDomainDirPattern = "$domainPrefix.+"

        val topLevelDirsPattern = "$prefixedDomainDirPattern|${LANGUAGES_COMPONENT.componentName}|${TEST_COMPONENT.componentName}"
        val topLevelDirsPatternRegex = Regex(topLevelDirsPattern)

        // Remove "domain-" from a Top-level model name from the SPLASH file system structure, which could be
        // "domain-healthcare", "languages" or similar. Don't touch anything if it is not there.
        fun logicalModelName(topLevelDirName: String): String = topLevelDirName.removePrefix(domainPrefix)

    }
}