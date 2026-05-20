import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.publish.maven.MavenPublication
import org.jetbrains.dokka.gradle.DokkaTask

plugins {
    id("org.jetbrains.dokka")
    `maven-publish`
    `signing`
}

// ── Dokka ────────────────────────────────────────────────────────────────────

// Suppress ANTLR-generated parser/lexer packages from all Dokka output formats
tasks.withType<DokkaTask>().configureEach {
    dokkaSourceSets.configureEach {
        perPackageOption {
            matchingRegex.set(".*\\.generated(\\..*)?")
            suppress.set(true)
        }
    }
}

// Javadoc JAR for Maven Central — uses Dokka's Javadoc-compatible HTML output
val javadocJar by tasks.registering(Jar::class) {
    archiveClassifier.set("javadoc")
    from(tasks.named("dokkaJavadoc"))
}

// Sources JAR for Maven Central — excludes ANTLR-generated Kotlin sources (in build/generatedSrc/)
val sourcesJar by tasks.registering(Jar::class) {
    archiveClassifier.set("sources")
    from(project.provider {
        project.extensions.getByType(JavaPluginExtension::class.java)
            .sourceSets.getByName("main").allSource.srcDirs
            .filter { !it.absolutePath.startsWith(project.layout.buildDirectory.get().asFile.absolutePath) }
    })
}

// ── Publishing ───────────────────────────────────────────────────────────────

publishing {
    publications {
        create<MavenPublication>("mavenKotlin") {
            from(components["java"])
            artifact(javadocJar)
            artifact(sourcesJar)

            pom {
                name.set(project.name)
                description.set(
                    "BMM Tools — Kotlin/JVM toolchain for parsing, modelling, and " +
                    "publishing Basic Meta-Model (BMM) definitions."
                )
                url.set("https://github.com/splash-form/bmm-tools")

                licenses {
                    license {
                        name.set("GPL-3.0-only")
                        url.set("https://www.gnu.org/licenses/gpl-3.0.txt")
                    }
                }

                developers {
                    developer {
                        id.set("thomas-beale")
                        name.set("Thomas Beale")
                        email.set("thomas.beale@arssemantica.com")
                    }
                }

                scm {
                    connection.set("scm:git:git://github.com/splash-form/bmm-tools.git")
                    developerConnection.set("scm:git:ssh://github.com/splash-form/bmm-tools.git")
                    url.set("https://github.com/splash-form/bmm-tools")
                }
            }
        }
    }

    repositories {
        // Publishes to a local staging tree ready for Central Portal upload:
        //   ./gradlew publishAllPublicationsToStagingDeployRepository
        // Then zip build/staging-deploy/ and upload at https://central.sonatype.com/publishing
        maven {
            name = "stagingDeploy"
            url = uri(rootProject.layout.buildDirectory.dir("staging-deploy"))
        }
    }
}

// ── Signing ───────────────────────────────────────────────────────────────────
//
// Set in ~/.gradle/gradle.properties (never commit these):
//   signingKey=<ASCII-armored private key, with literal \n between lines>
//   signingPassword=<passphrase>
//
// Export the armored key:  gpg --armor --export-secret-keys <KEY_ID>
//
// Signing is skipped automatically when signingKey is absent (e.g. local dev).

val signingKey = providers.gradleProperty("signingKey")
val signingPassword = providers.gradleProperty("signingPassword")

signing {
    useInMemoryPgpKeys(signingKey.orNull, signingPassword.orNull)
    sign(publishing.publications)
}

// Skip Sign tasks when no key is configured rather than failing at execution time
tasks.withType<Sign>().configureEach {
    onlyIf("signingKey gradle property is set") { signingKey.isPresent }
}
