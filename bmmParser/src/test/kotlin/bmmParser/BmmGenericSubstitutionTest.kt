package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmModel.metaModel.feature.BmmAbstractProperty
import org.splashform.bmmModel.metaModel.feature.BmmFunction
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
 * constraint, or of `Any` if it has none; a parameter stating no constraint, given to a generic
 * parent, has the constraint of the parent's parameter; parameters are substituted at any depth in
 * the types of features (`List<VERSION<T>>`).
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

    @Test
    fun parametersInsideTheTypesOfFeatures() {
        // EXPR_GEN_LIST_USER is_a EXPR_GEN_LIST<DV_QUANTITY>, whose items: List<EXPR_GEN_BASE<T>>,
        // first_item: EXPR_GEN_BASE<T>, has_item (i: EXPR_GEN_BASE<T>), abstract last_item: EXPR_GEN_BASE<T>
        val user = model.classDefinitions["EXPR_GEN_LIST_USER"]!!
        val features = user.type.flatFeatures
        assertEquals("List<EXPR_GEN_BASE<DV_QUANTITY>>", features["items"]!!.bmmType.typeName)
        assertEquals("EXPR_GEN_BASE<DV_QUANTITY>", features["first_item"]!!.bmmType.typeName)
        assertEquals("EXPR_GEN_BASE<DV_QUANTITY>", assertIs<BmmFunction>(features["has_item"]).parameters["i"]!!.bmmType.typeName)
        assertEquals("EXPR_GEN_BASE<DV_QUANTITY>", assertIs<BmmAbstractProperty>(features["last_item"]).bmmType.typeName)

        // in EXPR_GEN_LIST itself, unchanged
        assertEquals("List<EXPR_GEN_BASE<T>>", model.classDefinitions["EXPR_GEN_LIST"]!!.features["items"]!!.bmmType.typeName)

        // features of DV_QUANTITY through them, in a ∀ and through List.first
        assertEquals(emptyList(), errorsOf("EXPR_GEN_LIST_USER"))
        listOf("same_magnitude", "first_magnitude", "last_magnitude").forEach { it ->
            assertTrue(assertIs<ElBinaryOperator>(user.invariants[it]!!.expression.let { expr -> (expr as? ElFunctionCall)?.agent?.closedArgs?.items?.single()?.item ?: expr }).isResolved, it)
        }
    }

    // ---- Inherited constraints ----

    @Test
    fun parameterInheritsTheConstraintOfItsParent() {
        // class EXPR_GEN_SUB<T> is_a EXPR_GEN_BASE<T>, with EXPR_GEN_BASE<T: DV_ORDERED>
        val sub = model.classDefinitions["EXPR_GEN_SUB"] as BmmGenericClass
        val t = sub.genericParameters["T"]!!
        assertEquals(null, t.typeConstraint)
        assertSame((model.classDefinitions["EXPR_GEN_BASE"] as BmmGenericClass).genericParameters["T"], t.inheritancePrecursor)
        assertEquals("DV_ORDERED", t.effectiveType.typeName)
        assertEquals("T", t.typeSignature)

        // its features, and those inherited, are of it
        listOf("item_simple", "other_simple").forEach { it ->
            assertEquals("DV_ORDERED", assertIs<ElFunctionCall>(sub.invariants[it]!!.expression).agent.functionDefinition?.scope?.name, it)
        }
        assertEquals(emptyList(), errorsOf("EXPR_GEN_SUB"))
    }

    @Test
    fun statedConstraintMustConform() {
        // class EXPR_GEN_BAD<T: DV_TEXT> is_a EXPR_GEN_BASE<T>
        val bad = model.classDefinitions["EXPR_GEN_BAD"] as BmmGenericClass
        assertEquals("DV_TEXT", bad.genericParameters["T"]!!.effectiveType.typeName)
        assertEquals(listOf("generic parameter T of inheritance parent EXPR_GEN_BASE<T> does not conform to T:DV_ORDERED"), errorsOf("EXPR_GEN_BAD"))
    }

    // ---- Expressions ----

    @Test
    fun invariantsResolve() {
        val bmmClass = model.classDefinitions["EXPR_GEN_RANGE"]!!
        val lowerSimple = assertIs<ElBinaryOperator>(bmmClass.invariants["lower_simple"]!!.expression)
        assertTrue(lowerSimple.isResolved)
        val itemSimple = assertIs<ElFunctionCall>(bmmClass.invariants["item_simple"]!!.expression)
        assertEquals("DV_ORDERED", itemSimple.agent.functionDefinition?.scope?.name)

        assertEquals(emptyList(), errorsOf("EXPR_GEN_RANGE"))
    }

    // ---- Implementation ----

    /** The messages of the errors of [className]. */
    private fun errorsOf(className: String): List<String> =
        repository.items.values.flatMap { it -> it.errorReporter.statuses.values.flatten() }
            .filter { it -> it.level == LogLevel.ERROR && it.sourceArtefactPath == className }.map { it -> it.message }.distinct()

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
