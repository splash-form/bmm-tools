package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmRepository.BmmRepository
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The clients of a class ([BmmModel.clients]): the features whose types refer to it, directly,
 * through generic parameters, or through the constrainer types of open generic parameters.
 */
class BmmClientsTest {

    @Test
    fun clientsThroughTypesGenericsAndParameters() {
        val clients = clients("CAR")
        assertTrue(listOf("EXPR_REFS.car", "EXPR_REFS.cars", "EXPR_REFS.has_car").all { it -> it in clients }, clients.toString())
        // the classes' own features only: EXPR_SUPER inherits them from EXPR_REFS
        assertTrue(clients.none { it -> it.startsWith("EXPR_SUPER.") }, clients.toString())
    }

    @Test
    fun clientsThroughConstrainersOfOpenParameters() {
        // EXPR_GEN_BASE<T: DV_ORDERED>.item: T; EXPR_GEN_LIST<T: DV_ORDERED>.items: List<EXPR_GEN_BASE<T>>
        val clients = clients("DV_ORDERED")
        assertTrue(listOf("EXPR_GEN_BASE.item", "EXPR_GEN_LIST.items", "EXPR_GEN_LIST.first_item").all { it -> it in clients }, clients.toString())
        assertTrue("EXPR_GEN_LIST.items" in clients("EXPR_GEN_BASE"))
    }

    @Test
    fun propertiesOnlyAndBuiltin() {
        assertTrue("EXPR_REFS.has_car" !in clients("CAR", propertiesOnly = true))
        // List<CAR> is a client of List, a built-in class: its own features refer to Integer
        val integerClients = clients("Integer", includeBuiltin = true)
        assertTrue(integerClients.any { it -> it.startsWith("List.") || it.startsWith("Container.") || it.startsWith("String.") }, integerClients.toString())
        assertEquals(emptyList(), clients("Integer").filter { it -> it.startsWith("String.") || it.startsWith("Container.") })
    }

    private fun clients(className: String, propertiesOnly: Boolean = false, includeBuiltin: Boolean = false): List<String> =
        model.clients(className, propertiesOnly, includeBuiltin).map { it -> "${it.client.name}.${it.feature.name}" }

    companion object {
        private val model: BmmModel by lazy {
            val root = File(BmmClientsTest::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI()).absolutePath
            BmmRepository("clients", root).also { it -> it.bmmCompiler.loadRepository() }
                .bmmModels.values.first { it -> it.classDefinitions.containsKey("EXPR_REFS") }
        }
    }
}
