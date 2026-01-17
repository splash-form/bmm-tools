package bmmParser

import bmmModel.metaClass.BmmClass
import org.junit.jupiter.api.Test
import org.splashform.bmmBuilder.BmmBuilderManager
import org.splashform.bmmBuilder.BmmModelAstContext
import org.splashform.bmmBuilder.BmmScanner
import java.io.File
import java.io.IOException
import kotlin.system.exitProcess

class BmmScannerTest {

    val bmmBuilderManager = BmmBuilderManager()

    /**
     * Test BmmScanner
     * @throws IOException
     */
    @Test
    @kotlin.Throws(IOException::class)
    fun testScanner() {
        val pwd = System.getProperty("user.dir")
        println("============== CWD: ${pwd} ===============")

        val rootPath = "../../../splashlang/splashlang-bmm/bmm"
        val rootDir = File(rootPath)
        if (bmmBuilderManager.scanner.validRepository(rootDir)) {

            // ----------- scan the class files in -------------
            bmmBuilderManager.scanner.scan(rootDir)

            // ----------- debug: output the file system package structure -----------
            bmmBuilderManager.bmmModelAccess.bmmModels.forEach { name, model ->
                println("============== ${model.documentation} PACKAGE STRUCTURE ===============")
                model.packages.forEach { name, pkg -> pkg.doRecursivePackages { it ->
                        println(it.toString())
                        it.classes.forEach { cl ->
                            val indent: String = "....".repeat(it.packageDepth() + 1)
                            println("$indent ${cl.name}")
                        }
                    }
                }
            }

            // ----------- build the enums -------------
            bmmBuilderManager.bmmModelBuilders.forEach { modelId, builder ->
                println("============== Process Enums for ${modelId} ===============")
                builder.phase1builder.processBmmEnums()
            }

            // ----------- build the classes -------------
            bmmBuilderManager.bmmModelBuilders.forEach { modelId, builder ->
                println("============== Process Classes for ${modelId} ===============")
                builder.phase1builder.processBmmClasses()
            }

            // ----------- Output the inheritance structure -------------
            bmmBuilderManager.bmmModelAccess.bmmModels.forEach { name, model ->
                println("============== ${model.documentation} INHERITANCE STRUCTURE ===============")
                model.doAllClasses(
                    ::outputClassLine
                )
            }

            println("============== Done ===============")
        }
    }

    private fun outputClassLine (cl: BmmClass, inhDepth: Int) {
        val indent: String = "....".repeat(inhDepth)
        println("$indent ${cl.name}")
    }

}