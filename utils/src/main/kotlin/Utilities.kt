package org.splashform.utils

import kotlinx.datetime.*
import kotlinx.serialization.Serializable
import kotlinx.coroutines.*
import java.io.File

@Serializable
class Printer(val message: String) {
    fun printMessage() = runBlocking {
        val now: Instant = Clock.System.now()
        launch {
            delay(1000L)
            println(now.toString())
        }
        println(message)
    }
}

/**
 * compare list of strings with the list of names of directories (not full path,
 * just the name) in a given directory. If the lists have to be identical except
 * for order and case
 */
fun packagesMatchDirectories(subPkgList: List<String>, pkgDir: File): Boolean {
    val packageNames =
        subPkgList.map { it.lowercase() }

    val dirNames =
        pkgDir.listFiles()
            ?.filter { it.isDirectory }
            ?.map { it.name.lowercase() }
            ?: emptyList()

    return packageNames.size == dirNames.size &&
            packageNames.toSet() == dirNames.toSet()
}
