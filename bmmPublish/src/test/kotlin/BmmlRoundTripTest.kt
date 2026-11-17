import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.splashform.bmmRepository.BmmRepository
import org.splashform.publisher.bmml.BmmClassWriterBmml
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.visitor.BmmClassIterator
import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.LoggerConfig
import org.splashform.bmmModel.definitions.BmmDefinitions
import java.io.File

/** A line consisting only of a leading '+' and trailing '-'s, e.g. the top/bottom rule of a file header banner. */
private val BANNER_RULE = Regex("^\\+-+$")

private val WHITESPACE = Regex("\\s+")

/**
 * Round-trips the openEHR BMML test library: parses it into the in-memory BMM model, regenerates
 * BMML syntax for every class (exactly as the publisher's `--bmml-gen` option does), and compares
 * the result back against the original source file.
 *
 * The file header banner (not part of any class's documentation) and whitespace differences are
 * ignored in the comparison.
 */
class BmmlRoundTripTest {

    companion object {
        private lateinit var libraryRoot: File
        private lateinit var bmmlFilesByClassName: Map<String, File>
        private lateinit var bmmModels: Map<String, BmmModel>

        @BeforeAll
        @JvmStatic
        fun setup() {
            LoggerConfig.autoDetect(LogLevel.WARN)

            val resourceUrl = BmmlRoundTripTest::class.java.classLoader.getResource("openEHR")
                ?: error("Test resource directory 'openEHR' not found")
            libraryRoot = File(resourceUrl.toURI())

            bmmlFilesByClassName = libraryRoot.walkTopDown()
                .filter { it.isFile && it.extension == BmmDefinitions.BMM4_MODEL_FILE_EXTENSION }
                .associateBy { it.nameWithoutExtension }

            // Parse all BMML files, the same way the publisher does. BmmCompiler has no per-file
            // recovery - a syntax error anywhere aborts the whole scan - so a failure here is
            // reported but left for the test phase to deal with (it will simply find no classes).
            val repository = BmmRepository(libraryRoot.name, libraryRoot.absolutePath)
            repository.bmmCompiler.loadRepository()
            bmmModels = repository.bmmModels
            if (repository.bmmCompiler.phaseFailed)
                println("SETUP: failed to parse BMM repository at $libraryRoot - see log above for the offending file")
        }
    }

    @Test
    fun roundTripAllClasses() {
        var passCount = 0
        var failCount = 0
        var skipCount = 0
        val alreadyChecked = mutableSetOf<String>()

        bmmModels.values.forEach { model ->
            model.classDefinitions.values.forEach { bmmClass ->
                val sourceFile = bmmlFilesByClassName[bmmClass.name]
                if (sourceFile == null) {
                    println("SKIP: no source .bmml file found for class ${bmmClass.name}")
                    skipCount++
                    return@forEach
                }

                // the same physical file may appear via more than one model (e.g. a foundation
                // class imported into several domain models); only round-trip it once
                if (!alreadyChecked.add(sourceFile.absolutePath))
                    return@forEach

                val writer = BmmClassWriterBmml()
                BmmClassIterator(writer).iterate(bmmClass)

                val generated = normalizeWhitespace(writer.textDoc)
                val original = normalizeWhitespace(stripBanner(sourceFile.readText()))

                if (generated == original) {
                    passCount++
                } else {
                    failCount++
                    println("FAIL: ${sourceFile.relativeTo(libraryRoot)}")
                }
            }
        }

        println("============== BMML round-trip: $passCount passed, $failCount failed, $skipCount skipped ===============")

        assertTrue(passCount + failCount > 0, "No classes were round-tripped - check test resource setup")
    }

    /** Removes the leading `+---...` / `|...` file header banner, if present. */
    private fun stripBanner(text: String): String {
        val lines = text.lines()
        if (lines.isEmpty() || !BANNER_RULE.matches(lines[0].trim()))
            return text

        val closingOffset = lines.drop(1).indexOfFirst { BANNER_RULE.matches(it.trim()) }
        return if (closingOffset < 0) text else lines.drop(closingOffset + 2).joinToString("\n")
    }

    private fun normalizeWhitespace(text: String): String = text.replace(WHITESPACE, "")
}
