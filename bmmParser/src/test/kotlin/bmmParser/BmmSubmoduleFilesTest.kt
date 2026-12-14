package bmmParser

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import org.splashform.bmmRepository.BmmRepository
import org.splashform.grammarUtils.Logger
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A repository whose issuer directories (`bmm/<component>/<issuer>`) are git submodules, holding
 * files other than packages and BMML files (`.git`, `README.md`, `LICENSE`) is compiled as if
 * they were not there.
 */
class BmmSubmoduleFilesTest {

    @Test
    fun otherFilesOfIssuerDirectoriesIgnored(@TempDir dir: File) {
        val source = File(this::class.java.classLoader.getResource("bmml/pass/openEHR")!!.toURI())
        source.copyRecursively(dir)
        val bmmDir = File(dir, "bmm")
        val issuerDirs = bmmDir.listFiles()!!.filter { it -> it.isDirectory }.flatMap { it -> it.listFiles()!!.filter { it.isDirectory } }
        assertTrue(issuerDirs.isNotEmpty())

        // compiled as it is
        val expected = compile(dir)

        // with the files of a submodule in each issuer directory, and in a package
        issuerDirs.forEach { issuer ->
            File(issuer, ".git").writeText("gitdir: ../../../.git/modules/${issuer.name}\n")
            File(issuer, "README.md").writeText("# ${issuer.name}\n")
            File(issuer, "LICENSE").writeText("Apache 2.0\n")
            issuer.listFiles()!!.firstOrNull { it -> it.isDirectory }?.let { pkg -> File(pkg, "README.md").writeText("# package\n") }
        }
        assertEquals(expected, compile(dir))
    }

    /** Compile the repository at [dir]: its models, each with its class names, sorted; no error logged. */
    private fun compile(dir: File): Map<String, List<String>> {
        val errors = mutableListOf<String>()
        val repository = BmmRepository("submodules", dir.path)
        repository.logger = Logger { level, message -> if (level == org.splashform.grammarUtils.LogLevel.ERROR) errors.add(message()) }
        repository.bmmCompiler.loadRepository()
        assertFalse(repository.bmmCompiler.phaseFailed, errors.joinToString("\n"))
        assertTrue(repository.bmmModels.isNotEmpty())
        return repository.bmmModels.mapValues { (_, model) -> model.classDefinitions.keys.sorted() }.toSortedMap()
    }
}
