package org.splashform.publisher.writer

import elModel.visitor.ElExpressionVisitor
import org.splashform.bmmModel.definitions.BmmBuiltins
import org.splashform.bmmModel.metaModel.metaClass.BmmClass
import org.splashform.bmmModel.metaModel.metaClass.BmmEnumeration
import org.splashform.bmmModel.metaModel.metaClass.BmmFeatureGroup
import org.splashform.bmmModel.visitor.BmmClassVisitor

/**
 * A BmmCLass visitor to write out one BMM class, in a syntax determined by descendants
 */
abstract class BmmClassWriter() : BmmClassVisitor() {

    /**
     * Property view removes the description and inheritance from the output, also
     * some other verbiage.
     */
    var propertiesView: Boolean = false

    /**
     * Flat view causes inclusion of all inherited features.
     */
    var flatView: Boolean = false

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

    protected var invariantsDoc: MutableList<String> = mutableListOf()

    protected var classEndDoc: String = ""

    // use to gather relationships for a class separately from inlines features
    protected var relationsDoc: String = ""

    /**
     * All feature groups but the values of an enumeration, which a writer renders in their short
     * form (`pk_ratio (0);`), in [enterBmmEnumeration], not as constants.
     */
    override fun visitsFeatureGroup(bmmClass: BmmClass, group: BmmFeatureGroup): Boolean =
        !(bmmClass is BmmEnumeration && bmmClass.isValuesGroup(group))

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