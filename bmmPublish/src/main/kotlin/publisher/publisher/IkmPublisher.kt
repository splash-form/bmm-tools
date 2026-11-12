package org.splashform.publisher

import org.splashform.publisher.adoc.AdocPackageNavWriter
import org.splashform.publisher.adoc.AdocTabbedClassTemplate
import org.splashform.publisher.adoc.BmmClassWriterAdoc
import org.splashform.bmmModel.definitions.BmmDefinitions
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.modelAccess.BmmModelAccess
import org.splashform.bmmModel.visitor.BmmClassIterator
import org.splashform.publisher.bmml.BmmClassWriterBmml
import org.splashform.grammarUtils.Logger
import org.splashform.publisher.plantuml.UmlDiagClassWriterPlantuml
import org.splashform.publisher.plantuml.UmlDiagPackageWriter
import org.splashform.app.publisher.AntoraDefinitions
import org.splashform.app.publisher.BmmPublisherSettings
import org.splashform.app.publisher.ikm.BmmClassWriterIkm
import java.io.File
import java.nio.file.Files
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.io.path.Path
import kotlin.io.path.deleteIfExists
import kotlin.io.path.isRegularFile
import kotlin.io.path.name
import kotlin.text.replaceFirstChar

object IkmPublisher {

    var absTargGenDir: String = ""

    fun publishBmmModels() {
        // This is the location for generated IKM ontology files.
        absTargGenDir = "${BmmPublisherSettings.output}"
        val absTargetGenDirFile = File(absTargGenDir)
        if (!absTargetGenDirFile.exists() || !absTargetGenDirFile.isDirectory) {
            absTargetGenDirFile.mkdirs()
        }

        // publish IKM native format
        publishClasses(absTargGenDir, BmmDefinitions.OWL_MODEL_FILE_EXTENSION)
    }

    fun publishClasses(absTargDir: String, fileExt: String) {
        BmmModelAccess.bmmModels.forEach { (name, model) ->
            Logger.trace {"============== Generating BmmModel $name ${fileExt} ontology ==============="}

            // FIXME: need to add version info to BMM repositories
            val bmmVisitor = BmmClassWriterIkm(name, "1.1.0")
            val outputSb = StringBuilder()
            model.classDefinitions.forEach { (name, cl) ->
                // Write source class (differential) to Class.adoc
                val classIt = BmmClassIterator(bmmVisitor)
                classIt.iterate(cl)
                outputSb.append(bmmVisitor.textDoc)
            }

            val outFile = File ("$absTargDir${File.separator}ikm-$name.$fileExt")
            outFile.parentFile.mkdirs()
            outFile.writeText(outputSb.toString())
        }
    }
}