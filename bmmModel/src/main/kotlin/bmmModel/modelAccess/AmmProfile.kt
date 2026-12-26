package org.splashform.bmmModel.modelAccess

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.splashform.bmmModel.definitions.BmmDefinitions
import java.io.File

/** One entry of [AmmProfile.aomRmTypeMappings]'s `property_mappings`. Converted from the Eiffel `AOM_PROPERTY_MAPPING`. */
@Serializable
data class AmmPropertyMapping(
    @SerialName("source_property_name") val sourcePropertyName: String,
    @SerialName("target_property_name") val targetPropertyName: String
)

/** One entry of [AmmProfile.aomRmTypeMappings]. Converted from the Eiffel `AOM_TYPE_MAPPING`. */
@Serializable
data class AmmTypeMapping(
    @SerialName("source_class_name") val sourceClassName: String,
    @SerialName("target_class_name") val targetClassName: String,
    @SerialName("property_mappings") val propertyMappings: Map<String, AmmPropertyMapping> = emptyMap()
)

/** [AmmProfile.terminologyProfile]. Converted from the Eiffel `AOM_TERMINOLOGY_PROFILE`. */
@Serializable
data class AmmTerminologyProfile(
    @SerialName("terminology_issuer") val terminologyIssuer: String = "",
    @SerialName("code_sets_issuer") val codeSetsIssuer: String = ""
)

/**
 * Profile of reference-model/AOM/terminology settings for one archetype-developing
 * organisation's reference model(s). Converted from the Eiffel `AOM_PROFILE`.
 *
 * Persisted as a single JSON file (`amm_profile.json`) at the root of a BMM repository
 * (e.g. `openehr-bmm`, `splash-rm`), rather than one ODIN `.arp` file per RM schema as in
 * the Eiffel original — every [org.splashform.bmmModel.metaModel.model.BmmModel] loaded from
 * that repository is implicitly associated with this one profile. Field names are kept as the
 * original ODIN attribute names (`@SerialName`) rather than renamed to Kotlin convention, since
 * the Eiffel source comments mark most of them "DO NOT RENAME ... EXCEPT IN SYNC WITH profile
 * file" — the point being the name is a stable, shared contract with the file, not an internal
 * detail.
 *
 * Not converted from the Eiffel original:
 *  - `rm_aom_primitive_type_mappings` (the `c_primitive_subtypes` defaults merged with
 *    [rmPrimitiveTypeEquivalences] at `finalise_dt` time) and its accessors
 *    (`aom_primitive_type`/`has_aom_primitive_type`/...) — this toolchain's equivalent default
 *    table is [org.splashform.aom2.model.archetype.AmmDefinitions.PRIMITIVE_AOM_CONSTRAINER_TYPES],
 *    owned by the `archetype` package; merging it with a profile's overrides belongs with
 *    whatever (not yet converted) code actually resolves primitive constrainer types, not here.
 */
@Serializable
data class AmmProfile(
    @SerialName("profile_name") val profileName: String = "",
    @SerialName("terminology_profile") val terminologyProfile: AmmTerminologyProfile? = null,

    /**
     * Name of the locatable class: the class of the schema whose descendants are the archetypable
     * structure (in openEHR `LOCATABLE`), e.g. the nodes down to which archetype trees are shown. Empty
     * means `Any`. (Formerly `archetype_parent_class`, as in the Eiffel profile files.)
     */
    @SerialName("locatable_class") val locatableClass: String = "",

    /**
     * Name of the data value class: a parent class of the logical "data types" used within the
     * schema (in openEHR `DATA_VALUE`). Empty means `Any`. (Formerly
     * `archetype_data_value_parent_class`, as in the Eiffel profile files.)
     */
    @SerialName("data_value_class") val dataValueClass: String = "",

    /**
     * Name of the info item class: the class whose descendants give the most natural tree/grid-based
     * view of an archetype definition, from the semantic viewpoint (in openEHR `ELEMENT`). (Formerly
     * `archetype_visualise_descendants_of`, as in the Eiffel profile files.)
     */
    @SerialName("info_item_class") val infoItemClass: String = "",

    /** Names of classes that represent coded terms in the RM and can have terminology value-set constraints added. */
    @SerialName("term_representation_classes") val termRepresentationClasses: List<String> = emptyList(),

    /** Mappings from AOM built-in types to actual types in the RM, keyed by the AOM type's class name. */
    @SerialName("aom_rm_type_mappings") val aomRmTypeMappings: Map<String, AmmTypeMapping> = emptyMap(),

    /** RM primitive type names keyed by their equivalent in-built primitive type, e.g. "Octet" -> "Integer". */
    @SerialName("rm_primitive_type_equivalences") val rmPrimitiveTypeEquivalences: Map<String, String> = emptyMap(),

    /** Actual RM type names keyed by the AOM built-in type that may substitute for them in an archetype. */
    @SerialName("aom_rm_type_substitutions") val aomRmTypeSubstitutions: Map<String, String> = emptyMap(),

    /** AOM lifecycle state names keyed by the source (RM) lifecycle state name they're mapped from. */
    @SerialName("aom_lifecycle_mappings") val aomLifecycleMappings: Map<String, String> = emptyMap(),

    /** Short names of RM classes, keyed by class name, e.g. "OBSERVATION" -> "OBS", e.g. for the titles of archetypes in tools. */
    @SerialName("rm_short_names") val rmShortNames: Map<String, String> = emptyMap()
) {
    /**
     * The short name of the RM class [className]: that in [rmShortNames] (whatever the case of
     * [className]), else its first [DEFAULT_SHORT_NAME_LENGTH] characters.
     */
    fun rmShortName(className: String): String =
        rmShortNames[className]
            ?: rmShortNames.entries.firstOrNull { it -> it.key.equals(className, ignoreCase = true) }?.value
            ?: defaultRmShortName(className)

    /** True if [anAomType] can be substituted for [anRmType], directly or by chasing [aomRmTypeSubstitutions]. */
    fun hasTypeSubstitution(anAomType: String, anRmType: String): Boolean {
        var key = anAomType
        while (true) {
            val next = aomRmTypeSubstitutions[key] ?: return false
            if (next.equals(anRmType, ignoreCase = true)) return true
            key = next
        }
    }

    fun hasAnyTypeSubstitution(anAomType: String): Boolean = aomRmTypeSubstitutions.containsKey(anAomType)

    fun hasLifecycleStateMapping(aStateName: String): Boolean =
        aomLifecycleMappings.keys.any { it -> it.equals(aStateName, ignoreCase = true) }

    /** AOM lifecycle state mapped from [aStateName]. Requires [hasLifecycleStateMapping]. */
    fun aomLifecycleMapping(aStateName: String): String {
        require(hasLifecycleStateMapping(aStateName))
        return aomLifecycleMappings.entries.first { it -> it.key.equals(aStateName, ignoreCase = true) }.value
    }

    companion object {
        /** Length of the short name of an RM class that has none in [rmShortNames]. */
        const val DEFAULT_SHORT_NAME_LENGTH: Int = 4

        /** The short name of the RM class [className] by default: its first [DEFAULT_SHORT_NAME_LENGTH] characters. */
        fun defaultRmShortName(className: String): String = className.take(DEFAULT_SHORT_NAME_LENGTH)

        private val json = Json { ignoreUnknownKeys = true }
        private val prettyJson = Json { ignoreUnknownKeys = true; prettyPrint = true }

        fun hasProfileFile (repositoryDirectory: File): Boolean {
            if (repositoryDirectory.exists() && repositoryDirectory.isDirectory) {
                val file = File(repositoryDirectory, BmmDefinitions.PROFILE_FILE_NAME)
                return file.isFile && file.canRead()
            }
            else
                return false
        }

        fun readFrom(file: File): AmmProfile = json.decodeFromString(file.readText())

        fun writeTo(profile: AmmProfile, file: File) {
            file.writeText(prettyJson.encodeToString(profile))
        }

        /** The profile file for the BMM repository rooted at [repositoryDirectory], or null if it has none. */
        fun readFromRepository(repositoryDirectory: File): AmmProfile {
            require (hasProfileFile(repositoryDirectory)) {"No ${BmmDefinitions.PROFILE_FILE_NAME} in $repositoryDirectory"}

            val file = File(repositoryDirectory, BmmDefinitions.PROFILE_FILE_NAME)
            return readFrom(file)
        }
    }
}
