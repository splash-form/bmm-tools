package org.splashform.bmmModel.metaModel.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Meta-data of a package.
 */
@Serializable
data class BmmPackageMetadata (
    // List of sub-packages of this package, in preferred order for display, publishing etc.
    val packages: List<String> = emptyList()
)

fun readBmmPackageMetadata(file: File): BmmPackageMetadata {
    val json = Json {
        ignoreUnknownKeys = true
    }

    val jsonText = file.readText()
    return json.decodeFromString<BmmPackageMetadata>(jsonText)
}