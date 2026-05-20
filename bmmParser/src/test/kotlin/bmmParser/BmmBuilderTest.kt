package bmmParser

import bmmModel.metaClass.BmmClass
import bmmModel.model.BmmModelAccess
import org.junit.jupiter.api.Test
import org.splashform.bmmBuilder.BmmBuilderManager
import org.splashform.utils.Logger
import java.io.File
import java.io.IOException

class BmmScannerTest {

    /**
     * Test BmmScanner
     * @throws IOException
     */
    @Test
    @kotlin.Throws(IOException::class)
    fun testScanner() {
        val pwd = System.getProperty("user.dir")
        println("============== CWD: ${pwd} ===============")

        // ----------- read the library -------------
        val rootPath = "../../../splashlang/splashlang-bmm/bmm"
        BmmBuilderManager.readBmmLibrary(rootPath)

        // ----------- debug: output the file system package structure -----------
        BmmModelAccess.bmmModels.forEach { name, model ->
            println("============== ${model.documentation} PACKAGE STRUCTURE ===============")
            model.packages.forEach { name, pkg -> pkg.doRecursivePackages { it ->
                    Logger.debug{it.toString()}
                    it.classes.forEach { cl ->
                        val indent: String = "....".repeat(it.packageDepth() + 1)
                        Logger.debug{"$indent ${cl.name}"}
                    }
                }
            }
        }

        // ----------- build the classes -------------
        BmmBuilderManager.buildModels()

        // ----------- Output the inheritance structure -------------
        BmmModelAccess.bmmModels.forEach { name, model ->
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