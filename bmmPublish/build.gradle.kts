import org.gradle.internal.extensions.core.extra

plugins {
    kotlin("jvm")
    id("convention.build-convention")
    id("kotlin-publish")

    // Apply the Application plugin to add support for building an executable JVM application.
    application
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-cli:0.3.6")

    implementation(project(":bmmParser"))
    implementation("org.splashform:elParser:0.2.1")
    implementation(project(":bmmModel"))
    implementation("org.splashform:grammarUtils:0.2.1")

    testImplementation(kotlin("test"))
}

application {
    // App.kt declares `package org.splashform.app` and `@file:JvmName("BmmPublisher")`,
    // so its top-level main() compiles to org.splashform.app.BmmPublisher.
    mainClass = "org.splashform.app.BmmPublisher"
}
