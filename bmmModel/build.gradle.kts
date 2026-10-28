import org.gradle.internal.extensions.core.extra

plugins {
    kotlin("jvm")
    id("convention.build-convention")
    id("kotlin-publish")
}

val grammarToolsVersion = extra["grammarToolsVersion"]

dependencies {
    // grammarUtils comes from the included grammar-tools build (see settings.gradle.kts)
    implementation("org.splashform:grammarUtils:$grammarToolsVersion")
    testImplementation(kotlin("test"))
}
