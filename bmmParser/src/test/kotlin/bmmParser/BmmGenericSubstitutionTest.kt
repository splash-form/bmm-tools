package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.metaClass.BmmGenericClass
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.metaModel.type.BmmParameterType
import org.splashform.bmmRepository.BmmRepository
import org.splashform.elModel.ElFunctionCall
import org.splashform.elModel.expression.ElBinaryOperator
import org.splashform.grammarUtils.LogLevel
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The features of a type have the generic parameters of the classes declaring them substituted,
 * through its ancestry: `lower`, declared `T` in `Interval<T: Ordered>`, is of the `T` of
 * `DV_INTERVAL<T: DV_ORDERED>` (which inherits `Interval<T>`), and in `DV_INTERVAL<T>` in a class
 * `C<T: DV_ORDERED>`, of the `T` of `C`; features of a parameter type are those of its
 * constraint, or of `Any` if it has none.
 */
class BmmGenericSubstitutionTest {

    // ---- Types of features ----

    @Test
    fun inheritedFeatureOfTheParameterOfTheClass() {
        val interval = model.classDefinitions["DV_INTERVAL"] as BmmGenericClass
        val lower = assertIs<BmmParameterType>(interval.type.flatFeatures["lower"]!!.bmmType)
        assertSame(interval.genericParameters["T"], lower)
        assertEquals("DV_ORDERED", lower.effectiveType.typeName)
    }

    @Test
    fun featureOfTheParameterOfAnEnclosingClass() {
        val range = model.classDefinitions["EXPR_GEN_RANGE"] as BmmGenericClass
        val lower = assertIs<BmmParameterType>(range.features["range"]!!.bmmType.flatFeatures["lower"]!!.bmmType)
        assertSame(range.genericParameters["T"], lower)
        assertTrue("is_simple" in lower.flatFeatures)
    }

    @Test
    fun unconstrainedParameterHasTheFeaturesOfAny() {
        // REFERENCE_RANGE<T> here (unlike openEHR's), with its range: DV_INTERVAL<T>
        val range = model.classDefinitions["REFERENCE_RANGE"] as BmmGenericClass
        val lower = assertIs<BmmParameterType>(range.features["range"]!!.bmmType.flatFeatures["lower"]!!.bmmType)
        assertSame(range.genericParameters["T"], lower)
        assertEquals("Any", lower.effectiveType.typeName)
        assertTrue("is_simple" !in lower.flatFeatures)
    }

    // ---- Expressions ----

    @Test
    fun invariantsResolve() {
        val bmmClass = model.classDefinitions["EXPR_GEN_RANGE"]!!
        val lowerSimple = assertIs<ElBinaryOperator>(bmmClass.invariants["lower_simple"]!!.expression)
        assertTrue(lowerSimple.isResolved)
        val itemSimple = assertIs<ElFunctionCall>(bmmClass.invariants["item_simple"]!!.expression)
        assertEquals("DV_ORDERED", itemSimple.agent.functionDefinition?.scope?.name)

        val errors = repository.items.values.flatMap { it -> it.errorReporter.statuses.values.flatten() }
            .filter { it -> it.level == LogLevel.ERROR && it.sourceArtefactPath == "EXPR_GEN_RANGE" }.map { it -> it.message }
        assertEquals(emptyList(), errors)
    }

    // ---- Implementation ----

    companion object {
        private val repository: BmmRepository by lazy {
            val root = File(BmmGenericSubstitutionTest::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI()).absolutePath
            BmmRepository("genericSubstitution", root).also { it -> it.bmmCompiler.loadRepository() }
        }

        private val model: BmmModel by lazy {
            repository.bmmModels.values.first { it -> it.classDefinitions.containsKey("EXPR_GEN_RANGE") }
        }
    }
}
