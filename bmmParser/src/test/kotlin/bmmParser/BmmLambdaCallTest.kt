package bmmParser

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.splashform.bmmModel.metaModel.feature.BmmFunction
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmRepository.BmmRepository
import org.splashform.elModel.expression.ElBinaryOperator
import org.splashform.elModel.reference.ElLambdaCall
import org.splashform.elModel.reference.ElReadonlyVariableRef
import org.splashform.grammarUtils.LogLevel
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A call of a routine parameter of function type, a lambda (`rmcc (a, b)`, of `rmcc: (String,
 * String) -> Boolean`): an [ElLambdaCall] of the parameter, of the result type of its signature.
 * The test class is `EXPR_LAMBDA`.
 */
class BmmLambdaCallTest {

    // ---- Calls ----

    @Test
    fun callOfAParameterOfFunctionType() {
        // result_valid: Result = (a = b ∨ rmcc (a, b))
        val conforms = assertIs<BmmFunction>(model.classDefinitions["EXPR_LAMBDA"]!!.features["conforms"])
        val equality = assertIs<ElBinaryOperator>(conforms.postConditions.single().expression)
        val call = assertIs<ElLambdaCall>(assertIs<ElBinaryOperator>(equality.rightOperand).rightOperand)
        assertTrue(call.isResolved)
        assertEquals("rmcc", call.name)
        assertSame<Any?>(conforms.parameters["rmcc"], assertIs<ElReadonlyVariableRef>(call.variable).definition)
        assertEquals("Boolean", call.evalType().typeName)
        assertEquals(listOf("a", "b"), call.args.items.map { it -> it.item.toString() })
        assertTrue(equality.isResolved)
    }

    @Test
    fun noErrorsOrWarnings() {
        assertEquals(emptyList(), statusesOf(repository, "EXPR_LAMBDA"))
    }

    // ---- Errors ----

    @Test
    fun errorsInCalls(@TempDir dir: File) {
        File(sourceRoot).copyRecursively(dir)
        File(dir, "bmm/test/org.openehr/test_pkg/EXPR_LAMBDA_BAD.bmml").writeText(
            """
            |import org.openehr:representation;
            |
            |class EXPR_LAMBDA_BAD
            |
            |feature_group ("comparison")
            |
            |    func conforms (a: String, n: Integer, rmcc: (String, String) -> Boolean) : Boolean
            |        post_cond
            |            too_few: rmcc (a);
            |            wrong_type: rmcc (a, n);
            |            not_function: a (n);
            |        ;
            |
            |end
            |""".trimMargin()
        )
        val repo = BmmRepository("lambdaErrors", dir.absolutePath).also { it -> it.bmmCompiler.loadRepository() }
        assertEquals(setOf(
            "lambda 'rmcc' of type (String, String) -> Boolean takes 2 argument(s), not 1",
            "argument 2 of lambda 'rmcc' is of type Integer, which does not conform to String",
            "'a' is of type String, not a function type"
        ), statusesOf(repo, "EXPR_LAMBDA_BAD").toSet())
    }

    // ---- Implementation ----

    /** The messages of the errors and warnings of [className] in [repo]. */
    private fun statusesOf(repo: BmmRepository, className: String): List<String> =
        repo.items.values.flatMap { it -> it.errorReporter.statuses.values.flatten() }
            .filter { it -> it.level in setOf(LogLevel.ERROR, LogLevel.WARN) && it.sourceArtefactPath == className }
            .map { it -> it.message }
            .distinct()

    companion object {
        private val sourceRoot: String by lazy {
            File(BmmLambdaCallTest::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI()).absolutePath
        }

        private val repository: BmmRepository by lazy {
            BmmRepository("lambdaCall", sourceRoot).also { it -> it.bmmCompiler.loadRepository() }
        }

        private val model: BmmModel by lazy {
            repository.bmmModels.values.first { it -> it.classDefinitions.containsKey("EXPR_LAMBDA") }
        }
    }
}
