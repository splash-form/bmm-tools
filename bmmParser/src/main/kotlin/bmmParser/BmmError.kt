package org.splashform.bmmParser

import org.splashform.bmmModel.metaClass.BmmClass

data class BmmError (
    val compilerContext: String,
    val sourceContext: BmmClass,
    val message: String
    ) {

    override fun toString(): String {
        return "${sourceContext.metaTypeName} ${sourceContext.name}: $message ($compilerContext)"
    }
}