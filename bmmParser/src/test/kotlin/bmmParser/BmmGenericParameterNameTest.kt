package bmmParser

import org.antlr.v4.kotlinruntime.CharStreams
import org.junit.jupiter.api.Test
import org.splashform.bmmModel.definitions.BmmDefinitions
import org.splashform.bmmParser.BmmlListener
import org.splashform.bmmParser.BmmlReader
import org.splashform.bmmParser.generated.BmmlLexer
import org.splashform.bmmParser.generated.BmmlLexer.Tokens as BmmlTokens
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/**
 * A generic parameter (or any type name) that could be the start of a duration constraint pattern
 * of cADL or an ISO 8601 duration (`P`, imported into BMML through EL), e.g.
 * `class Event_wait<P:Event>`: an identifier, as a bare `P` is neither; the duration patterns and
 * durations themselves are as before.
 */
class BmmGenericParameterNameTest {

    @Test
    fun aGenericParameterPIsAnIdentifier() {
        val reader = BmmlReader(false, false)
        reader.read(
            CharStreams.fromString(
                """
                class Event_wait<P:Any>

                feature_group ("attributes")

                    prop event : P ;

                end
                """.trimIndent()
            ),
            BmmDefinitions.BMM4_MODEL_FILE_EXTENSION, 0, BmmlListener()
        )
        assertFalse(reader.errors.hasErrors(), reader.errors.errors().joinToString { it -> it.qualifiedMessage() })
    }

    @Test
    fun theDurationPatternsStillHaveAUnit() {
        fun tokenType(text: String): Int = BmmlLexer(CharStreams.fromString(text)).allTokens.single().type
        assertEquals(BmmlTokens.UC_ID, tokenType("P"))
        listOf("PD", "PWD", "PYMWD", "PTH", "PDTHMS", "PYT").forEach { it -> assertEquals(BmmlTokens.DURATION_CONSTRAINT_PATTERN, tokenType(it), it) }
        listOf("P1D", "P2Y3M", "-P1W", "PT1H", "PT0.5S", "P1DT2H30M", "P1DT").forEach { it -> assertEquals(BmmlTokens.ISO8601_DURATION, tokenType(it), it) }
    }
}
