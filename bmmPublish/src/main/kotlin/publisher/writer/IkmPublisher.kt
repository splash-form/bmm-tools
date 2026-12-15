package org.splashform.publisher.writer

import org.splashform.bmmModel.definitions.BmmDefinitions
import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.grammarUtils.Logger
import org.splashform.app.publisher.ikm.IkmOntologyWriter
import org.splashform.bmmOntology.IkmIriScheme
import org.splashform.bmmOntology.RmOntologyIris
import java.io.File
import kotlin.collections.component1
import kotlin.collections.component2


object IkmPublisher {

    var absTargGenDir: String = ""

    /**
     * Publish [bmmModels] (keyed by model id) as IKM ontology files, per the [BmmPublisherSettings]
     * (their IRIs under its [BmmPublisherSettings.orgRootUri] and [BmmPublisherSettings.tirsIkmRootIri],
     * else the defaults).
     */
    fun publishBmmModels(bmmModels: Map<String, BmmModel>) {
        val scheme = IkmIriScheme.forRoots(BmmPublisherSettings.orgRootUri, BmmPublisherSettings.tirsIkmRootIri)
        // This is the location for generated IKM ontology files.
        absTargGenDir = "${BmmPublisherSettings.output}"
        val absTargetGenDirFile = File(absTargGenDir)
        if (!absTargetGenDirFile.exists() || !absTargetGenDirFile.isDirectory) {
            absTargetGenDirFile.mkdirs()
        }

        // publish IKM native format
        bmmModels.forEach { (name, model) ->
            Logger.trace { "============== Generating BmmModel $name OWL ontology ===============" }

            IkmOntologyWriter.buildOntology(model, scheme)

            val outFile = File("$absTargGenDir${File.separator}${RmOntologyIris.ontologyName(model.safeModelId)}.${BmmDefinitions.OWL_MODEL_FILE_EXTENSION}")
            outFile.parentFile.mkdirs()
            outFile.writeText(IkmOntologyWriter.result)

            Logger.trace { "Wrote $outFile" }
        }
    }

}