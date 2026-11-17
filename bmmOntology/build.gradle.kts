// The IRI scheme of the IKM (Informatics Knowledge Models) ontologies of BMM models and of the
// artefacts based on them: used by the IKM publisher of the BMM models (bmmPublish), and by the
// IKM ontologies of archetype libraries (amm-tools, by coordinate "org.splashform:bmmOntology"),
// so that the IRIs of the RM types and attributes are minted by the same code in both.
plugins {
    kotlin("jvm")
    id("convention.build-convention")
    id("kotlin-publish")
}

dependencies {
    api(project(":bmmModel"))

    testImplementation(kotlin("test"))
}
