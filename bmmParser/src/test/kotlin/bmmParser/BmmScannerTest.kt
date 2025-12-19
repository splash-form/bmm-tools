package bmmParser

import org.junit.jupiter.api.Test
import org.splashform.bmmBuilder.BmmScanner
import java.io.File
import java.io.IOException

class BmmScannerTest {


    private val scanner: BmmScanner = BmmScanner()

    /**
     * Test BmmScanner
     * @throws IOException
     */
    @Test
    @kotlin.Throws(IOException::class)
    fun testScanner() {
        val rootPath = "/home/thomas/SPLASH/splashlang/bmm"
        val rootDir = File(rootPath)
        if (scanner.validRepository(rootDir)) {
            scanner.scan(rootDir)

            scanner.bmmModelAccess.bmmModels.forEach { name, model ->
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
        }
    }
}