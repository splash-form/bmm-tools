package org.splashform.app

import bmmModel.visitor.BmmClassVisitor
import elModel.visitor.ElExpressionVisitor

/**
 * Write out native Bmml syntax, including in flat form
 */
abstract class BmmClassWriter() : BmmClassVisitor() {

    /**
     * The output
     */
    var textDoc: String = ""

    var classStartDoc: String = ""

    val featureGroupsDoc: MutableMap<String, String> = mutableMapOf()

    val invariantsDoc: MutableMap<String, String> = mutableMapOf()

    var classEndDoc: String = ""

    override fun createElExpressionVisitor(): ElExpressionVisitor {
        return NullElExpressionVisitor()
    }

    override fun reset() {
        textDoc = ""
        classStartDoc = ""
        featureGroupsDoc.clear()
        invariantsDoc.clear()
        classEndDoc = ""
    }

    /**
     * A recording visitor for ElExpression elements.
     */
    class NullElExpressionVisitor() : ElExpressionVisitor() {
    }
}