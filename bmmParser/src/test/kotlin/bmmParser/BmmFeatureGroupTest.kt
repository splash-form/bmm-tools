package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import java.io.File
import kotlin.test.assertEquals

/**
 * Duplicate feature groups and features in a class (`BmmClassBuilderVisitor.addFeatureGroup`,
 * `addFeature`): an error, not an exception of the builder (which would stop the compile); the
 * features of a duplicate group are added to the first; a duplicate feature is not added.
 */
class BmmFeatureGroupTest {

    @Test
    fun duplicateFeatureGroupInClass() {
        assertEquals(listOf("feature group \"access\" already declared in class EXPR_DUP_GROUP"), errorsOf("EXPR_DUP_GROUP"))
        val group = classOf("EXPR_DUP_GROUP").featureGroups["access"]!!
        assertEquals(setOf("count", "size"), group.features.keys)
    }

    @Test
    fun duplicateValuesGroupInEnumeration() {
        assertEquals(listOf("feature group \"values\" already declared in class EXPR_DUP_VALUES"), errorsOf("EXPR_DUP_VALUES"))
    }

    @Test
    fun duplicateFeatureInAnotherGroup() {
        assertEquals(listOf("feature 'count' already declared in class EXPR_DUP_FEATURE (in feature group \"access\")"), errorsOf("EXPR_DUP_FEATURE"))
        val cl = classOf("EXPR_DUP_FEATURE")
        assertEquals(setOf("count"), cl.featureGroups["access"]!!.features.keys)
        assertEquals(setOf("size"), cl.featureGroups["other"]!!.features.keys)
        // the compile goes on: the classes after it are built
        assertEquals(setOf("count", "size"), classOf("EXPR_DUP_GROUP").featureGroups["access"]!!.features.keys)
    }

    // ---- Implementation ----

    private fun classOf(name: String): BmmClass =
        repository.bmmModels.values.mapNotNull { it -> it.classDefinitions[name] }.first()

    private fun errorsOf(className: String): List<String> =
        repository.items.values.flatMap { it -> it.errorReporter.statuses.values.flatten() }
            .filter { it -> it.level == LogLevel.ERROR && it.sourceArtefactPath == className }.map { it -> it.message }.distinct()

    companion object {
        private val repository: BmmRepository by lazy {
            val root = File(BmmFeatureGroupTest::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI()).absolutePath
            BmmRepository("featureGroups", root).also { it -> it.bmmCompiler.loadRepository() }
        }
    }
}
