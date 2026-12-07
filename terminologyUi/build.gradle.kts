// The views of the knowledge resources used by the SPLASH tools - the terminology and units
// repositories (module terminology) - shared by the BMM workbench and the archetype workbench
// (amm-tools, by coordinate "org.splashform:terminologyUi"): the trees of the left panel, the
// views of the resources in tabs, and their search.
plugins {
    kotlin("jvm")
    id("convention.build-convention")
    id("kotlin-publish")

    // Compose compiler plugin: its version must be that of the Kotlin plugin (from buildSrc)
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.0"
    // Compose Multiplatform (desktop)
    id("org.jetbrains.compose") version "1.8.2"
}

dependencies {
    api(project(":workbenchUi"))
    api(project(":terminology"))

    testImplementation(kotlin("test"))
}
