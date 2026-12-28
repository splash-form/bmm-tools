package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmLanguage.BmmlFeatureDeclarations
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * The declarations of the features of BMML texts (`BmmlFeatureDeclarations`): the spans of their
 * names, and those removing them (with their documentation; the whole group if its only feature).
 */
class BmmlFeatureDeclarationsTest {

    private val text = """
        |class SAMPLE

        |feature_group ("data")

        |    |
        |    | The first.
        |    |
        |    prop first: String ;

        |    |
        |    | Less than, with a precondition.
        |    |
        |    func less_than (other: SAMPLE): Boolean
        |        pre_cond
        |            comparable: other.first = first;
        |        ;

        |    prop last: String ;

        |feature_group ("constants")

        |    const Max_size: Integer = 10 ;

        |end
        |""".trimMargin()

    @Test
    fun theNamesOfTheFeaturesDeclaredAreFoundWhateverTheirKind() {
        val declarations = BmmlFeatureDeclarations.of(text)!!
        assertEquals(listOf("first", "less_than", "last", "Max_size"), declarations.map { it -> it.name })
        declarations.forEach { it -> assertEquals(it.name, text.substring(it.nameStart, it.nameEnd)) }
    }

    @Test
    fun aRemovalTakesTheDeclarationWithItsDocumentationAndOneBlankLine() {
        val routine = BmmlFeatureDeclarations.of(text)!!.single { it -> it.name == "less_than" }
        val removed = text.removeRange(routine.removeStart, routine.removeEnd)
        assertEquals(
            """
            |class SAMPLE

            |feature_group ("data")

            |    |
            |    | The first.
            |    |
            |    prop first: String ;

            |    prop last: String ;

            |feature_group ("constants")

            |    const Max_size: Integer = 10 ;

            |end
            |""".trimMargin(),
            removed
        )
    }

    @Test
    fun theRemovalOfTheOnlyFeatureOfAGroupTakesTheGroup() {
        val constant = BmmlFeatureDeclarations.of(text)!!.single { it -> it.name == "Max_size" }
        val removed = text.removeRange(constant.removeStart, constant.removeEnd)
        assertEquals(text.substringBefore("feature_group (\"constants\")") + "end\n", removed)
    }

    @Test
    fun aTextWithSyntaxErrorsHasNoDeclarations() {
        assertNull(BmmlFeatureDeclarations.of(text.replace("prop last: String ;", "prop last String ;")))
    }
}
