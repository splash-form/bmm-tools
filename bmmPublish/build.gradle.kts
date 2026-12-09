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

    testImplementation(kotlin("test"))
}

application {
    // App.kt declares `package org.splashform.app` and `@file:JvmName("BmmPublisher")`,
    // so its top-level main() compiles to org.splashform.app.BmmPublisher.
    mainClass = "org.splashform.app.BmmPublisher"
}
