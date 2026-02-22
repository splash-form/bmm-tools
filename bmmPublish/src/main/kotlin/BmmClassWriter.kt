package org.splashform.app

import bmmModel.definitions.BmmBuiltins
import bmmModel.definitions.BmmDefinitions
import bmmModel.metaClass.BmmClass
import bmmModel.visitor.BmmClassVisitor
import elModel.visitor.ElExpressionVisitor

/**
 * Write out a BMM class, in some syntax determined by descendants
 */
abstract class BmmClassWriter() : BmmClassVisitor() {

    /**
     * The output
     */
    var textDoc: String = ""

    /**
     * useful state
     */
    var bmmClass: BmmClass = BmmBuiltins.anyClass

    /**
     * input elements
     */
    protected var classStartDoc: String = ""

    protected var inheritanceDoc: String = ""

    protected var featureGroupsDoc: MutableMap<String, String> = mutableMapOf()

    protected var invariantsDoc: MutableMap<String, String> = mutableMapOf()

    protected var classEndDoc: String = ""

    // use to gather relationships for a class separately from inlines features
    protected var relationsDoc: String = ""

    override fun createElExpressionVisitor(): ElExpressionVisitor {
        return NullElExpressionVisitor()
    }

    override fun reset() {
        textDoc = ""
        classStartDoc = ""
        featureGroupsDoc.clear()
        invariantsDoc.clear()
        inheritanceDoc = ""
        classEndDoc = ""
        relationsDoc = ""
    }

    /**
     * A recording visitor for ElExpression elements.
     */
    class NullElExpressionVisitor() : ElExpressionVisitor() {
    }
}