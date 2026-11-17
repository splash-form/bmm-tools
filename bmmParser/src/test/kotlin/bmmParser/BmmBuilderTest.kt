package bmmParser

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.junit.jupiter.api.Test
import org.splashform.bmmCompiler.BmmEnv
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.LogLevel
import org.splashform.grammarUtils.LoggerConfig
import java.io.File
import java.io.IOException

class BmmBuilderTest {

    /**
     * Test BmmScanner
     * @throws IOException
     */
    @Test
    @kotlin.Throws(IOException::class)
    fun testBuilder() {
        LoggerConfig.autoDetect(LogLevel.WARN)

        val pwd = System.getProperty("user.dir")
        println("============== CWD: ${pwd} ===============")

        // ----------- read the library -------------
        val resourceUrl = this::class.java.classLoader.getResource("bmml/pass/openEHR")
            ?: error("Resource not found")
        val rootPath: String = File(resourceUrl.toURI()).absolutePath

        val repository = BmmRepository("openEHR", rootPath)
        BmmEnv.addRepository(repository)
        repository.bmmCompiler.loadRepository()

        // ----------- debug: output the file system package structure -----------
        repository.bmmModels.forEach { name, model ->
            println("============== ${model.documentation} PACKAGE STRUCTURE ===============")
            model.doRecursivePackages { pkg ->
                println ("$pkg")
            }
        }

        // ----------- Output the inheritance structure -------------
        repository.bmmModels.forEach { name, model ->
            println("============== ${model.documentation} INHERITANCE STRUCTURE ===============")
            model.doAllClasses(::outputClassLine)
        }

        println("============== Done ===============")
    }

    private fun outputClassLine (cl: BmmClass, inhDepth: Int) {
        val indent: String = "....".repeat(inhDepth)
        println("$indent ${cl.name}")
    }

}