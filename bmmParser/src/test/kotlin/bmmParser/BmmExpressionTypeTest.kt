package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import java.io.File
import kotlin.test.assertEquals

/**
 * The type checks of assertions, by the validator of a model (`BmmModelValidator`), once their
 * names and operators are resolved: the test class `EXPR_TYPES`, whose first invariants (and
 * routine assertions) are well typed, and each of the others has a mismatch of one kind.
 */
class BmmExpressionTypeTest {

    @Test
    fun mismatchesWarnedOnceEach() {
        assertEquals(
            listOf(
                "assertion 'not_boolean' is of type Integer, not Boolean",
                "argument 1 of 'has_car' is of type String, which does not conform to CAR",
                "argument 1 of 'has' is of type String, which does not conform to CAR",
                "argument 1 of operator '<' is of type String, which does not conform to Integer",
                "operands of '=' are of types CAR and String, neither conforming to the other",
                "body of 'for_all' over 'cars' is of type Integer, not Boolean"
            ),
            warnings
        )
    }

    companion object {
        private val repository: BmmRepository by lazy {
            val path = File(BmmExpressionTypeTest::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI()).absolutePath
            BmmRepository("exprTypes", path).also { it -> it.bmmCompiler.loadRepository() }
        }

        /** The warnings on `EXPR_TYPES`, once each (each model importing it validates it), in source order. */
        private val warnings: List<String> by lazy {
            repository.items.values.flatMap { it -> it.errorReporter.statuses.values.flatten() }
                .filter { it -> it.level == LogLevel.WARN && it.sourceArtefactPath == "EXPR_TYPES" }
                .sortedBy { it -> it.sourceLine }
                .map { it -> it.message }
                .distinct()
        }
    }
}
