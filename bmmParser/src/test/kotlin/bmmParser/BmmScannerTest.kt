package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmBuilder.BmmBuilderManager
import org.splashform.bmmBuilder.BmmModelAstContext
import org.splashform.bmmBuilder.BmmScanner
import java.io.File
import java.io.IOException

class BmmScannerTest {

    val bmmBuilderManager = BmmBuilderManager()

    /**
     * Test BmmScanner
     * @throws IOException
     */
    @Test
    @kotlin.Throws(IOException::class)
    fun testScanner() {
        val rootPath = "/home/thomas/SPLASH/splashlang/splashlang-bmm/bmm"
        val rootDir = File(rootPath)
        if (bmmBuilderManager.scanner.validRepository(rootDir)) {
            bmmBuilderManager.scanner.scan(rootDir)

            bmmBuilderManager.bmmModelAccess.bmmModels.forEach { name, model ->
                println("============== MODEL ${model.documentation} ===============")
                model.packages.forEach { name, pkg -> pkg.doRecursivePackages { it ->
                        println(it.toString())
                        it.classes.forEach { cl ->
                            val indent: String = "....".repeat(it.packageDepth() + 1)
                            println("$indent ${cl.name}")
                        }
                    }
                }
            }

            bmmBuilderManager.bmmModelBuilders.forEach { modelId, builder ->
                println("============== Process Enums for ${modelId} ===============")
                builder.phase1builder.processBmmEnums()
            }

            bmmBuilderManager.bmmModelBuilders.forEach { modelId, builder ->
                println("============== Process Classes for ${modelId} ===============")
                builder.phase1builder.processBmmClasses()
            }
            println("============== Done ===============")
        }
    }
}