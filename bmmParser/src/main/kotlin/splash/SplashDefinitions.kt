package splash

/**
 * This could be generalised to different structures for different frameworks, but
 * for now, we stick to one for everything, since 'representation', 'foundation' etc
 * are pretty general.
 */
object SplashDefinitions {

    const val DOMAIN_COMPONENT_NAME = "domain"
    const val REPRESENTATION_COMPONENT_NAME = "representation"
    const val FOUNDATION_COMPONENT_NAME = "foundation"
    const val INFOSTRUCTURE_COMPONENT_NAME = "infostructure"
    const val LANGUAGES_COMPONENT_NAME = "languages"

    val modelComponents: List<String> = listOf(
        DOMAIN_COMPONENT_NAME,
        REPRESENTATION_COMPONENT_NAME,
        FOUNDATION_COMPONENT_NAME,
        INFOSTRUCTURE_COMPONENT_NAME,
        LANGUAGES_COMPONENT_NAME
    )

    val minimalModelComponents: List<String> = listOf(
        DOMAIN_COMPONENT_NAME,
        REPRESENTATION_COMPONENT_NAME,
        FOUNDATION_COMPONENT_NAME
    )

}