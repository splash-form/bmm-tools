package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import java.io.File
import kotlin.test.assertEquals

/**
 * The validation of the abstract features of classes (`BmmModelValidator.validateAbstractFeatures`):
 * a class not declared abstract may have no abstract features in its flat form.
 */
class BmmAbstractFeaturesTest {

    @Test
    fun concreteClassWithAbstractFeatures() {
        assertEquals(
            listOf("class is not abstract but has abstract feature(s): 'size', 'last_item' (from EXPR_GEN_LIST)"),
            errorsOf("EXPR_ABSTRACT_MISSING")
        )
    }

    @Test
    fun abstractFeaturesRedefined() {
        assertEquals(emptyList(), errorsOf("EXPR_ABSTRACT_DONE"))
    }

    @Test
    fun abstractClassWithAbstractFeatures() {
        assertEquals(emptyList(), errorsOf("EXPR_GEN_LIST"))
        assertEquals(emptyList(), errorsOf("EXPR_GEN_LIST_USER"))
    }

    // ---- Implementation ----

    private fun errorsOf(className: String): List<String> =
        repository.items.values.flatMap { it -> it.errorReporter.statuses.values.flatten() }
            .filter { it -> it.level == LogLevel.ERROR && it.sourceArtefactPath == className }.map { it -> it.message }.distinct()

    companion object {
        private val repository: BmmRepository by lazy {
            val root = File(BmmAbstractFeaturesTest::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI()).absolutePath
            BmmRepository("abstractFeatures", root).also { it -> it.bmmCompiler.loadRepository() }
        }
    }
}
