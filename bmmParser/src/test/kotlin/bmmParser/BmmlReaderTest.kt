package org.splashform.commonReader

import org.junit.jupiter.api.Test
import org.splashform.antlr4.ReaderTestUtil
import org.splashform.bmmParser.BmmlReader
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.splashform.bmmParser.BmmlListener
import org.splashform.bmmModel.definitions.BmmDefinitions
import java.io.IOException

class BmmlReaderTest {
    /**
     * Test BMML grammar
     * @throws IOException
     */
    @Test
    @kotlin.Throws(IOException::class)
    fun testAllBmml() {
        val testRunner = ReaderTestUtil()
        testRunner.runTest(
            BmmDefinitions.BMM3_MODEL_FILE_EXTENSION,
            BmmDefinitions.BMM3_MODEL_FILE_EXTENSION,
            BmmlReader(false, false),
            BmmlListener(),
            this::class.java
        )
    }

    companion object {
        private val log: Logger = LoggerFactory.getLogger(BmmlReaderTest::class.java)
    }
}