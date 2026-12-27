package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmRepository.BmmRepository
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The redefinition lineage of a feature (`BmmModel.featureRedefinitionLineage`, `BmmFeatureGraph`):
 * the feature as a class has it, and its redefinitions in the descendants of the class.
 */
class BmmFeatureRedefinitionTest {

    @Test
    fun aFeatureRedefinedInADescendantHasItAsItsRedefinition() {
        val lineage = model.featureRedefinitionLineage("EXPR_GEN_LIST", "last_item")
        val list = model.classDefinition("EXPR_GEN_LIST")
        val done = model.classDefinition("EXPR_ABSTRACT_DONE")

        assertSame(list.features["last_item"], lineage.rootFeature)
        assertTrue(lineage.isRedefined)
        assertEquals(listOf(done), lineage.redefinitions.map { it -> it.scope })
        assertEquals(
            listOf("EXPR_GEN_LIST" to 0, "EXPR_ABSTRACT_DONE" to 1),
            lineage.depthFirst().map { it -> it.feature.scope.name to it.depth }
        )
        assertSame(lineage.rootFeature, lineage.depthFirst()[1].redefines)
        assertNull(lineage.depthFirst()[0].redefines)
    }

    @Test
    fun theLineageOfAnInheritedFeatureStartsFromItsDeclarationAndLooksOnlyBelowTheClass() {
        // EXPR_GEN_LIST_USER inherits last_item, and has no descendant redefining it
        val lineage = model.featureRedefinitionLineage("EXPR_GEN_LIST_USER", "last_item")

        assertEquals("EXPR_GEN_LIST", lineage.rootFeature.scope.name)
        assertFalse(lineage.isRedefined)
        assertEquals(1, lineage.depthFirst().size)
    }

    @Test
    fun aFeatureNotRedefinedHasNoRedefinitions() {
        val lineage = model.featureRedefinitionLineage("EXPR_GEN_LIST", "items")

        assertFalse(lineage.isRedefined)
        assertTrue(lineage.redefinitions.isEmpty())
    }

    @Test
    fun everyRedefinitionIsDeclaredInADescendantAndOverridesAFeatureOfTheSameName() {
        // all the features of all the classes of the model
        model.classDefinitions.values.forEach { bmmClass ->
            bmmClass.features.keys.forEach { name ->
                val lineage = model.featureRedefinitionLineage(bmmClass.name, name)
                lineage.depthFirst().drop(1).forEach { it ->
                    assertEquals(name, it.feature.name)
                    assertTrue(it.feature.scope in bmmClass.allDescendants, "${it.feature.scope.name} below ${bmmClass.name}")
                    assertTrue(it.feature.scope in it.redefines!!.scope.allDescendants)
                }
                assertEquals(lineage.vertices().size, lineage.depthFirst().size)
            }
        }
    }

    companion object {
        private val model: BmmModel by lazy {
            val root = File(BmmFeatureRedefinitionTest::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI()).absolutePath
            BmmRepository("featureRedefinition", root).also { it -> it.bmmCompiler.loadRepository() }
                .bmmModels.values.first { it -> it.classDefinitions.containsKey("EXPR_ABSTRACT_DONE") }
        }
    }
}
