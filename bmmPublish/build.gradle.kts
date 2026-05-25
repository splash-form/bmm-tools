import org.gradle.internal.extensions.core.extra

plugins {
    kotlin("jvm")
    id("convention.build-convention")

    // Apply the Application plugin to add support for building an executable JVM application.
    application
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-cli:0.3.6")

    implementation(project(":bmmParser"))
    implementation(project(":elParser"))
    implementation(project(":bmmModel"))
    implementation(project(":bmmUtils"))

    testImplementation(kotlin("test"))
}

application {
    // Define the Fully Qualified Name for the application main class
    // (Note that Kotlin compiles `App.kt` to a class with FQN `com.example.app.AppKt`.)
    mainClass = "org.splashform.app.BmmPublisher"
}
