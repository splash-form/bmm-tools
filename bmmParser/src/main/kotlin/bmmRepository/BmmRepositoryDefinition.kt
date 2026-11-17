package org.splashform.bmmRepository

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonBuilder
import java.io.File
import kotlin.io.readText
import kotlin.io.writeText
import kotlin.text.replace

/**
 * Metadata describing an BMM repo. Persisted as JSON. Typical file content:
 *
 * ```
 * {
 *     "name": "openEHR BMM",
 *     "description": "openEHR RM, AM, LANG, BASE and other information models",
 *     "issuer": "openEHR",
 *     "issuer_uri": "http://openEHR.org",
 *     "release": "1.1.0"
 * }
 * ```
 */
@Serializable
data class BmmRepositoryDefinition(
    val name: String = "",
    val description: String = "",
    val issuer: String = "",
    @SerialName("issuer_uri") val issuerUri: String = "",
    val release: String = "",
) {
    /** Key made from "issuer-name", with spaces in [name] replaced by underscores. */
    val key: String
        get() = "$issuer$KEY_SEPARATOR${name.replace(" ", "_")}"

    companion object {
        private const val KEY_SEPARATOR: String = "-"

        // unknown fields are ignored
        private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }

        fun readFrom(file: File): BmmRepositoryDefinition = json.decodeFromString(file.readText())

        fun writeTo(definition: BmmRepositoryDefinition, file: File) {
            file.writeText(json.encodeToString(definition))
        }
    }
}

