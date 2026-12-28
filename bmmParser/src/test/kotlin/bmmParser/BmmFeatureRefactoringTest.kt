package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmRepository.BmmRepository
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The refactorings of features in memory (`BmmModel.renameFeature`, `removeFeature`): the whole
 * redefinition lineage renamed, the maps keyed by name and the caches (flat forms, clients) kept
 * right. `last_item` is declared (abstract) by EXPR_GEN_LIST and redefined by EXPR_ABSTRACT_DONE;
 * EXPR_GEN_LIST_USER and EXPR_ABSTRACT_MISSING inherit it.
 */
class BmmFeatureRefactoringTest {

    @Test
    fun aRenamingRenamesTheWholeLineageInPlaceAndTheFlatFormsCachedBefore() {
        val model = freshModel()
        val list = model.classDefinition("EXPR_GEN_LIST")
        val done = model.classDefinition("EXPR_ABSTRACT_DONE")
        val user = model.classDefinition("EXPR_GEN_LIST_USER")
        val declared = list.feature("last_item")
        val redefined = done.feature("last_item")
        val order = list.features.keys.toList()
        // the flat forms cached before the renaming
        assertTrue(user.asFlat().hasFeature("last_item"))
        assertTrue(done.asFlat().hasFeature("last_item"))

        // from a class redefining it: renamed from its original declaration
        model.renameFeature("EXPR_ABSTRACT_DONE", "last_item", "final_item")

        assertSame(declared, list.feature("final_item"))
        assertSame(redefined, done.feature("final_item"))
        assertEquals("final_item", declared.name)
        assertSame(declared, redefined.override)
        assertFalse(list.hasFeature("last_item"))
        assertEquals(order.map { it -> if (it == "last_item") "final_item" else it }, list.features.keys.toList(), "the place of the feature kept")
        listOf(list, done, user, model.classDefinition("EXPR_ABSTRACT_MISSING")).forEach { cl ->
            assertFalse(cl.asFlat().hasFeature("last_item"), cl.name)
            assertTrue(cl.asFlat().hasFeature("final_item"), cl.name)
        }
        assertSame(redefined, done.asFlat().features["final_item"])
        assertSame(declared, user.asFlat().features["final_item"])
        assertTrue(model.featureRedefinitionLineage("EXPR_GEN_LIST", "final_item").isRedefined)
        assertTrue(model.clients("EXPR_GEN_BASE").any { it -> it.feature === declared })
    }

    @Test
    fun aRenamingIsRefusedToTheNameOfAnotherFeatureOfTheLineage() {
        val model = freshModel()
        assertNotNull(model.featureRenameRefusal("EXPR_GEN_LIST_USER", "last_item", "items"))
        // a descendant's own feature: the descendant would have two features of the name
        assertEquals("EXPR_GEN_LIST_USER has a feature quantity already", model.featureRenameRefusal("EXPR_GEN_LIST", "last_item", "quantity"))
        assertNull(model.featureRenameRefusal("EXPR_GEN_LIST", "last_item", "final_item"))
        assertNotNull(model.featureRenameRefusal("EXPR_GEN_LIST", "last_item", "last_item"))
        assertFailsWith<IllegalArgumentException> { model.renameFeature("EXPR_GEN_LIST", "last_item", "items") }
        assertTrue(model.classDefinition("EXPR_GEN_LIST").hasFeature("last_item"))
    }

    @Test
    fun theRemovalOfARedefinitionLeavesTheFeatureItRedefinedInherited() {
        val model = freshModel()
        val list = model.classDefinition("EXPR_GEN_LIST")
        val done = model.classDefinition("EXPR_ABSTRACT_DONE")
        assertEquals(listOf(done), model.featureRemovalClasses("EXPR_ABSTRACT_DONE", "last_item"))
        assertSame(done.feature("last_item"), done.asFlat().features["last_item"])

        model.removeFeature("EXPR_ABSTRACT_DONE", "last_item")

        assertFalse(done.hasFeature("last_item"))
        assertSame(list.feature("last_item"), done.asFlat().features["last_item"])
        assertTrue(list.hasFeature("last_item"))
        assertFalse(model.featureRedefinitionLineage("EXPR_GEN_LIST", "last_item").isRedefined)
    }

    @Test
    fun theRemovalOfAnOriginalDeclarationRemovesItsRedefinitions() {
        val model = freshModel()
        val list = model.classDefinition("EXPR_GEN_LIST")
        val done = model.classDefinition("EXPR_ABSTRACT_DONE")
        val removed = list.feature("last_item")
        assertTrue(model.clients("EXPR_GEN_BASE").any { it -> it.feature === removed })
        assertTrue(model.classDefinition("EXPR_GEN_LIST_USER").asFlat().hasFeature("last_item"))
        assertEquals(listOf(list, done), model.featureRemovalClasses("EXPR_GEN_LIST", "last_item"))

        model.removeFeature("EXPR_GEN_LIST", "last_item")

        listOf(list, done, model.classDefinition("EXPR_GEN_LIST_USER")).forEach { cl ->
            assertFalse(cl.hasFeature("last_item"), cl.name)
            assertFalse(cl.asFlat().hasFeature("last_item"), cl.name)
        }
        assertTrue(model.clients("EXPR_GEN_BASE").none { it -> it.feature.name == "last_item" })
        assertTrue(list.hasFeature("items"))
    }

    @Test
    fun anInheritedFeatureCannotBeRemovedFromTheClassInheritingIt() {
        val model = freshModel()
        assertFailsWith<IllegalArgumentException> { model.removeFeature("EXPR_GEN_LIST_USER", "last_item") }
    }

    private fun freshModel(): BmmModel {
        val root = File(BmmFeatureRefactoringTest::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI()).absolutePath
        return BmmRepository("featureRefactoring", root).also { it -> it.bmmCompiler.loadRepository() }
            .bmmModels.values.first { it -> it.classDefinitions.containsKey("EXPR_ABSTRACT_DONE") }
    }
}
