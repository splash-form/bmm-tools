// The terminologies of SPLASH: code systems, code sets, concept terminologies (e.g. openEHR's) and
// their value sets, and measurement properties and units, read from the SPLASH terminology and
// units repositories (CSV files). Used by the archetype tools (amm-tools, by coordinate
// "org.splashform:terminology"), e.g. to convert ADL 1.4 term codes and check quantities.
plugins {
    kotlin("jvm")
    id("convention.build-convention")
    id("kotlin-publish")
}

dependencies {
    testImplementation(kotlin("test"))
}
