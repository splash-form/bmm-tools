import com.strumenta.antlrkotlin.gradle.AntlrKotlinTask
import org.gradle.internal.extensions.core.extra
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    kotlin("jvm")
    id("antlr")
    id("com.strumenta.antlr-kotlin") version "1.0.8"
    id("convention.build-convention")
}

val antlrKotlinVersion = extra["antlrKotlinVersion"]
val antlrVersion = extra["antlrVersion"]

dependencies {
    implementation(project(":utils"))

    testImplementation(project(":testFixtures"))

    antlr("org.antlr:antlr4:$antlrVersion")
    antlr("com.strumenta:antlr-kotlin-target:$antlrKotlinVersion")

    //implementation("org.antlr:antlr4-runtime:$antlrVersion")
    implementation("com.strumenta:antlr-kotlin-runtime:${antlrKotlinVersion}")
    testImplementation(kotlin("test"))
}

tasks {
    generateGrammarSource {
        // The default task is set up considering a Java source set,
        // which we might not have in a Kotlin project.
        // Using it is messier than simply registering a new task
        enabled = false
    }
}

val generateKotlinGrammarSource = tasks.register<AntlrKotlinTask>("generateKotlinGrammarSource") {
    dependsOn("cleanGenerateKotlinGrammarSource")

    // ANTLR .g4 files are under {example-project}/antlr
    // Only include *.g4 files. This allows tools (e.g., IDE plugins)
    // to generate temporary files inside the base path
    source = fileTree(layout.projectDirectory.dir("src/main/antlr")) {
        include("**/*.g4")
    }

    // We want the generated source files to have this package name
    val pkgName = "org.splashform.elParser.generated"
    packageName = pkgName

    // We want visitors alongside listeners.
    // The Kotlin target language is implicit, as is the file encoding (UTF-8)
    arguments = listOf(
        "-Dlanguage=Kotlin",    // We want to generate Kotlin sources
        "-visitor",             // We want visitors alongside listeners
        "-package", pkgName,    // We want the generated sources to have this package declared
        "-encoding", "UTF-8",   // We want the generated sources to be encoded in UTF-8
    )

    // Generated files are outputted inside build/generatedSrc/{package-name}
    val outDir = "generatedSrc/${pkgName.replace(".", "/")}"
    outputDirectory = layout.buildDirectory.dir(outDir).get().asFile
}

tasks.withType<KotlinCompile> {
    dependsOn(generateKotlinGrammarSource)
}

tasks {
    findByName("compileTestKotlin")!!.dependsOn("generateTestGrammarSource")
}

kotlin {
    sourceSets {
        main {
            kotlin.srcDir(generateKotlinGrammarSource)
        }
    }
}

//tasks.withType(Test::class).all {
//    testLogging {
//        showStandardStreams = true
//        showExceptions = true
//        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
//        events = setOf(TestLogEvent.PASSED, TestLogEvent.FAILED, TestLogEvent.SKIPPED)
//    }
//}