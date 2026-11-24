package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumerationInteger
import org.splashform.bmmRepository.BmmRepository
import org.splashform.elModel.expression.ElBinaryOperator
import org.splashform.grammarUtils.LogLevel
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * An enumeration with feature groups after its values (the test enumeration `EXPR_ENUM`): its
 * features are built as those of a class, in pass 1, and their expressions in pass 2; and the
 * classes built after it are not affected.
 */
class BmmEnumerationFeaturesTest {

    @Test
    fun featuresAfterTheValues() {
        val model = repository.bmmModels.values.first { it -> it.classDefinitions.containsKey("EXPR_ENUM") }
        val enumeration = assertIs<BmmEnumerationInteger>(model.classDefinitions["EXPR_ENUM"])
        assertEquals(listOf("ee_first", "ee_second"), enumeration.itemNames)
        assertEquals(listOf("validation"), enumeration.featureGroups.keys.toList())

        val validValue = assertIs<BmmFunction>(enumeration.features["valid_value"])
        assertTrue("True if `v` is a valid value." in validValue.documentation, validValue.documentation)
        assertSame(enumeration, validValue.scope)
        assertEquals(listOf("v"), validValue.parameters.keys.toList())

        val post = assertIs<ElBinaryOperator>(validValue.postConditions.single().expression)
        assertTrue(post.isResolved)

        // the classes after it are built
        assertTrue(model.classDefinitions["EXPR_OPS"]!!.features.isNotEmpty())
    }

    @Test
    fun noErrorsNorWarnings() {
        val statuses = repository.items.values.flatMap { it -> it.errorReporter.statuses.values.flatten() }
            .filter { it -> it.sourceArtefactPath == "EXPR_ENUM" && it.level in setOf(LogLevel.ERROR, LogLevel.WARN) }
        assertEquals(emptyList(), statuses.map { it -> it.message })
    }

    companion object {
        private val repository: BmmRepository by lazy {
            val path = File(BmmEnumerationFeaturesTest::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI()).absolutePath
            BmmRepository("exprEnum", path).also { it -> it.bmmCompiler.loadRepository() }
        }
    }
}
