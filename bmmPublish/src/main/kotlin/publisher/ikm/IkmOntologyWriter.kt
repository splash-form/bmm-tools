package org.splashform.app.publisher.ikm

import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.visitor.BmmClassIterator
import org.splashform.publisher.ikm.IkmOntologyTemplate
import kotlin.collections.component1
import kotlin.collections.component2

object IkmOntologyWriter {

    var result: String = ""

    fun buildOntology(bmmModel: BmmModel) {

        val resultSb = StringBuilder()

        //
        // -------------------- Create the main content, representing model types ---------------------
        //

        val classesSb = StringBuilder()
        val ontologyClassRefsSb = StringBuilder()

        val bmmVisitor = BmmClassWriterIkm(bmmModel.safeModelId, bmmModel.release)
        bmmModel.classDefinitions.forEach { (name, cl) ->
            // Write source class (differential) to Class.adoc
            val classIt = BmmClassIterator(bmmVisitor)
            classIt.iterate(cl)
            classesSb.append(bmmVisitor.textDoc)

            ontologyClassRefsSb.append(IkmOntologyTemplate.makeOntologyTopTypeRef(bmmModel.safeModelId, bmmModel.release, cl.name))
        }

        //
        // -------------------- Put everything together ---------------------
        //

        // Build the ontology wrapper; within the wrapper are refs to all types in the model
        resultSb.append(IkmOntologyTemplate.makeOntologyStartTop(bmmModel.safeModelId, bmmModel.release, bmmModel.issuer))
        resultSb.append(ontologyClassRefsSb.toString())
        resultSb.append(IkmOntologyTemplate.makeOntologyStartBottom())

        // Now the types (OWL individuals)
        resultSb.append(classesSb.toString())

        // Now the ontology end
        resultSb.append(IkmOntologyTemplate.makeOntologyEnd())

        result = resultSb.toString()
    }
}