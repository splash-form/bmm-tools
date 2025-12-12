import org.gradle.internal.extensions.core.extra

plugins {
    kotlin("jvm")
    id("com.strumenta.antlr-kotlin") version "1.0.8"
    id("convention.build-convention")

    // Apply the Application plugin to add support for building an executable JVM application.
    application
}

val antlrKotlinVersion = extra["antlrKotlinVersion"]

dependencies {
    implementation(project(":bmmParser"))
    implementation(project(":elParser"))

    implementation(project(":utils"))

    implementation("com.strumenta:antlr-kotlin-runtime:${antlrKotlinVersion}")
    testImplementation(kotlin("test"))
}

application {
    // Define the Fully Qualified Name for the application main class
    // (Note that Kotlin compiles `App.kt` to a class with FQN `com.example.app.AppKt`.)
    mainClass = "org.splashform.app.AppKt"
}
