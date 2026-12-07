// Evaluators of the routines defined in BMM models: so far the string forms of values
// (stringEvaluator: the `as_string` functions), used by the SPLASH web templates of amm-tools (by
// coordinate "org.splashform:bmmEvaluator").
plugins {
    kotlin("jvm")
    id("convention.build-convention")
    id("kotlin-publish")
}

dependencies {
    api(project(":bmmModel"))

    testImplementation(project(":bmmParser"))
    testImplementation(kotlin("test"))
}
