package org.splashform.splash

enum class SplashComponentType(val componentName: String) {
    DOMAIN_COMPONENT("domain"),
    REPRESENTATION_COMPONENT("representation"),
    FOUNDATION_COMPONENT("foundation"),
    INFOSTRUCTURE_COMPONENT("infostructure"),
    LANGUAGES_COMPONENT("languages");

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
            LANGUAGES_COMPONENT
        )}

        val minimalModelComponents by lazy { listOf(
            DOMAIN_COMPONENT,
            REPRESENTATION_COMPONENT,
            FOUNDATION_COMPONENT
        )}

        // patterns for domain directories, of the form "domain-healthcare", "domain-finance" etc"
        val domainDirPattern = "${DOMAIN_COMPONENT.componentName}-.+"

        val topLevelDirsPattern = "$domainDirPattern|${LANGUAGES_COMPONENT.componentName}"
        val topLevelDirsPatternRegex = Regex(topLevelDirsPattern)
    }
}