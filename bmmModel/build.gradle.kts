plugins {
    kotlin("jvm")
    id("convention.build-convention")
    id("kotlin-publish")
}

dependencies {
    // grammarUtils comes from the included grammar-tools build (see settings.gradle.kts)
    implementation("org.splashform:grammarUtils:0.2.2")
    testImplementation(kotlin("test"))
}
