// This module compiles nothing and publishes nothing. Its sole purpose is to keep a flat
// directory of all .g4 grammar files bmmParser's BmmlLexer/BmmlParser transitively import
// (from grammar-core, in the sibling grammar-tools included build, and elParser, a native sibling
// module of this build) plus bmmParser's own grammars, in sync in one place - so the IntelliJ
// ANTLR plugin's "Test Rule" tool, which can't resolve grammar imports across Gradle projects, has
// somewhere to point its "library directory" setting at.
import org.gradle.internal.extensions.core.extra

plugins {
    base
}

val grammarToolsVersion = extra["grammarToolsVersion"]

// Resolves .g4 source files from grammar-core and elParser, the same way bmmParser's own
// syncLibGrammars task does (see bmmParser/build.gradle.kts and CLAUDE.md "ANTLR Grammar Sharing").
val libGrammars by configurations.creating {
    isCanBeConsumed = false
    isCanBeResolved = true
    attributes {
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named("antlr-grammar-source"))
    }
}

dependencies {
    // grammar-core comes from the included grammar-tools build; elParser is a native sibling
    // module of this build, so it's a project() reference.
    libGrammars("org.splashform:grammar-core:$grammarToolsVersion")
    libGrammars(project(":elParser"))
}

// Using Sync (not Copy) so stale files are removed and Gradle's up-to-date checking fires
// correctly whenever any upstream .g4 file changes.
val syncGrammars by tasks.registering(Sync::class) {
    from(libGrammars)
    from(project(":bmmParser").layout.projectDirectory.dir("src/main/antlr"))
    into(layout.buildDirectory.dir("grammars"))
}

tasks.named("assemble") {
    dependsOn(syncGrammars)
}
