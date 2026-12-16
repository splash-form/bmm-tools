package org.splashform.bmmLanguage

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BmmlLanguageTest {

    // ---- Tokens ----

    @Test
    fun testCategories() {
        val text = """
            |+---------------------------------------------
            ||    description:: test
            |+---------------------------------------------
            |
            |import org.openehr:representation;
            |
            ||
            || Documentation.
            ||
            |abstract class C_OBJECT
            |    is_a ARCHETYPE_CONSTRAINT
            |
            |feature_group ("access")
            |
            |    prop node_id :? List<String> ;
            |    func depth : Integer
            |        do
            |            Result := 1 + 2.5; || a comment
            |        ;
            |end
            |""".trimMargin()
        val categories = BmmlTokenizer.tokens(text).associate { it -> text.substring(it.start, it.end).trim() to it.category }

        assertEquals(BmmlTokenCategory.NOTICE, categories["|    description:: test"])
        assertEquals(BmmlTokenCategory.KEYWORD, categories["import"])
        assertEquals(BmmlTokenCategory.COMMENT, categories["| Documentation."])
        assertEquals(BmmlTokenCategory.KEYWORD, categories["abstract"])
        assertEquals(BmmlTokenCategory.CLASS_NAME_DECL, categories["C_OBJECT"])
        assertEquals(BmmlTokenCategory.TYPE, categories["ARCHETYPE_CONSTRAINT"])
        assertEquals(BmmlTokenCategory.FEATURE_GROUP_NAME, categories["\"access\""])
        assertEquals(BmmlTokenCategory.FEATURE_NAME_DECL, categories["node_id"])
        assertEquals(BmmlTokenCategory.PUNCTUATION, categories[":?"])
        assertEquals(BmmlTokenCategory.TYPE, categories["String"])
        assertEquals(BmmlTokenCategory.FEATURE_NAME_DECL, categories["depth"])
        assertEquals(BmmlTokenCategory.KEYWORD, categories["Result"])
        assertEquals(BmmlTokenCategory.OPERATOR, categories[":="])
        assertEquals(BmmlTokenCategory.NUMBER, categories["2.5"])
        assertEquals(BmmlTokenCategory.COMMENT, categories["|| a comment"])
        assertEquals(BmmlTokenCategory.KEYWORD, categories["end"])
    }

    @Test
    fun testKeywordsAsNames() {
        val text = """
            |class C
            |    prop values : List<String> ;
            |    prop alias : String ;
            |    func matches (s: String) : Boolean = True ;
            |    func cardinality : Integer = values.count ;
            |    func occurrences : Integer
            |        do
            |            assert (cardinality() > 0, "empty") ;
            |            Result := self.existence + matches(alias) ;
            |        ;
            |    func check : Boolean = for_all v : values ¦ v matches {/x/} ;
            |end
            |""".trimMargin()
        val tokens = BmmlTokenizer.tokens(text)
        fun categoriesOf(name: String): List<BmmlTokenCategory> =
            tokens.filter { it -> text.substring(it.start, it.end) == name }.map { it -> it.category }

        assertEquals(listOf(BmmlTokenCategory.FEATURE_NAME_DECL, BmmlTokenCategory.KEYWORD, BmmlTokenCategory.KEYWORD), categoriesOf("values"))
        assertEquals(listOf(BmmlTokenCategory.FEATURE_NAME_DECL, BmmlTokenCategory.KEYWORD), categoriesOf("alias"))
        assertEquals(listOf(BmmlTokenCategory.FEATURE_NAME_DECL, BmmlTokenCategory.IDENTIFIER, BmmlTokenCategory.KEYWORD), categoriesOf("matches"))
        assertEquals(listOf(BmmlTokenCategory.FEATURE_NAME_DECL, BmmlTokenCategory.IDENTIFIER), categoriesOf("cardinality"))
        assertEquals(listOf(BmmlTokenCategory.FEATURE_NAME_DECL), categoriesOf("occurrences"))
        assertEquals(listOf(BmmlTokenCategory.IDENTIFIER), categoriesOf("existence"))
        assertEquals(listOf(BmmlTokenCategory.KEYWORD), categoriesOf("assert"))
        assertEquals(listOf(BmmlTokenCategory.KEYWORD), categoriesOf("for_all"))
    }

    @Test
    fun testTokensDoNotOverlap() {
        val text = "class A\n    prop x : Integer ;\nend\n"
        val tokens = BmmlTokenizer.tokens(text)
        tokens.zipWithNext().forEach { (a, b) -> assertTrue(a.end <= b.start, "$a overlaps $b") }
        assertTrue(tokens.all { it -> it.start < it.end && it.end <= text.length })
    }

    @Test
    fun testBadCharacters() {
        val text = "class A\n    prop x # @ : Integer ;\nend\n"
        val bad = BmmlTokenizer.tokens(text).filter { it -> it.category == BmmlTokenCategory.BAD_CHARACTER }
        assertTrue(bad.any { it -> text.substring(it.start, it.end) == "@" }, "bad: $bad")
    }

    @Test
    fun testOffsetsWithCharactersOutsideBmp() {
        val text = "class A\n    prop x : Integer ; || 😀 smile\n    prop y : Real ;\nend\n"
        val real = BmmlTokenizer.tokens(text).single { it -> it.category == BmmlTokenCategory.TYPE && text.substring(it.start, it.end) == "Real" }
        assertEquals(text.indexOf("Real"), real.start)
    }

    @Test
    fun testKeywords() {
        assertTrue(BmmlTokenizer.keywords.containsAll(listOf("class", "prop", "func", "is_a", "feature_group", "end", "Result")))
        assertTrue(BmmlTokenizer.keywords.none { it -> it.any { ch -> !ch.isLetter() && ch != '_' } })
    }

    // ---- Completion ----

    @Test
    fun testTypeSites() {
        listOf(
            "class A\n    prop x : Str",
            "class A\n    prop x :? Str",
            "class A\n    is_a Str",
            "class A\n    is_a B, Str",
            "class A\n    prop x : Hash<Integer, Str",
            "class A\n    func f (a: Str",
            "class A\n    func f (a: Integer, b: Str",
            "class A\n    func f (a: Integer): Str",
            "class A\n    prop x : "
        ).forEach { text ->
            assertEquals(BmmlCompletionContext.TYPE, BmmlCompletion.site(text, text.length).context, text)
        }
    }

    @Test
    fun testOtherSites() {
        mapOf(
            "class A\n    prop x : Integer ;\n    pr" to BmmlCompletionContext.GENERAL,
            "class A\n    func f : Boolean\n        post_cond\n            tag: Res" to BmmlCompletionContext.GENERAL,
            "class A\n    func f : Boolean\n        do\n            Result := a < b" to BmmlCompletionContext.GENERAL,
            "class A\n    func f : Boolean\n        do\n            Result := x.ab" to BmmlCompletionContext.NONE,
            "|\n| Some doc Str" to BmmlCompletionContext.NONE,
            "class A\n    |\n    | Some doc Str" to BmmlCompletionContext.NONE,
            "class A\nfeature_group (\"acc" to BmmlCompletionContext.NONE,
            "class A\n    prop x : Integer ; || comm" to BmmlCompletionContext.NONE
        ).forEach { (text, context) ->
            assertEquals(context, BmmlCompletion.site(text, text.length).context, text)
        }
    }

    @Test
    fun testSitePrefix() {
        val text = "class A\n    prop x : Str ;"
        val caret = text.indexOf("Str") + 3
        val site = BmmlCompletion.site(text, caret)
        assertEquals(BmmlCompletionSite(text.indexOf("Str"), "Str", BmmlCompletionContext.TYPE), site)
    }

    @Test
    fun testItems() {
        val types = listOf("Integer", "String", "Hash", "BIG_STRING")
        val features = listOf("description", "is_prohibited")

        val typeItems = BmmlCompletion.items(BmmlCompletionSite(0, "str", BmmlCompletionContext.TYPE), types, features)
        assertEquals(listOf("String", "BIG_STRING"), typeItems.map { it -> it.text })

        val allTypes = BmmlCompletion.items(BmmlCompletionSite(0, "", BmmlCompletionContext.TYPE), types, features)
        assertEquals(types, allTypes.map { it -> it.text })

        val general = BmmlCompletion.items(BmmlCompletionSite(0, "pr", BmmlCompletionContext.GENERAL), types, features)
        assertEquals(listOf("pre_cond", "proc", "prop"), general.takeWhile { it -> it.kind == BmmlCompletionKind.KEYWORD }.map { it -> it.text })
        assertTrue(general.any { it -> it.text == "is_prohibited" && it.kind == BmmlCompletionKind.FEATURE })

        assertTrue(BmmlCompletion.items(BmmlCompletionSite(0, "", BmmlCompletionContext.GENERAL), types, features).isEmpty())
        assertTrue(BmmlCompletion.items(BmmlCompletionSite(0, "String", BmmlCompletionContext.TYPE), types, features).none { it -> it.text == "String" })
    }
}
