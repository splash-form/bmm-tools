package bmmParser

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.splashform.bmmCompiler.BmmEnv
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.LoggerConfig
import java.io.File

/**
 * Tests of [BmmModel.suppliers] and [BmmModel.suppliersNonBuiltin], using the openEHR class
 * library in the test resources as the class universe. Each is exercised across combinations of
 * `propertiesOnly` (false/true) and `ancTypeFilter` (none/`LOCATABLE`). Enumeration classes
 * (e.g. `MAGNITUDE_STATUS`, `TASK_STATUS`) are excluded from the concrete-descendant expansion,
 * so they never appear in these result sets even though they are concrete descendants of
 * abstract suppliers.
 */
class BmmModelSuppliersTest {

    companion object {
        private lateinit var bmmModel: BmmModel

        @BeforeAll
        @JvmStatic
        fun readClassLibrary() {
            LoggerConfig.autoDetect(LogLevel.ERROR)

            val resourceUrl = BmmModelSuppliersTest::class.java.classLoader.getResource("bmml/pass/openEHR")
                ?: error("Resource not found")
            val repository = BmmRepository("openEHR", File(resourceUrl.toURI()).absolutePath)
            BmmEnv.addRepository(repository)
            repository.bmmCompiler.loadRepository()

            // use the model that contains the healthcare domain classes, and everything they depend on
            bmmModel = repository.bmmModels.values.firstOrNull { model ->
                listOf("EHR", "PARTY", "CLUSTER", "COMPOSITION", "ELEMENT", "String", "List").all { model.hasClassDefinition(it) }
            } ?: error("No model containing the required classes found in ${repository.bmmModels.keys}")

            if (!bmmModel.isBuilt)
                error("Model ${bmmModel.name} - building failed with fatal errors")
        }
    }

    // ------------ EHR ------------
    // EHR has no ancestor (other than the implicit Any) and no `func`/`procedure` features, so
    // `propertiesOnly` makes no difference to its result. Several of its suppliers (COMPOSITION,
    // EHR_ACCESS, EHR_STATUS, FOLDER) descend from LOCATABLE; CONTRIBUTION/ITEM_TAG/HIER_OBJECT_ID/
    // OBJECT_REF/PARTY_REF/LOCATABLE_REF/DV_DATE_TIME do not, so filtering on that ancestor
    // narrows to just the four LOCATABLE descendants.

    private val ehrSuppliers = setOf(
        "HIER_OBJECT_ID", "OBJECT_REF", "PARTY_REF", "LOCATABLE_REF", "DV_DATE_TIME",
        "CONTRIBUTION", "EHR_STATUS", "EHR_ACCESS", "COMPOSITION", "FOLDER", "ITEM_TAG",
    )

    private val ehrSuppliersLocatableDescendants = setOf("EHR_STATUS", "EHR_ACCESS", "COMPOSITION", "FOLDER")

    @Test
    fun suppliersOfEhr() {
        assertEquals(ehrSuppliers, bmmModel.suppliers("EHR", ancTypeFilter = null))
        assertEquals(ehrSuppliers, bmmModel.suppliers("EHR", propertiesOnly = true, ancTypeFilter = null))
    }

    @Test
    fun suppliersOfEhrWithAncTypeFilter() {
        assertEquals(ehrSuppliersLocatableDescendants, bmmModel.suppliers("EHR", ancTypeFilter = "LOCATABLE"))
        assertEquals(ehrSuppliersLocatableDescendants, bmmModel.suppliers("EHR", propertiesOnly = true, ancTypeFilter = "LOCATABLE"))
    }

    /**
     * None of `EHR`'s suppliers are builtin types, so `suppliersNonBuiltin` always returns the same set as `suppliers`.
     */
    @Test
    fun suppliersNonBuiltinOfEhr() {
        assertEquals(ehrSuppliers, bmmModel.suppliersNonBuiltin("EHR", ancTypeFilter = null))
        assertEquals(ehrSuppliers, bmmModel.suppliersNonBuiltin("EHR", propertiesOnly = true, ancTypeFilter = null))
        assertEquals(ehrSuppliersLocatableDescendants, bmmModel.suppliersNonBuiltin("EHR", ancTypeFilter = "LOCATABLE"))
    }

    // ------------ PARTY ------------
    // PARTY is abstract and inherits LOCATABLE/PATHABLE. With propertiesOnly=false (the default),
    // `func`/`procedure` features are included too, so abstract function return/parameter types
    // (e.g. PATHABLE, via `func parent`) pull in their full descendant sets, producing a much
    // larger result than propertiesOnly=true (data properties only).

    private val partySuppliersAllFeatures = setOf(
        "ACTION", "ACTIVITY", "ACTOR", "ADDRESS", "ADMIN_ENTRY", "AGENT", "ARCHETYPED", "Boolean", "CAPABILITY",
        "CARE_ENTRY", "CLUSTER", "COMPOSITION", "CONTACT", "CONTENT_ITEM", "DATA_STRUCTURE", "DV_CODED_TEXT",
        "DV_TEXT", "EHR_ACCESS", "EHR_STATUS", "ELEMENT", "ENTRY", "EVALUATION", "EVENT", "EVENT_CONTEXT",
        "EXTRACT", "EXTRACT_ACTION_REQUEST", "EXTRACT_CHAPTER", "EXTRACT_CONTENT_ITEM", "EXTRACT_ENTITY_CHAPTER",
        "EXTRACT_FOLDER", "EXTRACT_ITEM", "EXTRACT_REQUEST", "FEEDER_AUDIT", "FOLDER", "GENERIC_CONTENT_ITEM",
        "GENERIC_ENTRY", "GROUP", "HIER_OBJECT_ID", "HISTORY", "INSTRUCTION", "INSTRUCTION_DETAILS",
        "INTERVAL_EVENT", "ISM_TRANSITION", "ITEM", "ITEM_LIST", "ITEM_SINGLE", "ITEM_STRUCTURE", "ITEM_TABLE",
        "ITEM_TREE", "LINK", "LOCATABLE", "LOCATABLE_REF", "MESSAGE_CONTENT", "OBJECT_VERSION_ID", "OBSERVATION",
        "OPENEHR_CONTENT_ITEM", "ORGANISATION", "PARTY", "PARTY_IDENTITY", "PARTY_RELATIONSHIP", "PATHABLE",
        "PERSON", "POINT_EVENT", "ROLE", "SECTION", "SYNC_EXTRACT", "SYNC_EXTRACT_REQUEST", "String",
        "UID_BASED_ID", "Uri",
    )

    private val partySuppliersPropertiesOnly = setOf(
        "ARCHETYPED", "CONTACT", "DV_CODED_TEXT", "DV_TEXT", "FEEDER_AUDIT", "HIER_OBJECT_ID", "ITEM_LIST",
        "ITEM_SINGLE", "ITEM_STRUCTURE", "ITEM_TABLE", "ITEM_TREE", "LINK", "OBJECT_VERSION_ID", "PARTY_IDENTITY",
        "PARTY_RELATIONSHIP", "String", "UID_BASED_ID", "Uri",
    )

    private val partySuppliersLocatableDescendants = setOf(
        "CONTACT", "ITEM_LIST", "ITEM_SINGLE", "ITEM_STRUCTURE", "ITEM_TABLE", "ITEM_TREE", "PARTY_IDENTITY",
        "PARTY_RELATIONSHIP",
    )

    @Test
    fun suppliersOfPartyWithAllFeatures() {
        assertEquals(partySuppliersAllFeatures, bmmModel.suppliers("PARTY", ancTypeFilter = null))
    }

    @Test
    fun suppliersOfPartyWithPropertiesOnly() {
        assertEquals(partySuppliersPropertiesOnly, bmmModel.suppliers("PARTY", propertiesOnly = true, ancTypeFilter = null))
    }

    /**
     * `ancTypeFilter` restricts the result to classes descending from `LOCATABLE`; this is the same
     * set whether functions are included or not, since none of the function-only suppliers (e.g.
     * `PATHABLE`'s descendants) descend from `LOCATABLE` themselves... except `LOCATABLE`'s own
     * descendants already reachable via properties, so the filtered sets coincide.
     */
    @Test
    fun suppliersOfPartyWithAncTypeFilter() {
        assertEquals(partySuppliersLocatableDescendants, bmmModel.suppliers("PARTY", ancTypeFilter = "LOCATABLE"))
        assertEquals(
            partySuppliersLocatableDescendants,
            bmmModel.suppliers("PARTY", propertiesOnly = true, ancTypeFilter = "LOCATABLE"),
        )
    }

    @Test
    fun suppliersNonBuiltinOfPartyWithAllFeatures() {
        assertEquals(
            partySuppliersAllFeatures - setOf("Boolean", "String", "Uri"),
            bmmModel.suppliersNonBuiltin("PARTY", ancTypeFilter = null),
        )
    }

    @Test
    fun suppliersNonBuiltinOfPartyWithPropertiesOnly() {
        assertEquals(
            partySuppliersPropertiesOnly - setOf("String", "Uri"),
            bmmModel.suppliersNonBuiltin("PARTY", propertiesOnly = true, ancTypeFilter = null),
        )
    }

    /**
     * None of the `LOCATABLE`-descendant suppliers of `PARTY` are builtin types, so filtering
     * on `ancTypeFilter` already excludes every builtin, regardless of `propertiesOnly`.
     */
    @Test
    fun suppliersNonBuiltinOfPartyWithAncTypeFilter() {
        assertEquals(partySuppliersLocatableDescendants, bmmModel.suppliersNonBuiltin("PARTY", ancTypeFilter = "LOCATABLE"))
        assertEquals(
            partySuppliersLocatableDescendants,
            bmmModel.suppliersNonBuiltin("PARTY", propertiesOnly = true, ancTypeFilter = "LOCATABLE"),
        )
    }

    // ------------ CLUSTER ------------
    // CLUSTER is a concrete class is_a ITEM is_a LOCATABLE, so it shows the same propertiesOnly
    // split as PARTY, and is itself one of the LOCATABLE-descendant suppliers of its own `items` property.

    private val clusterSuppliersAllFeatures = setOf(
        "ACTION", "ACTIVITY", "ACTOR", "ADDRESS", "ADMIN_ENTRY", "AGENT", "ARCHETYPED", "Boolean", "CAPABILITY",
        "CARE_ENTRY", "CLUSTER", "COMPOSITION", "CONTACT", "CONTENT_ITEM", "DATA_STRUCTURE", "DV_CODED_TEXT",
        "DV_TEXT", "EHR_ACCESS", "EHR_STATUS", "ELEMENT", "ENTRY", "EVALUATION", "EVENT", "EVENT_CONTEXT",
        "EXTRACT", "EXTRACT_ACTION_REQUEST", "EXTRACT_CHAPTER", "EXTRACT_CONTENT_ITEM", "EXTRACT_ENTITY_CHAPTER",
        "EXTRACT_FOLDER", "EXTRACT_ITEM", "EXTRACT_REQUEST", "FEEDER_AUDIT", "FOLDER", "GENERIC_CONTENT_ITEM",
        "GENERIC_ENTRY", "GROUP", "HIER_OBJECT_ID", "HISTORY", "INSTRUCTION", "INSTRUCTION_DETAILS",
        "INTERVAL_EVENT", "ISM_TRANSITION", "ITEM", "ITEM_LIST", "ITEM_SINGLE", "ITEM_STRUCTURE", "ITEM_TABLE",
        "ITEM_TREE", "LINK", "LOCATABLE", "MESSAGE_CONTENT", "OBJECT_VERSION_ID", "OBSERVATION",
        "OPENEHR_CONTENT_ITEM", "ORGANISATION", "PARTY", "PARTY_IDENTITY", "PARTY_RELATIONSHIP", "PATHABLE",
        "PERSON", "POINT_EVENT", "ROLE", "SECTION", "SYNC_EXTRACT", "SYNC_EXTRACT_REQUEST", "String",
        "UID_BASED_ID", "Uri",
    )

    private val clusterSuppliersPropertiesOnly = setOf(
        "ARCHETYPED", "CLUSTER", "DV_CODED_TEXT", "DV_TEXT", "ELEMENT", "FEEDER_AUDIT", "HIER_OBJECT_ID", "ITEM",
        "LINK", "OBJECT_VERSION_ID", "String", "UID_BASED_ID", "Uri",
    )

    private val clusterSuppliersLocatableDescendants = setOf("CLUSTER", "ELEMENT", "ITEM")

    @Test
    fun suppliersOfClusterWithAllFeatures() {
        assertEquals(clusterSuppliersAllFeatures, bmmModel.suppliers("CLUSTER", ancTypeFilter = null))
    }

    @Test
    fun suppliersOfClusterWithPropertiesOnly() {
        assertEquals(clusterSuppliersPropertiesOnly, bmmModel.suppliers("CLUSTER", propertiesOnly = true, ancTypeFilter = null))
    }

    @Test
    fun suppliersOfClusterWithAncTypeFilter() {
        assertEquals(clusterSuppliersLocatableDescendants, bmmModel.suppliers("CLUSTER", ancTypeFilter = "LOCATABLE"))
        assertEquals(
            clusterSuppliersLocatableDescendants,
            bmmModel.suppliers("CLUSTER", propertiesOnly = true, ancTypeFilter = "LOCATABLE"),
        )
    }

    @Test
    fun suppliersNonBuiltinOfClusterWithAllFeatures() {
        assertEquals(
            clusterSuppliersAllFeatures - setOf("Boolean", "String", "Uri"),
            bmmModel.suppliersNonBuiltin("CLUSTER", ancTypeFilter = null),
        )
    }

    @Test
    fun suppliersNonBuiltinOfClusterWithPropertiesOnly() {
        assertEquals(
            clusterSuppliersPropertiesOnly - setOf("String", "Uri"),
            bmmModel.suppliersNonBuiltin("CLUSTER", propertiesOnly = true, ancTypeFilter = null),
        )
    }

    @Test
    fun suppliersNonBuiltinOfClusterWithAncTypeFilter() {
        assertEquals(clusterSuppliersLocatableDescendants, bmmModel.suppliersNonBuiltin("CLUSTER", ancTypeFilter = "LOCATABLE"))
        assertEquals(
            clusterSuppliersLocatableDescendants,
            bmmModel.suppliersNonBuiltin("CLUSTER", propertiesOnly = true, ancTypeFilter = "LOCATABLE"),
        )
    }

    // ------------ COMPOSITION ------------
    // COMPOSITION, restricted to its data properties and filtered on the LOCATABLE ancestor,
    // resolves to the concrete CONTENT_ITEM descendants its `content` property can hold at runtime.

    private val compositionSuppliersPropertiesOnlyLocatableDescendants = setOf(
        "ACTION", "ADMIN_ENTRY", "CARE_ENTRY", "CONTENT_ITEM", "ENTRY", "EVALUATION", "GENERIC_ENTRY",
        "INSTRUCTION", "OBSERVATION", "SECTION",
    )

    @Test
    fun suppliersOfCompositionWithPropertiesOnlyAndAncTypeFilter() {
        assertEquals(
            compositionSuppliersPropertiesOnlyLocatableDescendants,
            bmmModel.suppliers("COMPOSITION", propertiesOnly = true, ancTypeFilter = "LOCATABLE"),
        )
    }

    /**
     * None of `COMPOSITION`'s `LOCATABLE`-descendant, properties-only suppliers are builtin types.
     */
    @Test
    fun suppliersNonBuiltinOfCompositionWithPropertiesOnlyAndAncTypeFilter() {
        assertEquals(
            compositionSuppliersPropertiesOnlyLocatableDescendants,
            bmmModel.suppliersNonBuiltin("COMPOSITION", propertiesOnly = true, ancTypeFilter = "LOCATABLE"),
        )
    }

    // ------------ ELEMENT ------------
    // ELEMENT, restricted to its data properties with no ancestor filter, resolves to its `value`
    // property's DATA_VALUE hierarchy plus the LOCATABLE infrastructure properties it inherits.

    private val elementSuppliersPropertiesOnly = setOf(
        "ARCHETYPED", "DATA_VALUE", "DV_ABSOLUTE_QUANTITY", "DV_AMOUNT", "DV_BOOLEAN", "DV_CODED_TEXT", "DV_COUNT",
        "DV_DATE", "DV_DATE_TIME", "DV_DURATION", "DV_EHR_URI", "DV_ENCAPSULATED", "DV_GENERAL_TIME_SPECIFICATION",
        "DV_IDENTIFIER", "DV_INTERVAL", "DV_MULTIMEDIA", "DV_ORDERED", "DV_ORDINAL", "DV_PARAGRAPH", "DV_PARSABLE",
        "DV_PERIODIC_TIME_SPECIFICATION", "DV_PROPORTION", "DV_QUANTIFIED", "DV_QUANTITY", "DV_SCALE", "DV_STATE",
        "DV_TEMPORAL", "DV_TEXT", "DV_TIME", "DV_TIME_SPECIFICATION", "DV_URI", "FEEDER_AUDIT", "HIER_OBJECT_ID",
        "LINK", "OBJECT_VERSION_ID", "String", "UID_BASED_ID", "Uri",
    )

    @Test
    fun suppliersOfElementWithPropertiesOnly() {
        assertEquals(elementSuppliersPropertiesOnly, bmmModel.suppliers("ELEMENT", propertiesOnly = true, ancTypeFilter = null))
    }

    @Test
    fun suppliersNonBuiltinOfElementWithPropertiesOnly() {
        assertEquals(
            elementSuppliersPropertiesOnly - setOf("String", "Uri"),
            bmmModel.suppliersNonBuiltin("ELEMENT", propertiesOnly = true, ancTypeFilter = null),
        )
    }

    // ------------ Error handling ------------

    @Test
    fun suppliersOfUnknownClassThrows() {
        assertThrows(IllegalArgumentException::class.java) { bmmModel.suppliers("NO_SUCH_CLASS", ancTypeFilter = null) }
        assertThrows(IllegalArgumentException::class.java) { bmmModel.suppliersNonBuiltin("NO_SUCH_CLASS", ancTypeFilter = null) }
    }
}
