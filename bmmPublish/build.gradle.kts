import org.gradle.internal.extensions.core.extra

plugins {
    kotlin("jvm")
    id("convention.build-convention")
    id("kotlin-publish")

    // Apply the Application plugin to add support for building an executable JVM application.
    application
}

val grammarToolsVersion = extra["grammarToolsVersion"]

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-cli:0.3.6")

    implementation(project(":bmmParser"))
    implementation(project(":elParser"))
    implementation(project(":bmmModel"))
    implementation(project(":bmmOntology"))
    implementation(project(":terminology"))
    implementation("org.splashform:grammarUtils:$grammarToolsVersion")
    // the local renderer of the UML diagrams: PlantUML, its MIT build (with the Smetana layout,
    // so no Graphviz needed)
    implementation("net.sourceforge.plantuml:plantuml-mit:1.2026.10")

    testImplementation(kotlin("test"))
}

application {
    // App.kt declares `package org.splashform.app` and `@file:JvmName("BmmPublisher")`,
    // so its top-level main() compiles to org.splashform.app.BmmPublisher.
    mainClass = "org.splashform.app.BmmPublisher"
}
