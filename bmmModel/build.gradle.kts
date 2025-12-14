plugins {
    kotlin("jvm")
    id("convention.build-convention")
}

dependencies {
    implementation(project(":utils"))

    testImplementation(kotlin("test"))
}
