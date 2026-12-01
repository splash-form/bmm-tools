package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import java.io.File
import kotlin.test.assertEquals

/**
 * Duplicate feature groups in a class (`BmmClassBuilderVisitor.addFeatureGroup`): an error, not
 * an exception of the builder; the features of the duplicate group are added to the first.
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
