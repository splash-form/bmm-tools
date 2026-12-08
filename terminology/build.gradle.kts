// The terminologies of SPLASH: code systems, code sets, concept terminologies (e.g. openEHR's) and
// their value sets, and measurement properties and units, read from the SPLASH terminology and
// units repositories (CSV files). Used by the archetype tools (amm-tools, by coordinate
// "org.splashform:terminology"), e.g. to convert ADL 1.4 term codes and check quantities. Its
// only dependency is grammarUtils, for the config file of the SPLASH tools.
import org.gradle.internal.extensions.core.extra

plugins {
    kotlin("jvm")
    id("convention.build-convention")
    id("kotlin-publish")
}

val grammarToolsVersion = extra["grammarToolsVersion"]

dependencies {
    // the config file of the SPLASH tools (SplashConfig)
    implementation("org.splashform:grammarUtils:$grammarToolsVersion")

    testImplementation(kotlin("test"))
}
