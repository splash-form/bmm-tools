package org.splashform.bmmParser

import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.definitions.BmmDefinitions

data class BmmStatus (
    val isWarning: Boolean,
    val compilerContext: String,
    val sourceContext: BmmClass,
    val sourceLine: Int,
    val message: String) {

    override fun toString(): String {
        return "${sourceContext.metaTypeName} ${sourceContext.name}.${BmmDefinitions.BMM4_MODEL_FILE_EXTENSION}:$sourceLine $message ($compilerContext)"
    }
}