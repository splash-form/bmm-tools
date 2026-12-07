import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.splashform.bmmRepository.BmmRepository
import org.splashform.stringEvaluator.BmmStringEvaluator
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Checks [BmmStringEvaluator] on the openEHR BMM models (the sibling checkout
 * `~/openEHR/openehr-bmm`, skipped if absent): the `as_string` functions, defined by statements
 * (`Result := ...`), through a function of a property and a constant of another class.
 */
class BmmStringEvaluatorTest {

    @Test
    fun asStringOfOpenehrValues() {
        val path = File(System.getProperty("user.home"), "openEHR/openehr-bmm")
        if (!path.isDirectory)
            return
        val repository = BmmRepository("string-evaluator-openehr", path.path)
        repository.bmmCompiler.loadRepository()
        val model = repository.bmmModels.values.first { it -> it.hasClassDefinition("CODE_PHRASE") }
        val evaluator = BmmStringEvaluator(model)

        val code = JsonObject(mapOf("terminology_id" to JsonObject(mapOf("value" to JsonPrimitive("local"))), "code_string" to JsonPrimitive("at1")))
        assertEquals("local::at1", evaluator.asString(code, model.classDefinition("CODE_PHRASE")))
        assertEquals("SNOMED-CT", evaluator.asString(JsonObject(mapOf("value" to JsonPrimitive("SNOMED-CT"))), model.classDefinition("TERMINOLOGY_ID")))
        // a value missing: none
        assertNull(evaluator.asString(JsonObject(mapOf("code_string" to JsonPrimitive("at1"))), model.classDefinition("CODE_PHRASE")))
    }
}
