package org.splashform.app.publisher.ikm

import org.splashform.bmmModel.metaModel.model.BmmModel
import org.splashform.bmmModel.visitor.BmmClassIterator
import org.splashform.bmmOntology.IkmIriScheme
import org.splashform.bmmOntology.RmOntologyIris
import org.splashform.publisher.ikm.IkmOntologyTemplate
import kotlin.collections.component1
import kotlin.collections.component2

object IkmOntologyWriter {

    var result: String = ""

    /** Build the ontology of [bmmModel], with the IRIs of [scheme], into [result]. */
    fun buildOntology(bmmModel: BmmModel, scheme: IkmIriScheme = IkmIriScheme.default) {

        val resultSb = StringBuilder()

        //
        // -------------------- Create the main content, representing model types ---------------------
        //

        val classesSb = StringBuilder()
        val ontologyClassRefsSb = StringBuilder()

        val iris = RmOntologyIris(bmmModel, scheme)
        val bmmVisitor = BmmClassWriterIkm(iris)
        bmmModel.classDefinitions.forEach { (name, cl) ->
            // Write source class (differential) to Class.adoc
            val classIt = BmmClassIterator(bmmVisitor)
            classIt.iterate(cl)
            classesSb.append(bmmVisitor.textDoc)

            ontologyClassRefsSb.append(IkmOntologyTemplate.makeOntologyTopTypeRef(iris, cl.name))
        }

        //
        // -------------------- Put everything together ---------------------
        //

        // Build the ontology wrapper; within the wrapper are refs to all types in the model
        resultSb.append(IkmOntologyTemplate.makeOntologyStartTop(iris))
        resultSb.append(ontologyClassRefsSb.toString())
        resultSb.append(IkmOntologyTemplate.makeOntologyStartBottom())

        // Now the types (OWL individuals)
        resultSb.append(classesSb.toString())

        // Now the ontology end
        resultSb.append(IkmOntologyTemplate.makeOntologyEnd())

        result = resultSb.toString()
    }
}