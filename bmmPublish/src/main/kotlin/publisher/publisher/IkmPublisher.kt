package org.splashform.publisher

import org.splashform.bmmModel.definitions.BmmDefinitions
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.visitor.BmmClassIterator
import org.splashform.grammarUtils.Logger
import org.splashform.app.publisher.BmmPublisherSettings
import org.splashform.app.publisher.ikm.BmmClassWriterIkm
import java.io.File
import kotlin.collections.component1
import kotlin.collections.component2


object IkmPublisher {

    var absTargGenDir: String = ""

    /** Publish [bmmModels] (keyed by model id) as IKM ontology files, per the [BmmPublisherSettings]. */
    fun publishBmmModels(bmmModels: Map<String, BmmModel>) {
        // This is the location for generated IKM ontology files.
        absTargGenDir = "${BmmPublisherSettings.output}"
        val absTargetGenDirFile = File(absTargGenDir)
        if (!absTargetGenDirFile.exists() || !absTargetGenDirFile.isDirectory) {
            absTargetGenDirFile.mkdirs()
        }

        // publish IKM native format
        publishClasses(bmmModels, absTargGenDir, BmmDefinitions.OWL_MODEL_FILE_EXTENSION)
    }

    fun publishClasses(bmmModels: Map<String, BmmModel>, absTargDir: String, fileExt: String) {
        bmmModels.forEach { (name, model) ->
            Logger.trace {"============== Generating BmmModel $name ${fileExt} ontology ==============="}

            val safeName = name.replace(':', '-')

            // FIXME: need to add version info to BMM repositories
            val bmmVisitor = BmmClassWriterIkm(safeName, "1.1.0")
            val outputSb = StringBuilder()
            model.classDefinitions.forEach { (name, cl) ->
                // Write source class (differential) to Class.adoc
                val classIt = BmmClassIterator(bmmVisitor)
                classIt.iterate(cl)
                outputSb.append(bmmVisitor.textDoc)
            }

            val outFile = File ("$absTargDir${File.separator}ikm-$safeName.$fileExt")
            outFile.parentFile.mkdirs()
            outFile.writeText(outputSb.toString())
        }
    }
}