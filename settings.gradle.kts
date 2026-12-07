// The settings file is the entry point of every Gradle build.
// Its primary purpose is to define the subprojects.
// It is also used for some aspects of project-wide configuration, like managing plugins, dependencies, etc.
// https://docs.gradle.org/current/userguide/settings_file_basics.html

dependencyResolutionManagement {
    // Use Maven Central as the default repository (where Gradle will download dependencies) in all subprojects.
    @Suppress("UnstableApiUsage")
    repositories {
        mavenCentral()
        // Compose Multiplatform depends on some AndroidX libraries (e.g. androidx.collection),
        // published only to Google's repository
        google()
    }
}

plugins {
    // Use the Foojay Toolchains plugin to automatically download JDKs required by subprojects.
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.8.0"
}

// grammar-core, grammarUtils (formerly this repo's own bmmUtils), and testFixtures (this repo's
// former testFixtures module) live in the sibling grammar-tools repo (shared with amm-tools) and
// are pulled in as an included build so `project()` grammar-source configurations and dependency
// substitution ("org.splashform:grammar-core" / "org.splashform:grammarUtils" /
// "org.splashform:testFixtures") keep working — entirely at source level, no
// publish-to-mavenLocal step required.
includeBuild("../grammar-tools")

// Include the `app` and `utils` subprojects in the build.
// If there are changes in only one of the projects, Gradle will rebuild only the one that has changed.
// Learn more about structuring projects with Gradle - https://docs.gradle.org/8.7/userguide/multi_project_builds.html
include(":bmmPublish")
include(":bmmParser")
include(":bmmModel")
include(":elParser")
include(":grammarTest")
include(":bmmWorkbench")
include(":workbenchUi")
include(":bmmUi")
include(":terminologyUi")
include(":bmmOntology")
include(":bmmEvaluator")
include(":terminology")
